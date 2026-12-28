package com.northfield.cornerbell.domain.engine

import com.northfield.cornerbell.domain.model.CampExportBundle
import com.northfield.cornerbell.domain.model.CampSession
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object CsvAndImportSanitizer {
    private val isoFormatter: DateTimeFormatter =
        DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        prettyPrint = true
    }

    private val dangerousFormulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart { it == ' ' }
        val neutralized = if (raw.isNotEmpty() && raw[0] in dangerousFormulaPrefixes) {
            "'$raw"
        } else if (trimmedStart.isNotEmpty() && trimmedStart[0] in dangerousFormulaPrefixes) {
            "'$raw"
        } else {
            raw
        }

        val needsQuoting = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportSessionsCsv(sessions: List<CampSession>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "id,timestamp_utc,preset_name,discipline,rounds_completed," +
                "work_seconds,tempo_bpm,rpe,combos_called,source,notes",
        )
        for (session in sessions) {
            val ts = isoFormatter.format(Instant.ofEpochMilli(session.timestampEpochMs))
            val row = listOf(
                session.id,
                ts,
                session.presetName,
                session.discipline.name,
                session.roundsCompleted.toString(),
                session.totalWorkSeconds.toString(),
                session.tempoBpm.toString(),
                session.rpe.toString(),
                session.combosCalled.toString(),
                session.source.name,
                session.notes,
            ).joinToString(",") { escapeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun exportBundleJson(bundle: CampExportBundle): String =
        json.encodeToString(CampExportBundle.serializer(), bundle)

    fun parseValidatedExportBundle(
        rawJson: String,
        maxBytes: Int = 2 * 1024 * 1024,
        maxRecordsPerCollection: Int = 5_000,
    ): Result<CampExportBundle> = runCatching {
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        require(bytes.isNotEmpty()) { "Import payload is empty" }
        require(bytes.size <= maxBytes) { "Import file exceeds ${maxBytes / 1024} KB safety limit" }
        val decoded = json.decodeFromString(CampExportBundle.serializer(), rawJson)
        require(decoded.presets.size <= maxRecordsPerCollection) { "Too many presets in import bundle" }
        require(decoded.decks.size <= maxRecordsPerCollection) { "Too many combo decks in import bundle" }
        require(decoded.sessions.size <= maxRecordsPerCollection) { "Too many camp sessions in import bundle" }
        decoded
    }
}
