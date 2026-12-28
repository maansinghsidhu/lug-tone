@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.lugtone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.northfield.lugtone.R
import com.northfield.lugtone.ui.advisor.AiAdvisorScreen
import com.northfield.lugtone.ui.kit.KitMatrixScreen
import com.northfield.lugtone.ui.settings.SettingsAndProScreen
import com.northfield.lugtone.ui.theme.LugToneTheme
import com.northfield.lugtone.ui.workbench.WorkbenchScreen

@Composable
fun LugToneApp(
    viewModel: LugToneViewModel,
    initialShortcutShell: String? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(LugToneDestination.WORKBENCH) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialShortcutShell) {
        if (!initialShortcutShell.isNullOrBlank()) {
            viewModel.queueShortcutNavigation(initialShortcutShell)
        }
    }

    LaunchedEffect(state.pendingShortcutShell, state.kits.size) {
        val shortcut = state.pendingShortcutShell
        if (!shortcut.isNullOrBlank() && state.kits.isNotEmpty()) {
            viewModel.consumeShortcutNavigation()
            activeTab = LugToneDestination.WORKBENCH
        }
    }

    LaunchedEffect(state.feedbackBanner) {
        val msg = state.feedbackBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    LugToneTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.activeKit?.name ?: stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        if (state.isPro) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ) {
                                Text(
                                    text = "PRO",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    LugToneBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (activeTab) {
                        LugToneDestination.WORKBENCH -> WorkbenchScreen(
                            state = state,
                            actions = WorkbenchActions(
                                onSelectShell = viewModel::selectShell,
                                onSetHeadSide = viewModel::setHeadSide,
                                onSelectLug = viewModel::selectLug,
                                onAdvanceStar = viewModel::advanceStarStep,
                                onToggleMic = viewModel::toggleMicListening,
                                onStrikeSample = { viewModel.strikeActiveLugSample(exactTargetHit = false) },
                                onSetManualLugHz = viewModel::setManualLugHz,
                                onClearLugs = viewModel::clearCurrentHeadLugs,
                                onAdjustTargetHz = viewModel::adjustTargetHz,
                                onSetLugCount = viewModel::setLugCount,
                                onToggleBandLock = viewModel::setBandLock,
                            ),
                        )
                        LugToneDestination.KIT_MATRIX -> KitMatrixScreen(
                            state = state,
                            actions = KitMatrixActions(
                                onSelectKit = viewModel::selectKit,
                                onSelectShellAndTune = { shellId ->
                                    viewModel.selectShell(shellId)
                                    activeTab = LugToneDestination.WORKBENCH
                                },
                                onCreateKit = viewModel::createNewKit,
                                onDeleteKit = viewModel::deleteKit,
                                onAddDriftLog = viewModel::logHeadDrift,
                                onBuildCsv = viewModel::buildKitCsv,
                                onBuildPlainText = viewModel::buildKitPlainText,
                                onExportPdf = viewModel::exportPdfFile,
                                onNavigateToPro = { activeTab = LugToneDestination.SETTINGS },
                            ),
                        )
                        LugToneDestination.AI_ADVISOR -> AiAdvisorScreen(
                            state = state,
                            onAnalyzeKit = viewModel::analyzeKitWithAi,
                            onApplyAdvice = {
                                viewModel.applyAiAdvice()
                                activeTab = LugToneDestination.KIT_MATRIX
                            },
                            onNavigateToPro = { activeTab = LugToneDestination.SETTINGS },
                        )
                        LugToneDestination.SETTINGS -> SettingsAndProScreen(
                            state = state,
                            actions = SettingsActions(
                                onPurchasePlan = viewModel::launchPurchase,
                                onRestorePurchases = viewModel::restorePurchases,
                                onToggleProPreview = viewModel::setProPreview,
                                onSignInGoogle = viewModel::signInWithGoogle,
                                onSignOut = viewModel::signOut,
                                onSyncVault = viewModel::syncCloudVault,
                                onToggleDynamicColor = viewModel::setDynamicColor,
                                onToggleHapticLock = viewModel::setHapticLock,
                                onAdjustA4Hz = viewModel::setA4Reference,
                                onExportBackupJson = viewModel::exportJsonBackup,
                                onImportBackupJson = viewModel::importJsonBackup,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LugToneBottomBar(
    activeTab: LugToneDestination,
    onSelectTab: (LugToneDestination) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeTab == LugToneDestination.WORKBENCH,
            onClick = { onSelectTab(LugToneDestination.WORKBENCH) },
            icon = { Icon(Icons.Default.GraphicEq, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_workbench), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_workbench"),
        )
        NavigationBarItem(
            selected = activeTab == LugToneDestination.KIT_MATRIX,
            onClick = { onSelectTab(LugToneDestination.KIT_MATRIX) },
            icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_kit_matrix), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_kit_matrix"),
        )
        NavigationBarItem(
            selected = activeTab == LugToneDestination.AI_ADVISOR,
            onClick = { onSelectTab(LugToneDestination.AI_ADVISOR) },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_ai_advisor), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_ai_advisor"),
        )
        NavigationBarItem(
            selected = activeTab == LugToneDestination.SETTINGS,
            onClick = { onSelectTab(LugToneDestination.SETTINGS) },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_settings"),
        )
    }
}

private enum class LugToneDestination {
    WORKBENCH,
    KIT_MATRIX,
    AI_ADVISOR,
    SETTINGS,
}
