package com.northfield.lugtone.ui.settings

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.northfield.lugtone.R
import com.northfield.lugtone.data.billing.ProPlan
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.theme.TabularMonoMedium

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

@Composable
fun SettingsAndProScreen(
    state: LugToneUiState,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
        }

        item {
            ProPlansCard(
                state = state,
                onPurchase = { plan -> activity?.let { actions.onPurchasePlan(it, plan) } },
                onRestore = actions.onRestorePurchases,
                onToggleProPreview = actions.onToggleProPreview,
            )
        }

        item {
            CloudSyncCard(
                state = state,
                onSignIn = { activity?.let(actions.onSignInGoogle) },
                onSignOut = actions.onSignOut,
                onSyncVault = actions.onSyncVault,
            )
        }

        item {
            HardwarePreferencesCard(
                state = state,
                onToggleHapticLock = actions.onToggleHapticLock,
                onToggleDynamicColor = actions.onToggleDynamicColor,
                onAdjustA4Hz = actions.onAdjustA4Hz,
                onExportBackup = {
                    val json = actions.onExportBackupJson()
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_SUBJECT, "LugTone Backup")
                        putExtra(Intent.EXTRA_TEXT, json)
                    }
                    context.startActivity(Intent.createChooser(intent, "LugTone Backup"))
                },
                onShowImport = { showImportDialog = true },
                onShowPrivacy = { showPrivacyDialog = true },
            )
        }
    }

    if (showImportDialog) {
        ImportBackupDialog(
            onDismiss = { showImportDialog = false },
            onImport = { raw ->
                actions.onImportBackupJson(raw)
                showImportDialog = false
            },
        )
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun ProPlansCard(
    state: LugToneUiState,
    onPurchase: (ProPlan) -> Unit,
    onRestore: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (state.isPro) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.isPro) {
                        stringResource(R.string.pro_status_active)
                    } else {
                        stringResource(R.string.pro_status_free)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("txt_pro_status"),
                )
            }

            if (state.billing.hasPendingPurchase) {
                Text(
                    text = stringResource(R.string.pro_pending_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            ProPlan.entries.forEach { plan ->
                val label = when (plan) {
                    ProPlan.MONTHLY -> stringResource(R.string.pro_plan_monthly)
                    ProPlan.YEARLY -> stringResource(R.string.pro_plan_yearly)
                    ProPlan.LIFETIME -> stringResource(R.string.pro_plan_lifetime)
                }
                val livePrice = state.billing.formattedPrices[plan.productId]
                val fullText = if (livePrice != null) "$label ($livePrice)" else label

                if (plan == ProPlan.YEARLY) {
                    Button(
                        onClick = { onPurchase(plan) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_buy_${plan.productId}"),
                    ) { Text(fullText) }
                } else {
                    OutlinedButton(
                        onClick = { onPurchase(plan) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_buy_${plan.productId}"),
                    ) { Text(fullText) }
                }
            }

            TextButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.pro_restore_purchases))
            }

            TogglePreferenceRow(
                title = stringResource(R.string.pro_debug_preview_title),
                subtitle = stringResource(R.string.pro_debug_preview_desc),
                checked = state.preferences.proPreviewEnabled,
                onCheckedChange = onToggleProPreview,
                switchTag = "switch_pro_preview",
            )
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: LugToneUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncVault: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CloudSync, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(R.string.sync_title), style = MaterialTheme.typography.titleMedium)
            }
            val email = state.cloudAccount.email
            Text(
                text = if (email != null) {
                    stringResource(R.string.sync_signed_in_as, email)
                } else {
                    stringResource(R.string.sync_offline_ready)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.cloudAccount.uid == null) {
                    OutlinedButton(
                        onClick = onSignIn,
                        enabled = !state.cloudAccount.isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_sign_in"),
                    ) {
                        Text(stringResource(R.string.sync_sign_in_google))
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_sign_out"),
                    ) {
                        Text(stringResource(R.string.sync_sign_out))
                    }
                    Button(
                        onClick = onSyncVault,
                        enabled = !state.cloudAccount.isBusy && state.isPro,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_vault_now"),
                    ) {
                        Text(stringResource(R.string.sync_now))
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwarePreferencesCard(
    state: LugToneUiState,
    onToggleHapticLock: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onAdjustA4Hz: (Double) -> Unit,
    onExportBackup: () -> Unit,
    onShowImport: () -> Unit,
    onShowPrivacy: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TogglePreferenceRow(
                title = stringResource(R.string.prefs_haptic_lock),
                subtitle = stringResource(R.string.prefs_haptic_lock_desc),
                checked = state.preferences.hapticLockEnabled,
                onCheckedChange = onToggleHapticLock,
                switchTag = "switch_haptic_lock",
            )
            TogglePreferenceRow(
                title = stringResource(R.string.prefs_dynamic_color),
                subtitle = stringResource(R.string.prefs_dynamic_color_desc),
                checked = state.preferences.dynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor,
                switchTag = "switch_dynamic_color",
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.prefs_a4_reference, state.preferences.a4ReferenceHz.toInt()),
                    style = TabularMonoMedium,
                )
                Row {
                    IconButton(
                        onClick = { onAdjustA4Hz(state.preferences.a4ReferenceHz - 1.0) },
                        modifier = Modifier.size(48.dp),
                    ) { Icon(Icons.Default.Remove, contentDescription = "-1 Hz") }
                    IconButton(
                        onClick = { onAdjustA4Hz(state.preferences.a4ReferenceHz + 1.0) },
                        modifier = Modifier.size(48.dp),
                    ) { Icon(Icons.Default.Add, contentDescription = "+1 Hz") }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportBackup,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_json"),
                ) { Text(stringResource(R.string.prefs_export_json)) }
                OutlinedButton(
                    onClick = onShowImport,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_json"),
                ) { Text(stringResource(R.string.prefs_import_json)) }
            }
            TextButton(
                onClick = onShowPrivacy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
            ) {
                Icon(Icons.Default.Policy, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.prefs_privacy_policy))
            }
        }
    }
}

@Composable
private fun TogglePreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTag),
        )
    }
}

@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var importJsonText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.prefs_import_json)) },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    label = { Text(stringResource(R.string.prefs_import_json)) },
                    maxLines = 6,
                    modifier = Modifier.testTag("input_import_json"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(importJsonText) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_import_json"),
            ) { Text(stringResource(R.string.workbench_apply)) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) { Text(stringResource(R.string.workbench_cancel)) }
        },
    )
}

@Composable
private fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.prefs_privacy_policy)) },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                Text(stringResource(R.string.prefs_privacy_summary))
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) { Text(stringResource(R.string.workbench_apply)) }
        },
    )
}
