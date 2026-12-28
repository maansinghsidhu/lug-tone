package com.northfield.lugtone.ui.kit

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.lugtone.R
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.theme.TabularMonoMedium
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KitMatrixScreen(
    state: LugToneUiState,
    onSelectKit: (String) -> Unit,
    onSelectShellAndTune: (String) -> Unit,
    onCreateKit: (String, String, GenrePreset) -> Unit,
    onDeleteKit: (String) -> Unit,
    onAddDriftLog: (String, String) -> Unit,
    onBuildCsv: () -> String,
    onBuildPlainText: () -> String,
    onExportPdf: suspend () -> Result<java.io.File>,
    onNavigateToPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showNewKitDialog by rememberSaveable { mutableStateOf(false) }
    var newKitName by rememberSaveable { mutableStateOf("") }
    var newKitVenue by rememberSaveable { mutableStateOf("") }
    var selectedGenreId by rememberSaveable { mutableStateOf(GenrePreset.MODERN_ROCK.id) }

    var showDriftDialog by rememberSaveable { mutableStateOf(false) }
    var driftHeadModel by rememberSaveable { mutableStateOf("") }
    var driftNotes by rememberSaveable { mutableStateOf("") }

    var kitPendingDelete by rememberSaveable { mutableStateOf<String?>(null) }

    val activeKit = state.activeKit

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("kit_matrix_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Add Kit button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.kit_matrix_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Button(
                    onClick = {
                        if (state.isPro || state.kits.isEmpty()) {
                            showNewKitDialog = true
                        } else {
                            onNavigateToPro()
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_new_kit"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.kit_add_kit))
                }
            }
        }

        if (!state.isPro) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.kit_pro_limit_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        // Saved Kits selector strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(state.kits, key = { it.id }) { kit ->
                    FilterChip(
                        selected = kit.id == activeKit?.id,
                        onClick = { onSelectKit(kit.id) },
                        label = { Text(kit.name, maxLines = 1) },
                        trailingIcon = if (!kit.isDefault && state.kits.size > 1) {
                            {
                                IconButton(
                                    onClick = { kitPendingDelete = kit.id },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.kit_delete),
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_kit_${kit.id}"),
                    )
                }
            }
        }

        // Export Actions (CSV, Plain Text, Pro Branded PDF)
        if (activeKit != null) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = onBuildPlainText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, activeKit.name)
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, activeKit.name))
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_text"),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.kit_share_text))
                    }

                    OutlinedButton(
                        onClick = {
                            val csv = onBuildCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "${activeKit.name}.csv")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, activeKit.name))
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_csv"),
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.kit_share_csv))
                    }

                    Button(
                        onClick = {
                            if (!state.isPro) {
                                onNavigateToPro()
                                return@Button
                            }
                            scope.launch {
                                onExportPdf().onSuccess { file ->
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file,
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, activeKit.name))
                                }
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.kit_export_pdf))
                    }
                }
            }

            // Matrix Header
            item {
                Text(
                    text = stringResource(R.string.kit_interval_matrix_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            // Shell Interval Matrix Rows
            items(state.intervalRows, key = { it.shellId }) { row ->
                Card(
                    onClick = { onSelectShellAndTune(row.shellId) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_interval_${row.shellId}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = row.shellName,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${row.nearestNote} (${String.format(Locale.US, "%+d", row.centsOffset)}c)",
                                style = TabularMonoMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "B: ${String.format(Locale.US, "%.1f", row.batterHz)} Hz · R: ${
                                    String.format(Locale.US, "%.1f", row.resoHz)
                                } Hz",
                                style = TabularMonoSmall,
                            )
                            Text(
                                text = stringResource(
                                    R.string.kit_ratio_format,
                                    row.ratioAssessment.ratio,
                                    row.ratioAssessment.semitones,
                                ),
                                style = TabularMonoSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        row.intervalFromPrevious?.let { intervalName ->
                            Text(
                                text = stringResource(
                                    R.string.kit_interval_step_format,
                                    intervalName,
                                    row.semitonesFromPrevious ?: 0.0,
                                ),
                                style = TabularMonoSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Head-Wear Tension Drift Logs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.kit_drift_log_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            if (state.isPro) {
                                showDriftDialog = true
                            } else {
                                onNavigateToPro()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_drift_log"),
                    ) {
                        Text(stringResource(R.string.kit_add_drift_log))
                    }
                }
            }

            items(state.driftLogs, key = { it.id }) { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${log.shellName} · ${log.headBrandModel}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.workbench_delta_format, log.avgDeltaHz),
                                style = TabularMonoMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (log.notes.isNotBlank()) {
                            Text(
                                text = log.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewKitDialog) {
        val selectedGenre = GenrePreset.entries.firstOrNull { it.id == selectedGenreId }
            ?: GenrePreset.MODERN_ROCK
        AlertDialog(
            onDismissRequest = { showNewKitDialog = false },
            title = { Text(stringResource(R.string.kit_add_kit)) },
            text = {
                Column(
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newKitName,
                        onValueChange = { newKitName = it },
                        label = { Text(stringResource(R.string.kit_new_name_hint)) },
                        singleLine = true,
                        modifier = Modifier.testTag("input_new_kit_name"),
                    )
                    OutlinedTextField(
                        value = newKitVenue,
                        onValueChange = { newKitVenue = it },
                        label = { Text(stringResource(R.string.kit_new_venue_hint)) },
                        singleLine = true,
                        modifier = Modifier.testTag("input_new_kit_venue"),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GenrePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = preset.id == selectedGenreId,
                                onClick = { selectedGenreId = preset.id },
                                label = { Text(preset.displayName) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateKit(newKitName, newKitVenue, selectedGenre)
                        newKitName = ""
                        newKitVenue = ""
                        showNewKitDialog = false
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_new_kit"),
                ) {
                    Text(stringResource(R.string.workbench_apply))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showNewKitDialog = false },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_cancel))
                }
            },
        )
    }

    if (showDriftDialog) {
        AlertDialog(
            onDismissRequest = { showDriftDialog = false },
            title = { Text(stringResource(R.string.kit_add_drift_log)) },
            text = {
                Column(
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = driftHeadModel,
                        onValueChange = { driftHeadModel = it },
                        label = { Text(stringResource(R.string.kit_drift_head_hint)) },
                        singleLine = true,
                        modifier = Modifier.testTag("input_drift_head"),
                    )
                    OutlinedTextField(
                        value = driftNotes,
                        onValueChange = { driftNotes = it },
                        label = { Text(stringResource(R.string.kit_drift_notes_hint)) },
                        modifier = Modifier.testTag("input_drift_notes"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddDriftLog(driftHeadModel, driftNotes)
                        driftHeadModel = ""
                        driftNotes = ""
                        showDriftDialog = false
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_drift_log"),
                ) {
                    Text(stringResource(R.string.workbench_apply))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDriftDialog = false },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_cancel))
                }
            },
        )
    }

    kitPendingDelete?.let { deleteId ->
        val kitName = state.kits.firstOrNull { it.id == deleteId }?.name ?: ""
        AlertDialog(
            onDismissRequest = { kitPendingDelete = null },
            title = { Text(stringResource(R.string.kit_delete_confirm_title)) },
            text = {
                Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                    Text(stringResource(R.string.kit_delete_confirm_body, kitName))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKit(deleteId)
                        kitPendingDelete = null
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_delete_kit"),
                ) {
                    Text(stringResource(R.string.kit_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { kitPendingDelete = null },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_cancel))
                }
            },
        )
    }
}
