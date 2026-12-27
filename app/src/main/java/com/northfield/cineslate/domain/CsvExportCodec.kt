package com.northfield.cineslate.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ShotExportItem(
    val sceneCode: String,
    val shotNumber: Int,
    val title: String,
    val shotSize: String,
    val lensMm: Int,
    val movement: String,
    val estMinutes: Int,
    val status: String,
    val framingNote: String,
)

@Serializable
data class TakeExportItem(
    val roll: String,
    val scene: String,
    val takeNumber: Int,
    val timecodeStart: String,
    val durationMs: Long,
    val fps: String,
    val cameraTag: String,
    val isMos: Boolean,
    val isCircled: Boolean,
    val notes: String,
)

@Serializable
data class ProductionBackupPayload(
    val schemaVersion: Int = 1,
    val productionTitle: String,
    val director: String,
    val dp: String,
    val cameraBody: String,
    val defaultFps: String,
    val defaultSensorId: String,
    val shots: List<ShotExportItem>,
    val takes: List<TakeExportItem>,
    val scriptTitle: String,
    val scriptBody: String,
)

object CsvExportCodec {
    private val formulaPrefixes = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val normalized = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val neutralized = if (normalized.isNotEmpty() && normalized[0] in formulaPrefixes) {
            "'$normalized"
        } else {
            normalized
        }
        val needsQuoting = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.startsWith(" ") ||
            neutralized.endsWith(" ")
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportShotListCsv(
        productionTitle: String,
        shots: List<ShotExportItem>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Production,Scene,Shot#,Title,Size,Lens(mm),Movement,Est(min),Status,FramingNote")
        for (shot in shots) {
            val row = listOf(
                productionTitle,
                shot.sceneCode,
                shot.shotNumber.toString(),
                shot.title,
                shot.shotSize,
                shot.lensMm.toString(),
                shot.movement,
                shot.estMinutes.toString(),
                shot.status,
                shot.framingNote,
            ).joinToString(",") { sanitizeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun exportTakesAle(
        productionTitle: String,
        takes: List<TakeExportItem>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Heading")
        sb.appendLine("FIELD_DELIM\tTABS")
        sb.appendLine("VIDEO_FORMAT\t1080p")
        sb.appendLine("FPS\t${takes.firstOrNull()?.fps ?: "24"}")
        sb.appendLine("")
        sb.appendLine("Column")
        sb.appendLine("Name\tTape\tStart\tDuration\tScene\tTake\tCamera\tCircled\tMOS\tComments")
        sb.appendLine("")
        sb.appendLine("Data")
        for (take in takes) {
            val clipName = "${productionTitle.take(18)}_${take.scene}_T${take.takeNumber}"
                .replace('\t', ' ')
                .replace('\n', ' ')
            val dur = TimecodeEngine.formatDurationBrief(take.durationMs)
            val cols = listOf(
                clipName,
                take.roll,
                take.timecodeStart,
                dur,
                take.scene,
                take.takeNumber.toString(),
                take.cameraTag,
                if (take.isCircled) "YES" else "NO",
                if (take.isMos) "MOS" else "SYNC",
                take.notes.replace('\t', ' ').replace('\n', ' '),
            )
            sb.appendLine(cols.joinToString("\t"))
        }
        return sb.toString()
    }
}

object ProductionBackupCodec {
    const val MAX_IMPORT_BYTES = 2_000_000
    const val MAX_IMPORT_SHOTS = 500
    const val MAX_IMPORT_TAKES = 1_000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: ProductionBackupPayload): String {
        return json.encodeToString(ProductionBackupPayload.serializer(), payload)
    }

    fun decodeBounded(rawJson: String): Result<ProductionBackupPayload> {
        val byteLen = rawJson.toByteArray(Charsets.UTF_8).size
        if (byteLen > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB safety limit ($byteLen bytes)."))
        }
        return runCatching {
            val parsed = json.decodeFromString(ProductionBackupPayload.serializer(), rawJson)
            require(parsed.productionTitle.isNotBlank()) { "Production title cannot be empty." }
            parsed.copy(
                productionTitle = parsed.productionTitle.trim().take(100),
                director = parsed.director.trim().take(80),
                dp = parsed.dp.trim().take(80),
                cameraBody = parsed.cameraBody.trim().take(80),
                shots = parsed.shots.take(MAX_IMPORT_SHOTS),
                takes = parsed.takes.take(MAX_IMPORT_TAKES),
                scriptTitle = parsed.scriptTitle.trim().take(100),
                scriptBody = parsed.scriptBody.take(100_000),
            )
        }
    }
}
