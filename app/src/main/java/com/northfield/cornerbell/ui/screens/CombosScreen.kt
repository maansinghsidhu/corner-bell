package com.northfield.cornerbell.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cornerbell.R
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.Stance
import com.northfield.cornerbell.ui.CornerBellViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CombosScreen(
    viewModel: CornerBellViewModel,
    onOpenNewDeck: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val decks by viewModel.decks.collectAsStateWithLifecycle()
    val activeDeck by viewModel.activeDeck.collectAsStateWithLifecycle()
    val currentCombo by viewModel.currentCombo.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val aiPlan by viewModel.aiPlan.collectAsStateWithLifecycle()
    val isGeneratingAi by viewModel.isGeneratingAi.collectAsStateWithLifecycle()

    var aiPromptNotes by rememberSaveable { mutableStateOf("") }
    var aiDiscipline by rememberSaveable { mutableStateOf(Discipline.BOXING) }
    var aiStance by rememberSaveable { mutableStateOf(Stance.ORTHODOX) }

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
                        text = stringResource(R.string.combos_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.combos_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onOpenNewDeck,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_new_deck"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_new_deck))
                }
            }
        }

        // Active Markov Tuning Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeDeck.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = currentCombo.teleprompterText,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.testTag("tag_txt_combo_preview"),
                            )
                        }
                        OutlinedButton(
                            onClick = viewModel::previewNextCombo,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tag_btn_preview_combo"),
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_roll_combo))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(
                            R.string.label_callout_cadence_sec,
                            activeDeck.calloutIntervalMs / 1000f,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = activeDeck.calloutIntervalMs.toFloat(),
                        onValueChange = { nextMs ->
                            viewModel.updateActiveDeckTuning(
                                calloutIntervalMs = nextMs.roundToInt().toLong(),
                                defenseProbability = activeDeck.defenseProbability,
                            )
                        },
                        valueRange = 1800f..7500f,
                    )

                    Text(
                        text = stringResource(
                            R.string.label_defense_cue_pct,
                            (activeDeck.defenseProbability * 100).roundToInt(),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = activeDeck.defenseProbability,
                        onValueChange = { nextDef ->
                            viewModel.updateActiveDeckTuning(
                                calloutIntervalMs = activeDeck.calloutIntervalMs,
                                defenseProbability = nextDef,
                            )
                        },
                        valueRange = 0.05f..0.70f,
                    )
                }
            }
        }

        // AI Fight Camp Coach Generator Card (Firebase AI Logic: gemini-2.5-flash)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_card_ai_coach"),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.ai_coach_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.ai_coach_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = aiPromptNotes,
                        onValueChange = { aiPromptNotes = it },
                        label = { Text(stringResource(R.string.ai_coach_prompt_label)) },
                        placeholder = { Text(stringResource(R.string.ai_coach_prompt_hint)) },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tag_input_ai_prompt"),
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Stance.entries.forEach { stance ->
                            FilterChip(
                                selected = aiStance == stance,
                                onClick = { aiStance = stance },
                                label = { Text(stance.name) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                        listOf(Discipline.BOXING, Discipline.MUAY_THAI, Discipline.MMA).forEach { disc ->
                            FilterChip(
                                selected = aiDiscipline == disc,
                                onClick = { aiDiscipline = disc },
                                label = { Text(disc.name.replace('_', ' ')) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.generateAiCoachPlan(aiPromptNotes, aiDiscipline, aiStance) },
                        enabled = !isGeneratingAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tag_btn_generate_ai_plan"),
                    ) {
                        if (isGeneratingAi) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(stringResource(R.string.action_generate_ai_plan))
                    }

                    aiPlan?.let { plan ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tag_ai_plan_result"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = plan.coachSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                plan.drillCues.forEach { cue ->
                                    Text(
                                        text = "• $cue",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        val ok = viewModel.applyAiCoachPlan(plan)
                                        if (!ok) onOpenPaywall()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("tag_btn_apply_ai_plan"),
                                ) {
                                    Text(
                                        if (billingState.isProActive) {
                                            stringResource(R.string.action_apply_ai_plan)
                                        } else {
                                            stringResource(R.string.action_unlock_apply_ai_plan)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        items(decks, key = { it.id }) { deck ->
            val isSelected = deck.id == activeDeck.id
            val isLocked = deck.isProOnly && !billingState.isProActive
            ComboDeckRow(
                deck = deck,
                isSelected = isSelected,
                isLocked = isLocked,
                onSelect = {
                    if (isLocked) onOpenPaywall() else viewModel.selectDeck(deck)
                },
                onDelete = if (!deck.isBuiltIn) {
                    { viewModel.deleteCustomDeck(deck.id) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ComboDeckRow(
    deck: ComboDeck,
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
            .testTag("tag_deck_${deck.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${deck.stance.name} • ${deck.discipline.name.replace('_', ' ')}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = deck.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.deck_meta_line,
                        deck.strikeWeights.size,
                        deck.calloutIntervalMs / 1000f,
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
                            contentDescription = stringResource(R.string.cd_delete_deck),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = when {
                        isLocked -> Icons.Rounded.Lock
                        isSelected -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.Shuffle
                    },
                    contentDescription = stringResource(R.string.cd_activate_deck),
                    tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
