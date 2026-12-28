package com.northfield.cornerbell.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.media.app.NotificationCompat.MediaStyle
import com.northfield.cornerbell.CornerBellApplication
import com.northfield.cornerbell.MainActivity
import com.northfield.cornerbell.R
import com.northfield.cornerbell.domain.model.TimerPhase

class CornerBellService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val coordinator = (application as? CornerBellApplication)?.coordinator
        when (intent?.action) {
            ACTION_TOGGLE_PAUSE -> coordinator?.toggleStartPause()
            ACTION_SKIP_PHASE -> coordinator?.skipPhase()
            ACTION_STOP -> {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val notification = buildNotification()
        val isFgAction = intent?.action == ACTION_START_OR_UPDATE ||
            intent?.action == ACTION_TOGGLE_PAUSE ||
            intent?.action == ACTION_SKIP_PHASE
        if (isFgAction) {
            val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            runCatching {
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgType)
            }
        } else {
            val manager = getSystemService(NotificationManager::class.java)
            runCatching { manager?.notify(NOTIFICATION_ID, notification) }
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(): Notification {
        val coordinator = (application as? CornerBellApplication)?.coordinator
        val state = coordinator?.timerState?.value
        val combo = coordinator?.currentCombo?.value

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, CornerBellService::class.java).setAction(ACTION_TOGGLE_PAUSE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val skipIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, CornerBellService::class.java).setAction(ACTION_SKIP_PHASE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            3,
            Intent(this, CornerBellService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val phaseTitle = when (state?.phase) {
            TimerPhase.PREP -> getString(R.string.phase_prep)
            TimerPhase.ROUND -> getString(R.string.phase_round_num, state.currentRound, state.preset.rounds)
            TimerPhase.WARNING_10S -> getString(R.string.phase_warning_10s)
            TimerPhase.REST -> getString(R.string.phase_rest)
            TimerPhase.COMPLETED -> getString(R.string.phase_completed)
            else -> getString(R.string.app_name)
        }
        val secs = state?.remainingSecondsCeil ?: 0
        val mmss = String.format(java.util.Locale.US, "%02d:%02d", secs / 60, secs % 60)
        val subText = combo?.teleprompterText ?: state?.preset?.name.orEmpty()
        val pauseLabel = if (state?.isRunning == true) {
            getString(R.string.action_pause)
        } else {
            getString(R.string.action_resume)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell_notif)
            .setContentTitle("$phaseTitle • $mmss")
            .setContentText(subText)
            .setContentIntent(openPending)
            .setOngoing(state?.isRunning == true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_pause, pauseLabel, toggleIntent)
            .addAction(android.R.drawable.ic_media_next, getString(R.string.action_skip), skipIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.action_stop), stopIntent)
            .setStyle(MediaStyle().setShowActionsInCompactView(0, 1))
            .build()
    }

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_timer_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notif_channel_timer_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "cornerbell_timer_playback"
        const val NOTIFICATION_ID = 8401
        const val ACTION_START_OR_UPDATE = "com.northfield.cornerbell.action.START_OR_UPDATE"
        const val ACTION_UPDATE_ONLY = "com.northfield.cornerbell.action.UPDATE_ONLY"
        const val ACTION_TOGGLE_PAUSE = "com.northfield.cornerbell.action.TOGGLE_PAUSE"
        const val ACTION_SKIP_PHASE = "com.northfield.cornerbell.action.SKIP_PHASE"
        const val ACTION_STOP = "com.northfield.cornerbell.action.STOP"
    }
}
