package com.northfield.cornerbell.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.cornerbell.BuildConfig
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.RoundPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class CloudAccountStatus(
    val isFirebaseConfigured: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
) {
    val isSignedIn: Boolean get() = !uid.isNullOrBlank()
}

data class SyncOutcome(
    val success: Boolean,
    val syncedPresets: Int = 0,
    val syncedDecks: Int = 0,
    val syncedSessions: Int = 0,
    val message: String,
)

class CloudSyncRepository(context: Context) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }

    fun currentStatus(): CloudAccountStatus {
        val ready = isFirebaseReady()
        val user = tenantAuth()?.currentUser
        return CloudAccountStatus(
            isFirebaseConfigured = ready,
            uid = user?.uid,
            email = user?.email,
            displayName = user?.displayName,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAccountStatus> = withContext(Dispatchers.IO) {
        runCatching {
            val auth = tenantAuth()
                ?: error("Cloud sync is unavailable in offline build mode.")
            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            if (webClientIdRes == 0) {
                error("Google Web Client ID is not configured in this build.")
            }
            val serverClientId = appContext.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(appContext)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                auth.signInWithCredential(firebaseCred).await()
                currentStatus()
            } else {
                error("Unsupported credential response.")
            }
        }
    }

    fun signOut() {
        tenantAuth()?.signOut()
    }

    suspend fun pushCampData(
        presets: List<RoundPreset>,
        decks: List<ComboDeck>,
        sessions: List<CampSession>,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val db = namedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid.isNullOrBlank()) {
            return@withContext SyncOutcome(
                success = false,
                message = "Sign in with Google in Settings to sync across devices.",
            )
        }

        return@withContext runCatching {
            val customPresets = presets.filter { !it.isBuiltIn }
            for (preset in customPresets) {
                val payload = mapOf(
                    "json" to json.encodeToString(RoundPreset.serializer(), preset),
                    "updatedAtEpochMs" to preset.updatedAtEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("records").document("round_presets")
                    .collection("items").document(preset.id)
                    .set(payload, SetOptions.merge())
                    .await()
            }

            val customDecks = decks.filter { !it.isBuiltIn }
            for (deck in customDecks) {
                val payload = mapOf(
                    "json" to json.encodeToString(ComboDeck.serializer(), deck),
                    "updatedAtEpochMs" to deck.updatedAtEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("records").document("combo_decks")
                    .collection("items").document(deck.id)
                    .set(payload, SetOptions.merge())
                    .await()
            }

            for (session in sessions) {
                val payload = mapOf(
                    "json" to json.encodeToString(CampSession.serializer(), session),
                    "timestampEpochMs" to session.timestampEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("records").document("camp_logs")
                    .collection("items").document(session.id)
                    .set(payload, SetOptions.merge())
                    .await()
            }

            SyncOutcome(
                success = true,
                syncedPresets = customPresets.size,
                syncedDecks = customDecks.size,
                syncedSessions = sessions.size,
                message = "Synced ${customPresets.size} presets, ${customDecks.size} decks, ${sessions.size} logs.",
            )
        }.getOrElse { err ->
            SyncOutcome(
                success = false,
                message = err.localizedMessage ?: "Cloud sync failed.",
            )
        }
    }

    suspend fun pullCampData(): Triple<List<RoundPreset>, List<ComboDeck>, List<CampSession>> =
        withContext(Dispatchers.IO) {
            val uid = tenantAuth()?.currentUser?.uid ?: return@withContext Triple(emptyList(), emptyList(), emptyList())
            val db = namedFirestore() ?: return@withContext Triple(emptyList(), emptyList(), emptyList())

            runCatching {
                val presetDocs = db.collection("users").document(uid)
                    .collection("records").document("round_presets")
                    .collection("items").get().await()
                val presets = presetDocs.documents.mapNotNull { doc ->
                    doc.getString("json")?.let {
                        runCatching { json.decodeFromString(RoundPreset.serializer(), it) }.getOrNull()
                    }
                }

                val deckDocs = db.collection("users").document(uid)
                    .collection("records").document("combo_decks")
                    .collection("items").get().await()
                val decks = deckDocs.documents.mapNotNull { doc ->
                    doc.getString("json")?.let {
                        runCatching { json.decodeFromString(ComboDeck.serializer(), it) }.getOrNull()
                    }
                }

                val sessionDocs = db.collection("users").document(uid)
                    .collection("records").document("camp_logs")
                    .collection("items").get().await()
                val sessions = sessionDocs.documents.mapNotNull { doc ->
                    doc.getString("json")?.let {
                        runCatching { json.decodeFromString(CampSession.serializer(), it) }.getOrNull()
                    }
                }

                Triple(presets, decks, sessions)
            }.getOrDefault(Triple(emptyList(), emptyList(), emptyList()))
        }
}
