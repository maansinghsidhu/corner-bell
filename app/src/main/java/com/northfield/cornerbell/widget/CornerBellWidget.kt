package com.northfield.cornerbell.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.cornerbell.MainActivity
import com.northfield.cornerbell.R
import com.northfield.cornerbell.data.local.CornerBellDatabase
import com.northfield.cornerbell.data.local.UserPreferencesDataStore
import com.northfield.cornerbell.data.local.toDomain
import com.northfield.cornerbell.domain.engine.DefaultCombatCatalog
import com.northfield.cornerbell.domain.model.RoundPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CornerBellWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (preset, sessionCount) = withContext(Dispatchers.IO) {
            val db = CornerBellDatabase.getInstance(context)
            db.ensureSeeded()
            val prefs = UserPreferencesDataStore(context).snapshot()
            val presets = db.dao().getAllPresets().map { it.toDomain() }
            val active = presets.find { it.id == prefs.activePresetId }
                ?: DefaultCombatCatalog.defaultPresets.first()
            val count = db.dao().getAllSessions().size
            active to count
        }

        provideContent {
            CornerBellWidgetContent(context = context, preset = preset, sessionCount = sessionCount)
        }
    }
}

@Composable
private fun CornerBellWidgetContent(
    context: Context,
    preset: RoundPreset,
    sessionCount: Int,
) {
    val startIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_QUICK_PRESET_ID, preset.id)
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0F))
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name).uppercase(),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFACC15)),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = context.getString(R.string.widget_sessions_badge, sessionCount),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFB8B4AE)),
                    fontSize = 11.sp,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = preset.name,
            style = TextStyle(
                color = ColorProvider(Color(0xFFF5F2EE)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = context.getString(
                R.string.widget_format_line,
                preset.rounds,
                preset.roundSeconds / 60,
                preset.roundSeconds % 60,
                preset.tempoBpm,
            ),
            style = TextStyle(
                color = ColorProvider(Color(0xFFB8B4AE)),
                fontSize = 12.sp,
            ),
        )
        Spacer(modifier = GlanceModifier.height(10.dp))
        Button(
            text = context.getString(R.string.widget_start_round),
            onClick = actionStartActivity(startIntent),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = ColorProvider(Color(0xFFDC2626)),
                contentColor = ColorProvider(Color.White),
            ),
        )
    }
}

class CornerBellWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CornerBellWidget()
}
