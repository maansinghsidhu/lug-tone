@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.lugtone.ui.workbench

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.lugtone.R
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.HeadSide
import com.northfield.lugtone.domain.tuning.LugAction
import com.northfield.lugtone.domain.tuning.StarPatternSequencer
import com.northfield.lugtone.domain.tuning.StarSequenceStatus
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.RadialDrumheadState
import com.northfield.lugtone.ui.WorkbenchActions
import com.northfield.lugtone.ui.components.RadialDrumheadCanvas
import com.northfield.lugtone.ui.theme.TabularMonoMedium
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import java.util.Locale

@Composable
fun WorkbenchScreen(
    state: LugToneUiState,
    actions: WorkbenchActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val shell = state.activeShell
    val star = state.starStatus
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        if (granted) actions.onToggleMic(true)
    }

    var manualDialogLug by rememberSaveable { mutableStateOf<Int?>(null) }
    var manualHzInput by rememberSaveable { mutableStateOf("") }

    if (shell == null || star == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
        }
        return
    }

    val targetHz = shell.targetHzFor(state.headSide)
    val lugsHz = shell.lugsFor(state.headSide)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("workbench_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ShellSelectorStrip(
                shells = state.activeKit?.shells.orEmpty(),
                activeShellId = shell.id,
                onSelectShell = actions.onSelectShell,
            )
        }

        item {
            HeadSideRow(
                headSide = state.headSide,
                onSetHeadSide = actions.onSetHeadSide,
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                RadialDrumheadCanvas(
                    radarState = RadialDrumheadState(
                        lugCount = shell.lugCount,
                        lugsHz = lugsHz,
                        targetHz = targetHz,
                        activeLugIndex = star.activeLugIndex,
                        nextStarLugIndex = star.nextLugIndex,
                        liveDetectedHz = state.liveAnalysis?.detectedPitchHz ?: 0.0,
                        fundamentalHz = state.liveAnalysis?.fundamentalHz ?: 0.0,
                    ),
                    onSelectLug = { idx ->
                        actions.onSelectLug(idx)
                        manualHzInput = String.format(Locale.US, "%.1f", lugsHz.getOrNull(idx) ?: targetHz)
                        manualDialogLug = idx
                    },
                    modifier = Modifier.size(292.dp),
                )
            }
        }

        item {
            WorkbenchPrimaryButtons(
                isListeningMic = state.isListeningMic,
                activeLugNumber = star.activeLugIndex + 1,
                onMicClick = {
                    if (hasMicPermission) {
                        actions.onToggleMic(true)
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onStrikeSample = actions.onStrikeSample,
            )
        }

        item {
            StarTelemetryCard(
                shell = shell,
                star = star,
                targetHz = targetHz,
                activeMeasured = lugsHz.getOrNull(star.activeLugIndex),
                onAdvanceStar = actions.onAdvanceStar,
                onClearLugs = actions.onClearLugs,
                onAdjustTargetHz = actions.onAdjustTargetHz,
            )
        }

        item {
            LugConfigAndMicCard(
                shell = shell,
                hasMicPermission = hasMicPermission,
                onSetLugCount = actions.onSetLugCount,
                onToggleBandLock = actions.onToggleBandLock,
                onRequestMicPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
            )
        }
    }

    manualDialogLug?.let { lugIdx ->
        ManualLugHzDialog(
            lugIndex = lugIdx,
            initialText = manualHzInput,
            onDismiss = { manualDialogLug = null },
            onApply = { parsed ->
                actions.onSetManualLugHz(lugIdx, parsed)
                manualDialogLug = null
            },
        )
    }
}

@Composable
private fun ShellSelectorStrip(
    shells: List<DrumShell>,
    activeShellId: String,
    onSelectShell: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(shells, key = { it.id }) { item ->
            FilterChip(
                selected = item.id == activeShellId,
                onClick = { onSelectShell(item.id) },
                label = { Text(item.name, maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_shell_${item.shellType.name.lowercase()}_${item.diameterInches}"),
            )
        }
    }
}

@Composable
private fun HeadSideRow(
    headSide: HeadSide,
    onSetHeadSide: (HeadSide) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = headSide == HeadSide.BATTER,
            onClick = { onSetHeadSide(HeadSide.BATTER) },
            shape = SegmentedButtonDefaults.itemShape(0, 2),
            modifier = Modifier.testTag("btn_side_batter"),
        ) {
            Text(stringResource(R.string.mode_batter), maxLines = 1)
        }
        SegmentedButton(
            selected = headSide == HeadSide.RESONANT,
            onClick = { onSetHeadSide(HeadSide.RESONANT) },
            shape = SegmentedButtonDefaults.itemShape(1, 2),
            modifier = Modifier.testTag("btn_side_resonant"),
        ) {
            Text(stringResource(R.string.mode_resonant), maxLines = 1)
        }
    }
}

