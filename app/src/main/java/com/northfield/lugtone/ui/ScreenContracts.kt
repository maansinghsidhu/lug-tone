package com.northfield.lugtone.ui

import android.app.Activity
import com.northfield.lugtone.data.billing.ProPlan
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.HeadSide
import java.io.File

data class RadialDrumheadState(
    val lugCount: Int,
    val lugsHz: List<Double?>,
    val targetHz: Double,
    val activeLugIndex: Int,
    val nextStarLugIndex: Int,
    val liveDetectedHz: Double,
    val fundamentalHz: Double,
)

data class WorkbenchActions(
    val onSelectShell: (String) -> Unit,
    val onSetHeadSide: (HeadSide) -> Unit,
    val onSelectLug: (Int) -> Unit,
    val onAdvanceStar: () -> Unit,
    val onToggleMic: (Boolean) -> Unit,
    val onStrikeSample: () -> Unit,
    val onSetManualLugHz: (Int, Double) -> Unit,
    val onClearLugs: () -> Unit,
    val onAdjustTargetHz: (Double) -> Unit,
    val onSetLugCount: (Int) -> Unit,
    val onToggleBandLock: (Boolean) -> Unit,
)

data class KitMatrixActions(
    val onSelectKit: (String) -> Unit,
    val onSelectShellAndTune: (String) -> Unit,
    val onCreateKit: (String, String, GenrePreset) -> Unit,
    val onDeleteKit: (String) -> Unit,
    val onAddDriftLog: (String, String) -> Unit,
    val onBuildCsv: () -> String,
    val onBuildPlainText: () -> String,
    val onExportPdf: suspend () -> Result<File>,
    val onNavigateToPro: () -> Unit,
)

data class SettingsActions(
    val onPurchasePlan: (Activity, ProPlan) -> Unit,
    val onRestorePurchases: () -> Unit,
    val onToggleProPreview: (Boolean) -> Unit,
    val onSignInGoogle: (Activity) -> Unit,
    val onSignOut: () -> Unit,
    val onSyncVault: () -> Unit,
    val onToggleDynamicColor: (Boolean) -> Unit,
    val onToggleHapticLock: (Boolean) -> Unit,
    val onAdjustA4Hz: (Double) -> Unit,
    val onExportBackupJson: () -> String,
    val onImportBackupJson: (String) -> Unit,
)
