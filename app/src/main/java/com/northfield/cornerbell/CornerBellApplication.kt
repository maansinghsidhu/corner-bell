package com.northfield.cornerbell

import android.app.Application
import com.northfield.cornerbell.data.ai.AiCoachRepository
import com.northfield.cornerbell.data.billing.PlayBillingManager
import com.northfield.cornerbell.data.export.CampPdfExporter
import com.northfield.cornerbell.data.local.CornerBellDatabase
import com.northfield.cornerbell.data.local.UserPreferencesDataStore
import com.northfield.cornerbell.data.sync.CloudSyncRepository
import com.northfield.cornerbell.service.CornerBellCoordinator

class CornerBellApplication : Application() {
    val database: CornerBellDatabase by lazy { CornerBellDatabase.getInstance(this) }
    val prefsStore: UserPreferencesDataStore by lazy { UserPreferencesDataStore(this) }
    val billingManager: PlayBillingManager by lazy { PlayBillingManager(this) }
    val aiCoachRepository: AiCoachRepository by lazy { AiCoachRepository(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy { CloudSyncRepository(this) }
    val pdfExporter: CampPdfExporter by lazy { CampPdfExporter(this) }
    val coordinator: CornerBellCoordinator by lazy { CornerBellCoordinator(this) }
}
