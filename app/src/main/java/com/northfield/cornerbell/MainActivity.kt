package com.northfield.cornerbell

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cornerbell.ui.CornerBellAppRoot
import com.northfield.cornerbell.ui.CornerBellViewModel
import com.northfield.cornerbell.ui.theme.CornerBellTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CornerBellViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleQuickStartIntent(intent)

        setContent {
            val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.refreshBillingOnResume()
            }

            LaunchedEffect(Unit) {
                handleQuickStartIntent(intent)
            }

            CornerBellTheme(
                themeMode = prefs.themeMode,
                useDynamicColor = prefs.useDynamicColor,
            ) {
                CornerBellAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleQuickStartIntent(intent)
    }

    private fun handleQuickStartIntent(intent: Intent?) {
        val presetId = intent?.getStringExtra(EXTRA_QUICK_PRESET_ID)
        if (!presetId.isNullOrBlank()) {
            intent.removeExtra(EXTRA_QUICK_PRESET_ID)
            viewModel.quickStartPreset(presetId)
        }
    }

    companion object {
        const val EXTRA_QUICK_PRESET_ID = "extra_quick_preset_id"
    }
}
