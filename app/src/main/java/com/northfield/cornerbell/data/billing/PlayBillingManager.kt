package com.northfield.cornerbell.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.cornerbell.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProPlanTier(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY("cornerbell_pro_monthly", BillingClient.ProductType.SUBS, "$4.99"),
    YEARLY("cornerbell_pro_yearly", BillingClient.ProductType.SUBS, "$29.99"),
    LIFETIME("cornerbell_pro_lifetime", BillingClient.ProductType.INAPP, "$49.99"),
}

data class BillingEntitlementState(
    val isBillingPro: Boolean = false,
    val isDebugPreviewPro: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isConnecting: Boolean = false,
    val isPlayStoreAvailable: Boolean = false,
    val pricesByProductId: Map<String, String> = mapOf(
        ProPlanTier.MONTHLY.productId to ProPlanTier.MONTHLY.fallbackPrice,
        ProPlanTier.YEARLY.productId to ProPlanTier.YEARLY.fallbackPrice,
        ProPlanTier.LIFETIME.productId to ProPlanTier.LIFETIME.fallbackPrice,
    ),
    val statusMessage: String? = null,
) {
    val isProActive: Boolean
        get() = isBillingPro || (BuildConfig.DEBUG && isDebugPreviewPro)
}

class PlayBillingManager(context: Context) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(BillingEntitlementState())
    val state: StateFlow<BillingEntitlementState> = _state.asStateFlow()

    private var productDetailsMap: Map<String, ProductDetails> = emptyMap()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryProductsAndPurchases()
            return
        }
        _state.update { it.copy(isConnecting = true) }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ok = result.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update {
                            it.copy(
                                isConnecting = false,
                                isPlayStoreAvailable = ok,
                            )
                        }
                        if (ok) {
                            queryProductsAndPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnecting = false, isPlayStoreAvailable = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isConnecting = false, isPlayStoreAvailable = false) }
        }
    }

    fun refreshOnResume() {
        if (billingClient.isReady) {
            queryPurchasesOnly()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _state.update { it.copy(statusMessage = "Connecting to Google Play to restore purchases...") }
            return
        }
        queryPurchasesOnly()
    }

    fun setDebugPreviewPro(enabled: Boolean) {
        _state.update { it.copy(isDebugPreviewPro = enabled) }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun launchPurchase(activity: Activity, plan: ProPlanTier) {
        val details = productDetailsMap[plan.productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline. Use Debug Pro Preview to test Pro features.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active subscription offer found.") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update { it.copy(statusMessage = "Checkout cancelled or unavailable (${result.responseCode}).") }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _state.update { it.copy(statusMessage = "Billing status: ${billingResult.debugMessage}") }
            }
        }
    }

    private fun queryProductsAndPurchases() {
        queryProducts(BillingClient.ProductType.SUBS, listOf(ProPlanTier.MONTHLY.productId, ProPlanTier.YEARLY.productId))
        queryProducts(BillingClient.ProductType.INAPP, listOf(ProPlanTier.LIFETIME.productId))
        queryPurchasesOnly()
    }

    private fun queryProducts(productType: String, ids: List<String>) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val fetched = queryResult.productDetailsList
                val updatedMap = productDetailsMap.toMutableMap()
                val updatedPrices = _state.value.pricesByProductId.toMutableMap()
                for (details in fetched.orEmpty()) {
                    updatedMap[details.productId] = details
                    val formatted = if (details.productType == BillingClient.ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!formatted.isNullOrBlank()) {
                        updatedPrices[details.productId] = formatted
                    }
                }
                productDetailsMap = updatedMap
                _state.update { it.copy(pricesByProductId = updatedPrices) }
            }
        }
    }

    private fun queryPurchasesOnly() {
        val activePurchases = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            val subsOk = subsResult.responseCode == BillingClient.BillingResponseCode.OK
            if (subsOk) {
                activePurchases.addAll(subsList)
            }
            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppList ->
                val inAppOk = inAppResult.responseCode == BillingClient.BillingResponseCode.OK
                if (inAppOk) {
                    activePurchases.addAll(inAppList)
                }
                if (subsOk && inAppOk) {
                    handlePurchases(activePurchases)
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val proIds = ProPlanTier.entries.map { it.productId }.toSet()
        var hasPurchased = false
        var hasPending = false

        for (purchase in purchases) {
            val matchesPro = purchase.products.any { it in proIds }
            if (!matchesPro) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    hasPurchased = true
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase.purchaseToken)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
                else -> Unit
            }
        }

        _state.update {
            it.copy(
                isBillingPro = hasPurchased,
                hasPendingPurchase = hasPending,
                statusMessage = when {
                    hasPending && !hasPurchased -> "Purchase pending confirmation."
                    else -> it.statusMessage
                },
            )
        }
    }

    private fun acknowledgePurchase(purchaseToken: String, attempt: Int = 1) {
        scope.launch {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { result ->
                if (result.responseCode != BillingClient.BillingResponseCode.OK && attempt < 3) {
                    acknowledgePurchase(purchaseToken, attempt + 1)
                }
            }
        }
    }

    fun destroy() {
        runCatching { billingClient.endConnection() }
    }
}
