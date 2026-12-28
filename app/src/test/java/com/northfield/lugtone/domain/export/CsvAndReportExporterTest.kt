package com.northfield.lugtone.domain.export

import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.ShellType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvAndReportExporterTest {

    @Test
    fun `neutralizes csv formula injection prefixes`() {
        assertEquals("\"'=CMD('calc')\"", CsvAndReportExporter.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvAndReportExporter.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2+3\"", CsvAndReportExporter.sanitizeCsvCell("-2+3"))
        assertEquals("\"'@SUM(A1:A2)\"", CsvAndReportExporter.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'  =1\"", CsvAndReportExporter.sanitizeCsvCell("  =1"))
        assertEquals("\"Maple Snare\"", CsvAndReportExporter.sanitizeCsvCell("Maple Snare"))
    }

    @Test
    fun `encodes and decodes bounded json backup and rejects oversized payloads`() {
        val kit = DrumKit(
            id = "kit1",
            name = "Club Kit",
            genre = "Bebop Jazz",
            venue = "Blue Note",
            isDefault = true,
            shells = listOf(
                DrumShell("s1", "kit1", 0, "14\" Snare", ShellType.SNARE, 14, 8, 240.0, 310.0, emptyList(), emptyList()),
            ),
        )
        val json = CsvAndReportExporter.encodeBackupJson(listOf(kit), emptyList())
        val decoded = CsvAndReportExporter.decodeBackupJson(json)
        assertTrue(decoded.isSuccess)
        assertEquals("Club Kit", decoded.getOrThrow().kits.first().name)

        val oversized = "a".repeat(CsvAndReportExporter.MAX_IMPORT_BYTES + 128)
        assertTrue(CsvAndReportExporter.decodeBackupJson(oversized).isFailure)
    }
}
