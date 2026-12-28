package com.northfield.lugtone.domain.export

import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.HeadDriftLog
import com.northfield.lugtone.domain.model.KitIntervalRow
import com.northfield.lugtone.domain.model.LugToneBackupPayload
import java.util.Locale
import kotlinx.serialization.json.Json

/**
 * Exports sanitized CSV tuning cards, plain-text kit sheets, and size-bounded JSON backups.
 */
object CsvAndReportExporter {

    const val MAX_IMPORT_BYTES = 1_048_576
    const val MAX_IMPORT_KITS = 100

    private val jsonCodec = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    private fun startsWithFormulaTrigger(raw: String): Boolean {
        if (raw.isEmpty()) return false
        val trimmedLeading = raw.trimStart()
        return raw[0] in formulaTriggers ||
            (trimmedLeading.isNotEmpty() && trimmedLeading[0] in formulaTriggers)
    }

    fun sanitizeCsvCell(raw: String): String {
        val safe = if (startsWithFormulaTrigger(raw)) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportKitCsv(
        kit: DrumKit,
        intervals: List<KitIntervalRow>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Kit,Venue,Genre,Shell,DiameterIn,Lugs,BatterHz,ResoHz,Ratio,Note,IntervalFromPrev")
        val intervalById = intervals.associateBy { it.shellId }
        kit.shells.sortedBy { it.sortOrder }.forEach { shell ->
            val row = intervalById[shell.id]
            val cells = listOf(
                sanitizeCsvCell(kit.name),
                sanitizeCsvCell(kit.venue),
                sanitizeCsvCell(kit.genre),
                sanitizeCsvCell(shell.name),
                sanitizeCsvCell(shell.diameterInches.toString()),
                sanitizeCsvCell(shell.lugCount.toString()),
                sanitizeCsvCell(String.format(Locale.US, "%.1f", shell.batterTargetHz)),
                sanitizeCsvCell(String.format(Locale.US, "%.1f", shell.resoTargetHz)),
                sanitizeCsvCell(String.format(Locale.US, "%.2f", row?.ratioAssessment?.ratio ?: 1.0)),
                sanitizeCsvCell(row?.nearestNote ?: "--"),
                sanitizeCsvCell(row?.intervalFromPrevious ?: "-"),
            )
            sb.appendLine(cells.joinToString(","))
        }
        return sb.toString()
    }

    fun exportKitPlainText(
        kit: DrumKit,
        intervals: List<KitIntervalRow>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("LugTone Kit Sheet: ${kit.name}")
        sb.appendLine("Venue: ${kit.venue} | Genre: ${kit.genre}")
        sb.appendLine("----------------------------------------")
        val intervalById = intervals.associateBy { it.shellId }
        kit.shells.sortedBy { it.sortOrder }.forEach { shell ->
            val row = intervalById[shell.id]
            val note = row?.nearestNote ?: "--"
            val ratio = row?.ratioAssessment?.ratio ?: 1.0
            sb.appendLine(
                String.format(
                    Locale.US,
                    "%s (%d\", %d lugs): Batter %.1f Hz (%s) / Reso %.1f Hz (%.2fx)",
                    shell.name,
                    shell.diameterInches,
                    shell.lugCount,
                    shell.batterTargetHz,
                    note,
                    shell.resoTargetHz,
                    ratio,
                ),
            )
        }
        return sb.toString()
    }

    fun encodeBackupJson(kits: List<DrumKit>, driftLogs: List<HeadDriftLog>): String {
        val payload = LugToneBackupPayload(
            schemaVersion = 1,
            exportedAt = System.currentTimeMillis(),
            kits = kits,
            driftLogs = driftLogs,
        )
        return jsonCodec.encodeToString(LugToneBackupPayload.serializer(), payload)
    }

    fun decodeBackupJson(rawJson: String): Result<LugToneBackupPayload> = runCatching {
        val byteSize = rawJson.toByteArray(Charsets.UTF_8).size
        require(byteSize <= MAX_IMPORT_BYTES) {
            "Backup exceeds maximum 1 MB import limit ($byteSize bytes)."
        }
        val payload = jsonCodec.decodeFromString(LugToneBackupPayload.serializer(), rawJson)
        require(payload.kits.size <= MAX_IMPORT_KITS) {
            "Backup exceeds maximum $MAX_IMPORT_KITS kits."
        }
        require(payload.kits.all { it.shells.size <= 32 }) {
            "Shell count per kit exceeds safety bound."
        }
        payload
    }
}
