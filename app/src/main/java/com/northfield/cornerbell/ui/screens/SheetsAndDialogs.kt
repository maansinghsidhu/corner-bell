package com.northfield.cornerbell.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cornerbell.BuildConfig
import com.northfield.cornerbell.R
import com.northfield.cornerbell.data.billing.ProPlanTier
import com.northfield.cornerbell.data.local.CornerBellUserPrefs
import com.northfield.cornerbell.data.local.ThemeModePreference
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.Stance
import com.northfield.cornerbell.ui.CornerBellViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    viewModel: CornerBellViewModel,
    onDismiss: () -> Unit,
) {
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pro_sheet_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = stringResource(R.string.pro_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (billingState.hasPendingPurchase) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.pro_pending_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            listOf(
                R.string.pro_benefit_ai,
                R.string.pro_benefit_sync,
                R.string.pro_benefit_pdf,
                R.string.pro_benefit_unlimited,
            ).forEach { benefitRes ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(benefitRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Highlighted Annual Plan
            Button(
                onClick = { activity?.let { viewModel.purchasePlan(it, ProPlanTier.YEARLY) } },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("tag_btn_buy_yearly"),
            ) {
                Text(
                    stringResource(
                        R.string.pro_plan_yearly_cta,
                        billingState.pricesByProductId[ProPlanTier.YEARLY.productId]
                            ?: ProPlanTier.YEARLY.fallbackPrice,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { activity?.let { viewModel.purchasePlan(it, ProPlanTier.MONTHLY) } },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_buy_monthly"),
                ) {
                    Text(
                        stringResource(
                            R.string.pro_plan_monthly_cta,
                            billingState.pricesByProductId[ProPlanTier.MONTHLY.productId]
                                ?: ProPlanTier.MONTHLY.fallbackPrice,
                        ),
                    )
                }
                OutlinedButton(
                    onClick = { activity?.let { viewModel.purchasePlan(it, ProPlanTier.LIFETIME) } },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_buy_lifetime"),
                ) {
                    Text(
                        stringResource(
                            R.string.pro_plan_lifetime_cta,
                            billingState.pricesByProductId[ProPlanTier.LIFETIME.productId]
                                ?: ProPlanTier.LIFETIME.fallbackPrice,
                        ),
                    )
                }
            }

            TextButton(
                onClick = viewModel::restorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tag_btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }

            if (BuildConfig.DEBUG) {
                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.debug_pro_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.debug_pro_preview_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = prefs.debugProPreview,
                        onCheckedChange = viewModel::setDebugProPreview,
                        modifier = Modifier.testTag("tag_switch_debug_pro"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    viewModel: CornerBellViewModel,
    userPrefs: CornerBellUserPrefs,
    onDismiss: () -> Unit,
) {
    val cloudStatus by viewModel.cloudStatus.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = settingsSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeModePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = userPrefs.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(mode.name) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            SettingSwitchRow(
                title = stringResource(R.string.settings_dynamic_color),
                checked = userPrefs.useDynamicColor,
                onCheckedChange = viewModel::setUseDynamicColor,
                tag = "tag_switch_dynamic_color",
            )
            SettingSwitchRow(
                title = stringResource(R.string.settings_glove_tap),
                checked = userPrefs.gloveTapAnywhereEnabled,
                onCheckedChange = viewModel::setGloveTapAnywhereEnabled,
                tag = "tag_switch_glove_tap",
            )
            if (BuildConfig.DEBUG) {
                SettingSwitchRow(
                    title = stringResource(R.string.debug_pro_preview_title),
                    checked = userPrefs.debugProPreview,
                    onCheckedChange = viewModel::setDebugProPreview,
                    tag = "tag_switch_settings_debug_pro",
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_cloud_sync_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (cloudStatus.isSignedIn) {
                    stringResource(R.string.cloud_signed_in_as, cloudStatus.email ?: cloudStatus.uid.orEmpty())
                } else {
                    stringResource(R.string.cloud_signed_out_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!cloudStatus.isSignedIn) {
                    OutlinedButton(
                        onClick = { activity?.let { viewModel.signInWithGoogle(it) } },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tag_btn_google_signin"),
                    ) {
                        Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_google_signin))
                    }
                } else {
                    OutlinedButton(
                        onClick = viewModel::signOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tag_btn_google_signout"),
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_sign_out))
                    }
                }
                Button(
                    onClick = viewModel::syncCloudNow,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_cloud_sync"),
                ) {
                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_sync_now))
                }
            }

            OutlinedButton(
                onClick = {
                    val policyUrl = "https://maansinghsidhu.github.io/northfield-software-ltd/" +
                        "privacy-policy.html#corner-bell"
                    val uri = Uri.parse(policyUrl)
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_privacy_policy))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun NewPresetSheet(
    isProActive: Boolean,
    onSave: (String, Discipline, Int, Int, Int, Int, Int, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var discipline by rememberSaveable { mutableStateOf(Discipline.BOXING) }
    var rounds by rememberSaveable { mutableIntStateOf(5) }
    var workMinutes by rememberSaveable { mutableIntStateOf(3) }
    var restSeconds by rememberSaveable { mutableIntStateOf(60) }
    var tempoBpm by rememberSaveable { mutableIntStateOf(30) }
    var isPyramid by rememberSaveable { mutableStateOf(false) }
    val presetSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = presetSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.new_preset_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.field_preset_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_input_preset_name"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Discipline.entries.forEach { disc ->
                    FilterChip(
                        selected = discipline == disc,
                        onClick = { discipline = disc },
                        label = { Text(disc.name.replace('_', ' ')) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Text(stringResource(R.string.field_rounds_count, rounds))
            Slider(
                value = rounds.toFloat(),
                onValueChange = { rounds = it.roundToInt().coerceIn(1, 15) },
                valueRange = 1f..12f,
            )
            Text(stringResource(R.string.field_round_minutes, workMinutes))
            Slider(
                value = workMinutes.toFloat(),
                onValueChange = { workMinutes = it.roundToInt().coerceIn(1, 5) },
                valueRange = 1f..5f,
            )
            Text(stringResource(R.string.field_rest_seconds, restSeconds))
            Slider(
                value = restSeconds.toFloat(),
                onValueChange = { restSeconds = (it.roundToInt() / 15) * 15 },
                valueRange = 15f..120f,
            )
            Text(stringResource(R.string.field_tempo_bpm, tempoBpm))
            Slider(
                value = tempoBpm.toFloat(),
                onValueChange = { tempoBpm = it.roundToInt() },
                valueRange = 0f..60f,
            )
            if (isProActive) {
                SettingSwitchRow(
                    title = stringResource(R.string.field_pyramid_mode),
                    checked = isPyramid,
                    onCheckedChange = { isPyramid = it },
                    tag = "tag_switch_preset_pyramid",
                )
            }
            Button(
                onClick = {
                    onSave(
                        name,
                        discipline,
                        rounds,
                        workMinutes * 60,
                        restSeconds,
                        5,
                        tempoBpm,
                        isPyramid,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("tag_btn_save_preset"),
            ) {
                Text(stringResource(R.string.action_save_and_load))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun NewDeckSheet(
    onSave: (String, Stance, Discipline, Long, Float, Map<String, Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var stance by rememberSaveable { mutableStateOf(Stance.ORTHODOX) }
    var discipline by rememberSaveable { mutableStateOf(Discipline.BOXING) }
    var intervalMs by rememberSaveable { mutableFloatStateOf(3200f) }
    var defenseProb by rememberSaveable { mutableFloatStateOf(0.30f) }
    val deckSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = deckSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.new_deck_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.field_deck_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_input_deck_name"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stance.entries.forEach { st ->
                    FilterChip(
                        selected = stance == st,
                        onClick = { stance = st },
                        label = { Text(st.name) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Discipline.BOXING, Discipline.MUAY_THAI, Discipline.MMA).forEach { disc ->
                    FilterChip(
                        selected = discipline == disc,
                        onClick = { discipline = disc },
                        label = { Text(disc.name.replace('_', ' ')) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Text(stringResource(R.string.label_callout_cadence_sec, intervalMs / 1000f))
            Slider(
                value = intervalMs,
                onValueChange = { intervalMs = it },
                valueRange = 1800f..7000f,
            )
            Text(stringResource(R.string.label_defense_cue_pct, (defenseProb * 100).roundToInt()))
            Slider(
                value = defenseProb,
                onValueChange = { defenseProb = it },
                valueRange = 0.1f..0.65f,
            )
            Button(
                onClick = {
                    val weights = when (discipline) {
                        Discipline.MUAY_THAI -> mapOf(
                            "jab" to 7,
                            "cross" to 7,
                            "teep" to 8,
                            "low_kick" to 8,
                            "knee" to 6,
                            "check" to 7,
                        )
                        Discipline.MMA -> mapOf(
                            "jab" to 8,
                            "cross" to 8,
                            "low_kick" to 6,
                            "sprawl" to 8,
                            "pivot" to 6,
                        )
                        else -> mapOf(
                            "jab" to 9,
                            "cross" to 8,
                            "lead_hook" to 7,
                            "body_hook" to 5,
                            "slip" to 6,
                            "roll" to 5,
                        )
                    }
                    onSave(name, stance, discipline, intervalMs.roundToInt().toLong(), defenseProb, weights)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("tag_btn_save_deck"),
            ) {
                Text(stringResource(R.string.action_save_deck))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LogSessionDialog(
    defaultPresetName: String,
    defaultDiscipline: Discipline,
    defaultTempoBpm: Int,
    onSave: (String, Discipline, Int, Int, Int, Int, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var presetName by rememberSaveable { mutableStateOf(defaultPresetName) }
    var rounds by rememberSaveable { mutableIntStateOf(5) }
    var minutes by rememberSaveable { mutableIntStateOf(15) }
    var rpe by rememberSaveable { mutableIntStateOf(8) }
    var notes by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_log_session_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text(stringResource(R.string.field_session_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_session_title"),
                )
                Text(stringResource(R.string.field_rounds_count, rounds))
                Slider(
                    value = rounds.toFloat(),
                    onValueChange = { rounds = it.roundToInt().coerceIn(1, 15) },
                    valueRange = 1f..12f,
                )
                Text(stringResource(R.string.field_session_minutes, minutes))
                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { minutes = it.roundToInt().coerceIn(3, 90) },
                    valueRange = 3f..60f,
                )
                Text(stringResource(R.string.field_session_rpe, rpe))
                Slider(
                    value = rpe.toFloat(),
                    onValueChange = { rpe = it.roundToInt().coerceIn(1, 10) },
                    valueRange = 1f..10f,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.field_session_notes)) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_session_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(presetName, defaultDiscipline, rounds, minutes, defaultTempoBpm, rpe, notes)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tag_btn_confirm_log_session"),
            ) {
                Text(stringResource(R.string.action_save_log))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
