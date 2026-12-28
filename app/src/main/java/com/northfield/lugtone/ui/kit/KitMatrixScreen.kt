@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.lugtone.ui.kit

import android.content.Context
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
import androidx.compose.ui.ExperimentalComposeUiApi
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
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.HeadDriftLog
import com.northfield.lugtone.domain.model.KitIntervalRow
import com.northfield.lugtone.ui.KitMatrixActions
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.theme.TabularMonoMedium
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import java.io.File
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun KitMatrixScreen(
    state: LugToneUiState,
    actions: KitMatrixActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showNewKitDialog by rememberSaveable { mutableStateOf(false) }
    var showDriftDialog by rememberSaveable { mutableStateOf(false) }
    var kitPendingDelete by rememberSaveable { mutableStateOf<String?>(null) }

    val activeKit = state.activeKit

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("kit_matrix_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            KitMatrixHeader(
                canCreate = state.isPro || state.kits.isEmpty(),
                onAddClick = { showNewKitDialog = true },
                onNavigateToPro = actions.onNavigateToPro,
            )
        }

        if (!state.isPro) {
            item { FreeKitCapBanner() }
        }

        item {
            KitSelectorRow(
                kits = state.kits,
                activeKitId = activeKit?.id,
                onSelectKit = actions.onSelectKit,
                onRequestDelete = { kitPendingDelete = it },
            )
        }

        if (activeKit != null) {
            item {
                KitExportActionRow(
                    isPro = state.isPro,
                    onShareText = { shareText(context, activeKit.name, "text/plain", actions.onBuildPlainText()) },
                    onShareCsv = { shareText(context, "${activeKit.name}.csv", "text/csv", actions.onBuildCsv()) },
                    onExportPdf = {
                        if (!state.isPro) {
                            actions.onNavigateToPro()
                        } else {
                            scope.launch {
                                actions.onExportPdf().onSuccess { file ->
                                    sharePdfFile(context, activeKit.name, file)
                                }
                            }
                        }
                    },
                )
            }

            item {
                Text(
                    text = stringResource(R.string.kit_interval_matrix_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            items(state.intervalRows, key = { it.shellId }) { row ->
                ShellIntervalCard(
                    row = row,
                    onClick = { actions.onSelectShellAndTune(row.shellId) },
                )
            }

            item {
                DriftLogHeader(
                    isPro = state.isPro,
                    onAddDrift = { showDriftDialog = true },
                    onNavigateToPro = actions.onNavigateToPro,
                )
            }

            items(state.driftLogs, key = { it.id }) { log ->
                DriftLogCard(log = log)
            }
        }
    }

    if (showNewKitDialog) {
        NewKitDialog(
            onDismiss = { showNewKitDialog = false },
            onCreate = { name, venue, genre ->
                actions.onCreateKit(name, venue, genre)
                showNewKitDialog = false
            },
        )
    }

    if (showDriftDialog) {
        AddDriftDialog(
            onDismiss = { showDriftDialog = false },
            onConfirm = { model, notes ->
                actions.onAddDriftLog(model, notes)
                showDriftDialog = false
            },
        )
    }

    kitPendingDelete?.let { deleteId ->
        val kitName = state.kits.firstOrNull { it.id == deleteId }?.name.orEmpty()
        DeleteKitDialog(
            kitName = kitName,
            onDismiss = { kitPendingDelete = null },
            onConfirm = {
                actions.onDeleteKit(deleteId)
                kitPendingDelete = null
            },
        )
    }
}

@Composable
private fun KitMatrixHeader(
    canCreate: Boolean,
    onAddClick: () -> Unit,
    onNavigateToPro: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.kit_matrix_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Button(
            onClick = { if (canCreate) onAddClick() else onNavigateToPro() },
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

@Composable
private fun FreeKitCapBanner() {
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

@Composable
private fun KitSelectorRow(
    kits: List<DrumKit>,
    activeKitId: String?,
    onSelectKit: (String) -> Unit,
    onRequestDelete: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(kits, key = { it.id }) { kit ->
            FilterChip(
                selected = kit.id == activeKitId,
                onClick = { onSelectKit(kit.id) },
                label = { Text(kit.name, maxLines = 1) },
                trailingIcon = if (!kit.isDefault && kits.size > 1) {
                    {
                        IconButton(
                            onClick = { onRequestDelete(kit.id) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.kit_delete))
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KitExportActionRow(
    isPro: Boolean,
    onShareText: () -> Unit,
    onShareCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedButton(
            onClick = onShareText,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_share_text"),
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.kit_share_text))
        }

        OutlinedButton(
            onClick = onShareCsv,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_share_csv"),
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.kit_share_csv))
        }

        Button(
            onClick = onExportPdf,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.kit_export_pdf) + if (isPro) "" else "")
        }
    }
}

@Composable
private fun ShellIntervalCard(
    row: KitIntervalRow,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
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
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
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

@Composable
private fun DriftLogHeader(
    isPro: Boolean,
    onAddDrift: () -> Unit,
    onNavigateToPro: () -> Unit,
) {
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
            onClick = { if (isPro) onAddDrift() else onNavigateToPro() },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_add_drift_log"),
        ) {
            Text(stringResource(R.string.kit_add_drift_log))
        }
    }
}

@Composable
private fun DriftLogCard(log: HeadDriftLog) {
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
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewKitDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, GenrePreset) -> Unit,
) {
    var newKitName by rememberSaveable { mutableStateOf("") }
    var newKitVenue by rememberSaveable { mutableStateOf("") }
    var selectedGenreId by rememberSaveable { mutableStateOf(GenrePreset.MODERN_ROCK.id) }
    val selectedGenre = GenrePreset.entries.firstOrNull { it.id == selectedGenreId } ?: GenrePreset.MODERN_ROCK

    AlertDialog(
        onDismissRequest = onDismiss,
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
                onClick = { onCreate(newKitName, newKitVenue, selectedGenre) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_new_kit"),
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

@Composable
private fun AddDriftDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var headModel by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.kit_add_drift_log)) },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = headModel,
                    onValueChange = { headModel = it },
                    label = { Text(stringResource(R.string.kit_drift_head_hint)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_drift_head"),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.kit_drift_notes_hint)) },
                    modifier = Modifier.testTag("input_drift_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(headModel, notes) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_drift_log"),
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

@Composable
private fun DeleteKitDialog(
    kitName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.kit_delete_confirm_title)) },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                Text(stringResource(R.string.kit_delete_confirm_body, kitName))
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_delete_kit"),
            ) {
                Text(stringResource(R.string.kit_delete))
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

private fun shareText(context: Context, subject: String, mimeType: String, payload: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, payload)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}

private fun sharePdfFile(context: Context, title: String, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
