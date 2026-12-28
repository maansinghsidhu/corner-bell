package com.northfield.cornerbell.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.cornerbell.data.ai.AiCoachRepository
import com.northfield.cornerbell.data.billing.BillingEntitlementState
import com.northfield.cornerbell.data.export.CampPdfExporter
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.Stance
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AiAndBillingTest {
    @Test
    fun `offline ai coach generates valid tactical plan when firebase uninitialized`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = AiCoachRepository(context)
        val plan = repo.generateCampPlan(
            promptNotes = "Southpaw counter angles and heavy bag conditioning",
            discipline = Discipline.BOXING,
            stance = Stance.SOUTHPAW,
        )

        assertTrue(plan.title.isNotBlank())
        assertTrue(plan.comboDeck.strikeWeights.isNotEmpty())
        assertTrue(plan.preset.rounds >= 1)
        assertTrue(plan.drillCues.isNotEmpty())
    }

    @Test
    fun `billing entitlement never unlocks on pending state alone`() {
        val pendingOnly = BillingEntitlementState(
            isBillingPro = false,
            isDebugPreviewPro = false,
            hasPendingPurchase = true,
        )
        assertFalse(pendingOnly.isProActive)

        val previewActive = pendingOnly.copy(isDebugPreviewPro = true)
        assertTrue(previewActive.isProActive)

        val paidActive = pendingOnly.copy(isBillingPro = true, hasPendingPurchase = false)
        assertTrue(paidActive.isProActive)
    }

    @Test
    fun `pdf readiness exporter produces valid pdf file`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exporter = CampPdfExporter(context)
        val sessions = listOf(
            CampSession(
                id = "sess_1",
                timestampEpochMs = 1_700_000_000_000L,
                presetName = "Muay Thai 5x3",
                discipline = Discipline.MUAY_THAI,
                roundsCompleted = 5,
                totalWorkSeconds = 900,
                tempoBpm = 24,
                rpe = 8,
                combosCalled = 40,
            ),
        )
        val result = exporter.exportReadinessReport(sessions)
        assertTrue(result.isSuccess)
        val file = result.getOrThrow()
        assertTrue(file.exists() && file.length() > 100L)
        val header = file.inputStream().use { it.readBytes().take(4).toByteArray().toString(Charsets.US_ASCII) }
        assertTrue(header == "%PDF")
    }
}