@Composable
private fun WorkbenchPrimaryButtons(
    isListeningMic: Boolean,
    activeLugNumber: Int,
    onMicClick: () -> Unit,
    onStrikeSample: () -> Unit,
) {
    val stackVertically = LocalConfiguration.current.fontScale >= 1.3f
    if (stackVertically) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MicListenButton(
                isListeningMic = isListeningMic,
                onClick = onMicClick,
                modifier = Modifier.fillMaxWidth(),
            )
            StrikeSampleButton(
                activeLugNumber = activeLugNumber,
                onClick = onStrikeSample,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MicListenButton(
                isListeningMic = isListeningMic,
                onClick = onMicClick,
                modifier = Modifier.weight(1f),
            )
            StrikeSampleButton(
                activeLugNumber = activeLugNumber,
                onClick = onStrikeSample,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MicListenButton(
    isListeningMic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        colors = if (isListeningMic) {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        } else {
            ButtonDefaults.buttonColors()
        },
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("btn_toggle_mic"),
    ) {
        Icon(
            imageVector = if (isListeningMic) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = null,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (isListeningMic) {
                stringResource(R.string.workbench_mic_stop)
            } else {
                stringResource(R.string.workbench_mic_listen)
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StrikeSampleButton(
    activeLugNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("btn_strike_sample"),
    ) {
        Icon(Icons.Default.TouchApp, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.workbench_tap_sample, activeLugNumber),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StarTelemetryCard(
    shell: DrumShell,
    star: StarSequenceStatus,
    targetHz: Double,
    activeMeasured: Double?,
    onAdvanceStar: () -> Unit,
    onClearLugs: () -> Unit,
    onAdjustTargetHz: (Double) -> Unit,
) {
    val activeAction = StarPatternSequencer.classifyLug(activeMeasured, targetHz)
    val statusText = when (activeAction) {
        LugAction.LOCKED -> stringResource(R.string.workbench_lug_locked)
        LugAction.TIGHTEN -> stringResource(R.string.workbench_lug_tighten)
        LugAction.LOOSEN -> stringResource(R.string.workbench_lug_loosen)
        LugAction.UNMEASURED -> stringResource(R.string.workbench_lug_unmeasured, star.activeLugIndex + 1)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (activeAction == LugAction.LOCKED) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.testTag("txt_lug_action_status"),
                    )
                    Text(
                        text = stringResource(R.string.workbench_next_star_lug, star.nextLugIndex + 1),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onAdvanceStar,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_advance_star"),
                    ) {
                        Text(stringResource(R.string.workbench_step_star))
                    }
                    IconButton(
                        onClick = onClearLugs,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_clear_lugs"),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.workbench_clear_lugs))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetricColumn(
                    label = stringResource(R.string.workbench_target_label),
                    value = stringResource(R.string.workbench_hz_format, targetHz),
                )
                MetricColumn(
                    label = stringResource(R.string.workbench_spread_label),
                    value = star.spreadHz?.let { stringResource(R.string.workbench_hz_format, it) } ?: "--",
                    valueTag = "txt_lug_spread",
                )
                MetricColumn(
                    label = stringResource(R.string.workbench_edge_mode_label),
                    value = "${star.lockedCount}/${shell.lugCount}",
                    valueTag = "txt_locked_count",
                    alignEnd = true,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { onAdjustTargetHz(-2.0) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_target_minus"),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "-2 Hz")
                }
                Text(
                    text = "${stringResource(R.string.workbench_target_label)}: ${
                        stringResource(R.string.workbench_hz_format, targetHz)
                    }",
                    style = TabularMonoMedium,
                )
                IconButton(
                    onClick = { onAdjustTargetHz(2.0) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_target_plus"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "+2 Hz")
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    valueTag: String? = null,
    alignEnd: Boolean = false,
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = TabularMonoMedium,
            modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LugConfigAndMicCard(
    shell: DrumShell,
    hasMicPermission: Boolean,
    onSetLugCount: (Int) -> Unit,
    onToggleBandLock: (Boolean) -> Unit,
    onRequestMicPermission: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StarPatternSequencer.SUPPORTED_LUG_COUNTS.forEach { count ->
                    FilterChip(
                        selected = shell.lugCount == count,
                        onClick = { onSetLugCount(count) },
                        label = {
                            Text(
                                text = stringResource(R.string.lugs_count_label, count),
                                style = TabularMonoSmall,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_lugs_$count"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.workbench_band_lock),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.workbench_band_lock_desc, shell.bandHalfWidthHz),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = shell.bandLockEnabled,
                    onCheckedChange = onToggleBandLock,
                    modifier = Modifier.testTag("switch_band_lock"),
                )
            }

            if (!hasMicPermission) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.workbench_permission_rationale),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = onRequestMicPermission,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.workbench_grant_mic))
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualLugHzDialog(
    lugIndex: Int,
    initialText: String,
    onDismiss: () -> Unit,
    onApply: (Double) -> Unit,
) {
    var manualHzInput by rememberSaveable(lugIndex, initialText) { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.workbench_manual_hz_title, lugIndex + 1)) },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = manualHzInput,
                    onValueChange = { manualHzInput = it },
                    label = { Text(stringResource(R.string.workbench_manual_hz_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_manual_lug_hz"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = manualHzInput.toDoubleOrNull()
                    if (parsed != null && parsed in 30.0..500.0) {
                        onApply(parsed)
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_apply_manual_hz"),
            ) {
                Text(stringResource(R.string.workbench_apply))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.workbench_cancel))
            }
        },
    )
}
