package com.northfield.cornerbell.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.ViewTimeline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cornerbell.R
import com.northfield.cornerbell.ui.screens.CampScreen
import com.northfield.cornerbell.ui.screens.CombosScreen
import com.northfield.cornerbell.ui.screens.ConsoleScreen
import com.northfield.cornerbell.ui.screens.LogSessionDialog
import com.northfield.cornerbell.ui.screens.MatrixScreen
import com.northfield.cornerbell.ui.screens.NewDeckSheet
import com.northfield.cornerbell.ui.screens.NewPresetSheet
import com.northfield.cornerbell.ui.screens.ProPaywallSheet
import com.northfield.cornerbell.ui.screens.SettingsSheet

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CornerBellAppRoot(viewModel: CornerBellViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()

    var showPaywall by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showNewPreset by rememberSaveable { mutableStateOf(false) }
    var showNewDeck by rememberSaveable { mutableStateOf(false) }
    var showLogSession by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val activeMessage = snackbarMessage ?: billingState.statusMessage

    LaunchedEffect(activeMessage) {
        if (!activeMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeMessage)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CornerBellTopRail(
                presetName = timerState.preset.name,
                isProActive = billingState.isProActive,
                onOpenPro = { showPaywall = true },
                onOpenSettings = { showSettings = true },
            )
        },
        bottomBar = {
            CornerBellConsoleDock(
                selectedTab = selectedTab,
                onSelectTab = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selectedTab) {
                ConsoleTab.CONSOLE -> ConsoleScreen(
                    viewModel = viewModel,
                    onOpenMatrix = { viewModel.selectTab(ConsoleTab.MATRIX) },
                    onOpenCombos = { viewModel.selectTab(ConsoleTab.COMBOS) },
                )
                ConsoleTab.MATRIX -> MatrixScreen(
                    viewModel = viewModel,
                    onOpenNewPreset = { showNewPreset = true },
                    onOpenPaywall = { showPaywall = true },
                )
                ConsoleTab.COMBOS -> CombosScreen(
                    viewModel = viewModel,
                    onOpenNewDeck = { showNewDeck = true },
                    onOpenPaywall = { showPaywall = true },
                )
                ConsoleTab.CAMP -> CampScreen(
                    viewModel = viewModel,
                    onOpenLogDialog = { showLogSession = true },
                    onOpenPaywall = { showPaywall = true },
                )
            }
        }
    }

    if (showPaywall) {
        ProPaywallSheet(
            viewModel = viewModel,
            onDismiss = { showPaywall = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            viewModel = viewModel,
            userPrefs = userPrefs,
            onDismiss = { showSettings = false },
        )
    }
    if (showNewPreset) {
        NewPresetSheet(
            isProActive = billingState.isProActive,
            onSave = { name, disc, rounds, workSec, restSec, prepSec, bpm, isPyramid ->
                viewModel.saveCustomPreset(name, disc, rounds, workSec, restSec, prepSec, bpm, isPyramid)
                showNewPreset = false
            },
            onDismiss = { showNewPreset = false },
        )
    }
    if (showNewDeck) {
        NewDeckSheet(
            onSave = { name, stance, disc, intervalMs, defProb, weights ->
                val ok = viewModel.saveCustomDeck(name, stance, disc, intervalMs, defProb, weights)
                if (ok) {
                    showNewDeck = false
                } else {
                    showNewDeck = false
                    showPaywall = true
                }
            },
            onDismiss = { showNewDeck = false },
        )
    }
    if (showLogSession) {
        LogSessionDialog(
            defaultPresetName = timerState.preset.name,
            defaultDiscipline = timerState.preset.discipline,
            defaultTempoBpm = timerState.preset.tempoBpm,
            onSave = { name, disc, rounds, mins, bpm, rpe, notes ->
                viewModel.logManualSession(name, disc, rounds, mins, bpm, rpe, notes)
                showLogSession = false
            },
            onDismiss = { showLogSession = false },
        )
    }
}

@Composable
private fun CornerBellTopRail(
    presetName: String,
    isProActive: Boolean,
    onOpenPro: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsMma,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = presetName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onOpenPro,
                    color = if (isProActive) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_pro_pass"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = stringResource(R.string.cd_pro_pass),
                            tint = if (isProActive) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isProActive) {
                                stringResource(R.string.badge_pro_active)
                            } else {
                                stringResource(R.string.badge_upgrade_pro)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isProActive) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tag_btn_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerBellConsoleDock(
    selectedTab: ConsoleTab,
    onSelectTab: (ConsoleTab) -> Unit,
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        NavigationBarItem(
            selected = selectedTab == ConsoleTab.CONSOLE,
            onClick = { onSelectTab(ConsoleTab.CONSOLE) },
            icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(R.string.tab_console),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("tag_tab_console"),
        )
        NavigationBarItem(
            selected = selectedTab == ConsoleTab.MATRIX,
            onClick = { onSelectTab(ConsoleTab.MATRIX) },
            icon = { Icon(Icons.Rounded.ViewTimeline, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(R.string.tab_matrix),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("tag_tab_matrix"),
        )
        NavigationBarItem(
            selected = selectedTab == ConsoleTab.COMBOS,
            onClick = { onSelectTab(ConsoleTab.COMBOS) },
            icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(R.string.tab_combos),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("tag_tab_combos"),
        )
        NavigationBarItem(
            selected = selectedTab == ConsoleTab.CAMP,
            onClick = { onSelectTab(ConsoleTab.CAMP) },
            icon = { Icon(Icons.Rounded.AutoGraph, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(R.string.tab_camp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("tag_tab_camp"),
        )
    }
}
