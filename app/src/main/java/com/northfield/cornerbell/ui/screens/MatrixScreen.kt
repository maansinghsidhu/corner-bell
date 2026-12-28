package com.northfield.cornerbell.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cornerbell.R
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.ui.CornerBellViewModel
import com.northfield.cornerbell.ui.theme.CornerGold
import com.northfield.cornerbell.ui.theme.RingsideCrimson

@Composable
fun MatrixScreen(
    viewModel: CornerBellViewModel,
    onOpenNewPreset: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val activePreset = timerState.preset

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.matrix_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.matrix_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onOpenNewPreset,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_new_preset"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_new_preset))
                }
            }
        }

        item {
            RoundTimelineMatrixVisualizer(preset = activePreset)
        }

        items(presets, key = { it.id }) { preset ->
            val isSelected = preset.id == activePreset.id
            val isLocked = preset.isPyramid && !billingState.isProActive
            PresetMatrixCard(
                preset = preset,
                isSelected = isSelected,
                isLocked = isLocked,
                onSelect = {
                    if (isLocked) {
                        onOpenPaywall()
                    } else {
                        viewModel.selectPreset(preset)
                    }
                },
                onDelete = if (!preset.isBuiltIn) {
                    { viewModel.deleteCustomPreset(preset.id) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun RoundTimelineMatrixVisualizer(preset: RoundPreset) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tag_card_timeline_matrix"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        R.string.matrix_total_minutes,
                        preset.totalWorkoutSeconds / 60,
                        preset.totalWorkoutSeconds % 60,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Proportional Round / Clapper / Rest Timeline Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (preset.prepSeconds > 0) {
                    Box(
                        modifier = Modifier
                            .weight(preset.prepSeconds.toFloat().coerceAtLeast(1f))
                            .height(22.dp)
                            .background(Color(0xFF64748B)),
                    )
                }
                val visualRounds = preset.rounds.coerceAtMost(8)
                for (r in 1..visualRounds) {
                    val mainWork = (preset.roundSeconds - preset.warningSeconds).coerceAtLeast(5)
                    Box(
                        modifier = Modifier
                            .weight(mainWork.toFloat())
                            .height(22.dp)
                            .background(RingsideCrimson),
                    )
                    if (preset.warningSeconds > 0) {
                        Box(
                            modifier = Modifier
                                .weight(preset.warningSeconds.toFloat())
                                .height(22.dp)
                                .background(CornerGold),
                        )
                    }
                    if (r < visualRounds && preset.restSeconds > 0) {
                        Box(
                            modifier = Modifier
                                .weight(preset.restSeconds.toFloat())
                                .height(22.dp)
                                .background(MaterialTheme.colorScheme.tertiary),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.matrix_legend_line,
                    preset.prepSeconds,
                    preset.roundSeconds,
                    preset.warningSeconds,
                    preset.restSeconds,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PresetMatrixCard(
    preset: RoundPreset,
    isSelected: Boolean,
    isLocked: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Surface(
        onClick = onSelect,
        color = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tag_preset_${preset.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = preset.discipline.name.replace('_', ' '),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (preset.isPyramid) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.badge_pyramid_pro),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.preset_detail_line,
                        preset.rounds,
                        preset.roundSeconds,
                        preset.restSeconds,
                        preset.tempoBpm,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_preset),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = when {
                        isLocked -> Icons.Rounded.Lock
                        isSelected -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.PlayCircle
                    },
                    contentDescription = stringResource(R.string.cd_load_preset),
                    tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
