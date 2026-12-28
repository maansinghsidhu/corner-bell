package com.northfield.cornerbell.domain

import com.northfield.cornerbell.domain.engine.CsvAndImportSanitizer
import com.northfield.cornerbell.domain.engine.DefaultCombatCatalog
import com.northfield.cornerbell.domain.engine.MarkovComboGenerator
import com.northfield.cornerbell.domain.model.CampExportBundle
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.Discipline
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkovAndSanitizerTest {
    @Test
    fun `markov combo generator respects length bounds and emits valid phrases`() {
        val deck = DefaultCombatCatalog.defaultDecks.first()
        val random = Random(42)
        repeat(20) {
            val combo = MarkovComboGenerator.generate(deck, random = random)
            assertTrue(combo.tokens.size in deck.minComboLength..deck.maxComboLength)
            assertTrue(combo.teleprompterText.isNotBlank())
            assertTrue(combo.spokenPhrase.isNotBlank())
        }
    }

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes and quotes commas`() {
        assertEquals("'=cmd|' /C calc", CsvAndImportSanitizer.escapeCsvCell("=cmd|' /C calc"))
        assertEquals("'+SUM(A1:A2)", CsvAndImportSanitizer.escapeCsvCell("+SUM(A1:A2)"))
        assertEquals("'-1+1", CsvAndImportSanitizer.escapeCsvCell("-1+1"))
        assertEquals("'@IMPORT", CsvAndImportSanitizer.escapeCsvCell("@IMPORT"))
        assertEquals("\"jab, cross\"", CsvAndImportSanitizer.escapeCsvCell("jab, cross"))

        val session = CampSession(
            id = "s1",
            timestampEpochMs = 1_700_000_000_000L,
            presetName = "=EVIL()",
            discipline = Discipline.BOXING,
            roundsCompleted = 3,
            totalWorkSeconds = 540,
            tempoBpm = 30,
            rpe = 8,
            combosCalled = 24,
            notes = "Good \"hook\", sharp",
        )
        val csv = CsvAndImportSanitizer.exportSessionsCsv(listOf(session))
        assertTrue(csv.contains("'=EVIL()"))
        assertTrue(csv.contains("\"Good \"\"hook\"\", sharp\""))
    }

    @Test
    fun `import sanitizer rejects oversized payloads and malformed json`() {
        val emptyRes = CsvAndImportSanitizer.parseValidatedExportBundle("   ")
        assertTrue(emptyRes.isFailure)

        val hugePayload = "{\"schemaVersion\":1,\"exportedAtEpochMs\":0,\"notes\":\"${"x".repeat(5000)}\"}"
        val cappedRes = CsvAndImportSanitizer.parseValidatedExportBundle(hugePayload, maxBytes = 1024)
        assertTrue(cappedRes.isFailure)

        val validBundle = CampExportBundle(exportedAtEpochMs = 1_700_000_000_000L)
        val json = CsvAndImportSanitizer.exportBundleJson(validBundle)
        val parsed = CsvAndImportSanitizer.parseValidatedExportBundle(json)
        assertTrue(parsed.isSuccess)
        assertFalse(parsed.getOrThrow().exportedAtEpochMs == 0L)
    }
}
