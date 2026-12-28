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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.lugtone.R
import com.northfield.lugtone.domain.model.HeadSide
import com.northfield.lugtone.domain.tuning.LugAction
import com.northfield.lugtone.domain.tuning.StarPatternSequencer
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.components.RadialDrumheadCanvas
import com.northfield.lugtone.ui.theme.TabularMonoMedium
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkbenchScreen(
    state: LugToneUiState,
    onSelectShell: (String) -> Unit,
    onSetHeadSide: (HeadSide) -> Unit,
    onSelectLug: (Int) -> Unit,
    onAdvanceStar: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onStrikeSample: () -> Unit,
    onSetManualLugHz: (Int, Double) -> Unit,
    onClearLugs: () -> Unit,
    onAdjustTargetHz: (Double) -> Unit,
    onSetLugCount: (Int) -> Unit,
    onToggleBandLock: (Boolean) -> Unit,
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
        if (granted) onToggleMic(true)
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
    val activeMeasured = lugsHz.getOrNull(star.activeLugIndex)
    val activeAction = StarPatternSequencer.classifyLug(activeMeasured, targetHz)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("workbench_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Shell selector strip (Snare / Toms / Kick)
        item {
            val shells = state.activeKit?.shells.orEmpty()
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(shells, key = { it.id }) { item ->
                    FilterChip(
                        selected = item.id == shell.id,
                        onClick = { onSelectShell(item.id) },
                        label = { Text(item.name, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_shell_${item.shellType.name.lowercase()}_${item.diameterInches}"),
                    )
                }
            }
        }

        // Batter / Resonant toggle + Target stepper
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    SegmentedButton(
                        selected = state.headSide == HeadSide.BATTER,
                        onClick = { onSetHeadSide(HeadSide.BATTER) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("btn_side_batter"),
                    ) {
                        Text(stringResource(R.string.mode_batter), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = state.headSide == HeadSide.RESONANT,
                        onClick = { onSetHeadSide(HeadSide.RESONANT) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("btn_side_resonant"),
                    ) {
                        Text(stringResource(R.string.mode_resonant), maxLines = 1)
                    }
                }
            }
        }

        // Interactive Radial Drumhead Lug-Map Canvas
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                RadialDrumheadCanvas(
                    lugCount = shell.lugCount,
                    lugsHz = lugsHz,
                    targetHz = targetHz,
                    activeLugIndex = star.activeLugIndex,
                    nextStarLugIndex = star.nextLugIndex,
                    liveDetectedHz = state.liveAnalysis?.detectedPitchHz ?: 0.0,
                    fundamentalHz = state.liveAnalysis?.fundamentalHz ?: 0.0,
                    onSelectLug = { idx ->
                        onSelectLug(idx)
                        manualHzInput = String.format(
                            Locale.US,
                            "%.1f",
                            lugsHz.getOrNull(idx) ?: targetHz,
                        )
                        manualDialogLug = idx
                    },
                    modifier = Modifier.size(292.dp),
                )
            }
        }

        // Primary Action Row: Listen Mic + Strike Active Lug + Advance Star
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        if (hasMicPermission) {
                            onToggleMic(true)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    colors = if (state.isListeningMic) {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_mic"),
                ) {
                    Icon(
                        imageVector = if (state.isListeningMic) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isListeningMic) {
                            stringResource(R.string.workbench_mic_stop)
                        } else {
                            stringResource(R.string.workbench_mic_listen)
                        },
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onStrikeSample,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_strike_sample"),
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.workbench_tap_sample, star.activeLugIndex + 1),
                        maxLines = 1,
                    )
                }
            }
        }

        // Star-Pattern Torque Guidance & Telemetry Card
        item {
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
                            val statusText = when (activeAction) {
                                LugAction.LOCKED -> stringResource(R.string.workbench_lug_locked)
                                LugAction.TIGHTEN -> stringResource(R.string.workbench_lug_tighten)
                                LugAction.LOOSEN -> stringResource(R.string.workbench_lug_loosen)
                                LugAction.UNMEASURED -> stringResource(
                                    R.string.workbench_lug_unmeasured,
                                    star.activeLugIndex + 1,
                                )
                            }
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
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.workbench_clear_lugs),
                                )
                            }
                        }
                    }

                    // 3-up Telemetry Row: Target, Spread, Bessel (0,1)/(1,1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.workbench_target_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.workbench_hz_format, targetHz),
                                style = TabularMonoMedium,
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.workbench_spread_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = star.spreadHz?.let { stringResource(R.string.workbench_hz_format, it) } ?: "--",
                                style = TabularMonoMedium,
                                modifier = Modifier.testTag("txt_lug_spread"),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.workbench_edge_mode_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${star.lockedCount}/${shell.lugCount}",
                                style = TabularMonoMedium,
                                modifier = Modifier.testTag("txt_locked_count"),
                            )
                        }
                    }

                    // Target Hz +/- Stepper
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

        // Lug Count Selector (4/6/8/10/12) + Band Lock Switch
        item {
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
                                    text = stringResource(
                                        R.string.workbench_band_lock_desc,
                                        shell.bandHalfWidthHz,
                                    ),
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
                                onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.workbench_grant_mic))
                            }
                        }
                    }
                }
            }
        }
    }

    manualDialogLug?.let { lugIdx ->
        AlertDialog(
            onDismissRequest = { manualDialogLug = null },
            title = {
                Text(stringResource(R.string.workbench_manual_hz_title, lugIdx + 1))
            },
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
                            onSetManualLugHz(lugIdx, parsed)
                        }
                        manualDialogLug = null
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
                    onClick = { manualDialogLug = null },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_cancel))
                }
            },
        )
    }
}
