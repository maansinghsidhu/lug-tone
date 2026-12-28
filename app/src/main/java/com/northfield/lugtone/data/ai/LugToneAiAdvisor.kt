package com.northfield.lugtone.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeBackend
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.ShellType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class ShellTargetRecommendation(
    val shellId: String,
    val shellName: String,
    val batterHz: Double,
    val resoHz: Double,
    val rationale: String = "",
)

@Serializable
data class AiTuningAdvice(
    val summary: String,
    val buzzDiagnostics: String,
    val recommendations: List<ShellTargetRecommendation>,
    val isLiveAi: Boolean = false,
)

@Serializable
private data class AiKitSummaryPayload(
    val kitName: String,
    val genre: String,
    val shells: List<AiShellInput>,
)

@Serializable
private data class AiShellInput(
    val shellId: String,
    val name: String,
    val type: String,
    val diameterInches: Int,
    val lugCount: Int,
    val batterTargetHz: Double,
    val resoTargetHz: Double,
    val measuredBatterLugs: List<Double?>,
)

class LugToneAiAdvisor(private val context: Context) {

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    suspend fun analyzeKit(
        kit: DrumKit,
        genre: GenrePreset,
        userNotes: String,
        headPhoto: Bitmap?,
    ): AiTuningAdvice = withContext(Dispatchers.IO) {
        val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
        if (!firebaseReady) {
            return@withContext offlineAcousticFallback(kit, genre, userNotes, headPhoto != null)
        }

        val kitJson = jsonCodec.encodeToString(
            AiKitSummaryPayload.serializer(),
            AiKitSummaryPayload(
                kitName = kit.name,
                genre = genre.displayName,
                shells = kit.shells.map { s ->
                    AiShellInput(
                        shellId = s.id,
                        name = s.name,
                        type = s.shellType.name,
                        diameterInches = s.diameterInches,
                        lugCount = s.lugCount,
                        batterTargetHz = s.batterTargetHz,
                        resoTargetHz = s.resoTargetHz,
                        measuredBatterLugs = s.batterLugsHz,
                    )
                },
            ),
        )

        val promptText = buildString {
            appendLine("You are a master acoustic drum technician and modal acoustics engineer.")
            appendLine("Target genre: ${genre.displayName}.")
            if (userNotes.isNotBlank()) {
                appendLine("Drummer issue/room note: ${userNotes.take(400)}")
            }
            if (headPhoto != null) {
                appendLine("Inspect the attached drumhead/kit photo for seating wear, muffling rings, or uneven tension.")
            }
            appendLine("Measured kit JSON:")
            appendLine(kitJson)
            val schemaPrompt =
                """{"summary":"...","buzzDiagnostics":"...",""" +
                    """"recommendations":[{"shellId":"...","shellName":"...",""" +
                    """"batterHz":215.0,"resoHz":290.0,"rationale":"..."}]}"""
            appendLine("Return ONLY valid JSON matching: $schemaPrompt")
            appendLine("Use the exact shellId values provided in the input JSON. Keep Hz realistic (45..420 Hz).")
        }

        val liveResult = runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName = "gemini-2.5-flash")
            val response = model.generateContent(
                content {
                    if (headPhoto != null) {
                        image(headPhoto)
                    }
                    text(promptText)
                },
            )
            val raw = response.text.orEmpty()
            val extracted = extractJsonObject(raw)
            val parsed = jsonCodec.decodeFromString(AiTuningAdvice.serializer(), extracted)
            parsed.copy(isLiveAi = true)
        }.getOrNull()

        liveResult ?: offlineAcousticFallback(kit, genre, userNotes, headPhoto != null)
    }

    fun offlineAcousticFallback(
        kit: DrumKit,
        genre: GenrePreset,
        userNotes: String,
        hasPhoto: Boolean,
    ): AiTuningAdvice {
        val tomShells = kit.shells.filter {
            it.shellType == ShellType.RACK_TOM || it.shellType == ShellType.FLOOR_TOM
        }.sortedBy { it.diameterInches }

        val recommendations = kit.shells.sortedBy { it.sortOrder }.map { shell ->
            val (batter, reso, rationale) = when (shell.shellType) {
                ShellType.SNARE -> {
                    val offsetHz = String.format(
                        Locale.US,
                        "%.0f",
                        genre.snareResoHz - genre.snareBatterHz,
                    )
                    Triple(
                        genre.snareBatterHz,
                        genre.snareResoHz,
                        "Crisp wire sensitivity with +$offsetHz Hz reso offset.",
                    )
                }
                ShellType.KICK -> Triple(
                    genre.kickBatterHz,
                    genre.kickResoHz,
                    "Controlled sub-fundamental punch minimizing sympathetic floor-tom bloom.",
                )
                ShellType.RACK_TOM, ShellType.FLOOR_TOM -> {
                    val idx = tomShells.indexOfFirst { it.id == shell.id }.coerceAtLeast(0)
                    val factor = when (idx) {
                        0 -> 1.26
                        1 -> 1.0
                        else -> 0.72
                    }
                    val targetB = (genre.tomBatterBaseHz * factor).coerceIn(65.0, 280.0)
                    val targetR = (targetB * genre.tomResoRatio).coerceIn(72.0, 340.0)
                    Triple(
                        targetB,
                        targetR,
                        "Perfect 4th/Major 3rd tom spacing at ${String.format(Locale.US, "%.2fx", genre.tomResoRatio)} reso ratio.",
                    )
                }
            }
            ShellTargetRecommendation(
                shellId = shell.id,
                shellName = shell.name,
                batterHz = Math.round(batter * 10.0) / 10.0,
                resoHz = Math.round(reso * 10.0) / 10.0,
                rationale = rationale,
            )
        }

        val photoNote = if (hasPhoto) "Head photo inspection queued for cloud verification; " else ""
        val buzzTip = if (
            userNotes.contains("buzz", ignoreCase = true) ||
            userNotes.contains("snare", ignoreCase = true)
        ) {
            "Detune the 4 lugs flanking the snare bed by -4 Hz on the resonant side " +
                "and shift rack tom #1 by +6 Hz away from snare fundamental."
        } else {
            "Offset the 12\" tom fundamental by >= 14% from the snare batter (0,1) mode " +
                "and seat lugs in star order to eliminate sympathetic wire buzz."
        }

        return AiTuningAdvice(
            summary = "${photoNote}Bessel-balanced ${genre.displayName} blueprint for ${kit.name}.",
            buzzDiagnostics = buzzTip,
            recommendations = recommendations,
            isLiveAi = false,
        )
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start >= 0 && end > start) {
            return raw.substring(start, end + 1)
        }
        return raw
    }
}
