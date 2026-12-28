package com.northfield.cornerbell.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.cornerbell.R
import com.northfield.cornerbell.domain.engine.GeneratedCombo
import com.northfield.cornerbell.domain.engine.TimerEngineState
import com.northfield.cornerbell.domain.model.TimerPhase
import com.northfield.cornerbell.ui.theme.CornerGold
import com.northfield.cornerbell.ui.theme.JetBrainsMonoFamily
import com.northfield.cornerbell.ui.theme.RingsideCrimson
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadialRoundRingCanvas(
    timerState: TimerEngineState,
    currentCombo: GeneratedCombo,
    tempoBellEnabled: Boolean,
    gloveTapAnywhereEnabled: Boolean,
    onTapRing: () -> Unit,
    onLongPressRing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val surfaceTrack = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val phaseAccent = when (timerState.phase) {
        TimerPhase.PREP -> Color(0xFF94A3B8)
        TimerPhase.ROUND -> RingsideCrimson
        TimerPhase.WARNING_10S -> CornerGold
        TimerPhase.REST -> MaterialTheme.colorScheme.tertiary
        TimerPhase.COMPLETED -> CornerGold
        TimerPhase.IDLE -> MaterialTheme.colorScheme.primary
    }
    val tempoAccent = if (tempoBellEnabled && timerState.effectiveTempoBpm > 0) {
        CornerGold
    } else {
        surfaceTrack
    }

    val secs = timerState.remainingSecondsCeil
    val timeText = String.format(Locale.US, "%02d:%02d", secs / 60, secs % 60)
    val phaseLabel = when (timerState.phase) {
        TimerPhase.IDLE -> stringResource(R.string.phase_ready)
        TimerPhase.PREP -> stringResource(R.string.phase_prep)
        TimerPhase.ROUND -> stringResource(R.string.phase_round_num, timerState.currentRound, timerState.preset.rounds)
        TimerPhase.WARNING_10S -> stringResource(R.string.phase_warning_10s)
        TimerPhase.REST -> stringResource(R.string.phase_rest)
        TimerPhase.COMPLETED -> stringResource(R.string.phase_completed)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(maxWidth = 340.dp, maxHeight = 340.dp)
            .aspectRatio(1f)
            .testTag("canvas_radial_ring")
            .pointerInput(gloveTapAnywhereEnabled) {
                detectTapGestures(
                    onTap = {
                        if (gloveTapAnywhereEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTapRing()
                        }
                    },
                    onLongPress = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPressRing()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val diameter = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = diameter / 2f - 10.dp.toPx()
            val outerStroke = 14.dp.toPx()
            val innerRadius = outerRadius - 24.dp.toPx()
            val innerStroke = 6.dp.toPx()

            // Outer segmented round indicators
            val totalRounds = timerState.preset.rounds.coerceAtLeast(1)
            val gapDegrees = if (totalRounds > 1) 6f else 0f
            val segmentSweep = (360f - (gapDegrees * totalRounds)) / totalRounds
            val segDiameter = outerRadius * 2f + 16.dp.toPx()
            val segTopLeft = Offset(center.x - segDiameter / 2f, center.y - segDiameter / 2f)
            for (idx in 1..totalRounds) {
                val startAngle = -90f + (idx - 1) * (segmentSweep + gapDegrees)
                val segColor = when {
                    timerState.phase == TimerPhase.COMPLETED -> CornerGold
                    idx < timerState.currentRound -> CornerGold
                    idx == timerState.currentRound && timerState.phase != TimerPhase.IDLE -> phaseAccent
                    else -> surfaceTrack
                }
                drawArc(
                    color = segColor,
                    startAngle = startAngle,
                    sweepAngle = segmentSweep,
                    useCenter = false,
                    topLeft = segTopLeft,
                    size = Size(segDiameter, segDiameter),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Main phase countdown ring track
            val mainTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
            val mainSize = Size(outerRadius * 2f, outerRadius * 2f)
            drawArc(
                color = surfaceTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = mainTopLeft,
                size = mainSize,
                style = Stroke(width = outerStroke),
            )

            // Active countdown progress sweep
            val remainingSweep = (1f - timerState.progressFraction).coerceIn(0f, 1f) * 360f
            drawArc(
                color = phaseAccent,
                startAngle = -90f,
                sweepAngle = remainingSweep,
                useCenter = false,
                topLeft = mainTopLeft,
                size = mainSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round),
            )

            // Lead dial dot
            val leadAngleRad = Math.toRadians((-90f + remainingSweep).toDouble())
            val dotPos = Offset(
                x = center.x + (outerRadius * cos(leadAngleRad)).toFloat(),
                y = center.y + (outerRadius * sin(leadAngleRad)).toFloat(),
            )
            drawCircle(
                color = onSurface,
                radius = 5.dp.toPx(),
                center = dotPos,
            )

            // Inner pulse-synced tempo-bell arc
            val innerTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)
            val innerSize = Size(innerRadius * 2f, innerRadius * 2f)
            drawArc(
                color = surfaceTrack.copy(alpha = 0.55f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = innerStroke),
            )

            if (tempoBellEnabled && timerState.effectiveTempoBpm > 0) {
                val pulseSweep = if (TimerEngineState.isWorkPhase(timerState.phase)) {
                    timerState.tempoPulseProgress * 360f
                } else {
                    45f
                }
                drawArc(
                    color = tempoAccent,
                    startAngle = -90f,
                    sweepAngle = pulseSweep,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = innerSize,
                    style = Stroke(width = innerStroke, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.70f)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = phaseLabel.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = phaseAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("txt_ring_phase"),
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = onSurface,
                maxLines = 1,
                modifier = Modifier.testTag("txt_ring_countdown"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
            ) {
                AnimatedContent(
                    targetState = currentCombo.teleprompterText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "combo_ticker",
                ) { comboText ->
                    Text(
                        text = comboText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("txt_ring_combo_ticker"),
                    )
                }
            }
            if (gloveTapAnywhereEnabled) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.glove_tap_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
