package com.northfield.lugtone.ui.advisor

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.northfield.lugtone.R
import com.northfield.lugtone.data.ai.AiTuningAdvice
import com.northfield.lugtone.data.ai.ShellTargetRecommendation
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.ui.LugToneUiState
import com.northfield.lugtone.ui.theme.TabularMonoMedium
import com.northfield.lugtone.ui.theme.TabularMonoSmall
import java.util.Locale

@Composable
fun AiAdvisorScreen(
    state: LugToneUiState,
    onAnalyzeKit: (GenrePreset, String, Bitmap?) -> Unit,
    onApplyAdvice: () -> Unit,
    onNavigateToPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedGenreId by rememberSaveable { mutableStateOf(GenrePreset.MODERN_ROCK.id) }
    var problemNotes by rememberSaveable { mutableStateOf("") }
    var photoUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val decodedBitmap = remember(photoUriString) {
        photoUriString?.let { raw ->
            runCatching {
                val uri = Uri.parse(raw)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> photoUriString = uri?.toString() }

    val selectedGenre = GenrePreset.entries.firstOrNull { it.id == selectedGenreId } ?: GenrePreset.MODERN_ROCK

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_advisor_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { AiAdvisorHeader() }

        if (!state.isPro) {
            item { AiProGateCard(onNavigateToPro = onNavigateToPro) }
        }

        item {
            AiInputCard(
                selectedGenreId = selectedGenreId,
                onSelectGenre = { selectedGenreId = it },
                problemNotes = problemNotes,
                onNotesChange = { problemNotes = it },
                hasPhoto = photoUriString != null,
                isAnalyzing = state.isAiAnalyzing,
                onPickPhoto = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onClearPhoto = { photoUriString = null },
                onRunAnalysis = {
                    if (state.isPro) {
                        onAnalyzeKit(selectedGenre, problemNotes, decodedBitmap)
                    } else {
                        onNavigateToPro()
                    }
                },
            )
        }

        state.aiAdvice?.let { advice ->
            item { AiResultSummaryCard(advice = advice, onApplyAdvice = onApplyAdvice) }
            items(advice.recommendations, key = { it.shellId }) { rec ->
                AiRecommendationRow(rec = rec)
            }
        }
    }
}

@Composable
private fun AiAdvisorHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = stringResource(R.string.ai_advisor_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.ai_advisor_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AiProGateCard(onNavigateToPro: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_pro_gate_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.ai_pro_gate_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(
                onClick = onNavigateToPro,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_ai_unlock_pro"),
            ) {
                Text(stringResource(R.string.ai_unlock_pro))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiInputCard(
    selectedGenreId: String,
    onSelectGenre: (String) -> Unit,
    problemNotes: String,
    onNotesChange: (String) -> Unit,
    hasPhoto: Boolean,
    isAnalyzing: Boolean,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onRunAnalysis: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.ai_genre_label), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GenrePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = preset.id == selectedGenreId,
                        onClick = { onSelectGenre(preset.id) },
                        label = { Text(preset.displayName) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_ai_genre_${preset.id}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_head_photo"),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_pick_photo))
                }

                if (hasPhoto) {
                    TextButton(
                        onClick = onClearPhoto,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.ai_clear_photo))
                    }
                }
            }

            if (hasPhoto) {
                Text(
                    text = stringResource(R.string.ai_photo_attached),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            OutlinedTextField(
                value = problemNotes,
                onValueChange = onNotesChange,
                label = { Text(stringResource(R.string.ai_problem_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_problem"),
            )

            Button(
                onClick = onRunAnalysis,
                enabled = !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_run_ai_advisor"),
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_analyzing))
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ai_analyze_cta))
                }
            }
        }
    }
}

@Composable
private fun AiResultSummaryCard(
    advice: AiTuningAdvice,
    onApplyAdvice: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_result"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = advice.summary,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = advice.buzzDiagnostics,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Button(
                onClick = onApplyAdvice,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_apply_ai_targets"),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.ai_apply_targets))
            }
        }
    }
}

@Composable
private fun AiRecommendationRow(rec: ShellTargetRecommendation) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = rec.shellName,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = "B ${String.format(Locale.US, "%.1f", rec.batterHz)} / R ${
                        String.format(Locale.US, "%.1f", rec.resoHz)
                    } Hz",
                    style = TabularMonoMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (rec.rationale.isNotBlank()) {
                Text(
                    text = rec.rationale,
                    style = TabularMonoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
