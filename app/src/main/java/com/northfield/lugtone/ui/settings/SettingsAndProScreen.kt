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

@Composable
fun SettingsAndProScreen(
    state: LugToneUiState,
    onPurchasePlan: (Activity, ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncVault: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleHapticLock: (Boolean) -> Unit,
    onAdjustA4Hz: (Double) -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var importJsonText by rememberSaveable { mutableStateOf("") }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        // Pro Status & Play Billing v8 Plans
        item {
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
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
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
                                onClick = { activity?.let { onPurchasePlan(it, plan) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_buy_${plan.productId}"),
                            ) {
                                Text(fullText)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { activity?.let { onPurchasePlan(it, plan) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_buy_${plan.productId}"),
                            ) {
                                Text(fullText)
                            }
                        }
                    }

                    TextButton(
                        onClick = onRestorePurchases,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_restore_purchases"),
                    ) {
                        Text(stringResource(R.string.pro_restore_purchases))
                    }

                    // Test Pro Preview switch for offline/QA verification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pro_debug_preview_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.pro_debug_preview_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.preferences.proPreviewEnabled,
                            onCheckedChange = onToggleProPreview,
                            modifier = Modifier.testTag("switch_pro_preview"),
                        )
                    }
                }
            }
        }

        // Cloud Kit Vault Sync (Optional Google Tenant Auth + Named Firestore)
        item {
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
                        Text(
                            text = stringResource(R.string.sync_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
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
                                onClick = { activity?.let(onSignInGoogle) },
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

        // Hardware & App Preferences
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.prefs_haptic_lock),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.prefs_haptic_lock_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.preferences.hapticLockEnabled,
                            onCheckedChange = onToggleHapticLock,
                            modifier = Modifier.testTag("switch_haptic_lock"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.prefs_dynamic_color),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.prefs_dynamic_color_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.preferences.dynamicColorEnabled,
                            onCheckedChange = onToggleDynamicColor,
                            modifier = Modifier.testTag("switch_dynamic_color"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.prefs_a4_reference,
                                state.preferences.a4ReferenceHz.toInt(),
                            ),
                            style = TabularMonoMedium,
                        )
                        Row {
                            IconButton(
                                onClick = { onAdjustA4Hz(state.preferences.a4ReferenceHz - 1.0) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-1 Hz")
                            }
                            IconButton(
                                onClick = { onAdjustA4Hz(state.preferences.a4ReferenceHz + 1.0) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+1 Hz")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val json = onExportBackupJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "LugTone Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(intent, "LugTone Backup"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_export_json"),
                        ) {
                            Text(stringResource(R.string.prefs_export_json))
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_import_json"),
                        ) {
                            Text(stringResource(R.string.prefs_import_json))
                        }
                    }

                    TextButton(
                        onClick = { showPrivacyDialog = true },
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
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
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
                    onClick = {
                        onImportBackupJson(importJsonText)
                        importJsonText = ""
                        showImportDialog = false
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_import_json"),
                ) {
                    Text(stringResource(R.string.workbench_apply))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_cancel))
                }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(stringResource(R.string.prefs_privacy_policy)) },
            text = {
                Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                    Text(stringResource(R.string.prefs_privacy_summary))
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.workbench_apply))
                }
            },
        )
    }
}
