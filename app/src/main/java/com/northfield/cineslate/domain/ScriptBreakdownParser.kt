package com.northfield.cineslate.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BreakdownShotSuggestion(
    val sceneCode: String,
    val title: String,
    val shotSize: String,
    val lensMm: Int,
    val movement: String,
    val estMinutes: Int,
    val framingNote: String,
)

data class ScriptBreakdownResult(
    val shots: List<BreakdownShotSuggestion>,
    val usedCloudGemini: Boolean,
    val summaryNote: String,
)

object ScriptBreakdownParser {
    private const val MAX_SCRIPT_CHARS = 24_000
    private const val MAX_GENERATED_SHOTS = 40

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val sceneHeadingRegex = Regex(
        pattern = "^(?:INT\\.?/EXT\\.?|EXT\\.?/INT\\.?|INT\\.?|EXT\\.?|I/E)\\s+(.+)$",
        option = RegexOption.IGNORE_CASE,
    )

    private val characterCueRegex = Regex("^[A-Z0-9][A-Z0-9 '\\-()]{1,28}$")

    fun parseGeminiJsonResponse(rawText: String): List<BreakdownShotSuggestion> {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val startBracket = cleaned.indexOf('[')
        val endBracket = cleaned.lastIndexOf(']')
        if (startBracket < 0 || endBracket <= startBracket) {
            return emptyList()
        }

        val jsonArraySlice = cleaned.substring(startBracket, endBracket + 1)
        return runCatching {
            jsonCodec.decodeFromString<List<BreakdownShotSuggestion>>(jsonArraySlice)
                .take(MAX_GENERATED_SHOTS)
                .map { item ->
                    item.copy(
                        sceneCode = item.sceneCode.trim().ifBlank { "1A" }.take(12),
                        title = item.title.trim().ifBlank { "Master Shot" }.take(80),
                        shotSize = item.shotSize.trim().ifBlank { "MS" }.take(12),
                        lensMm = item.lensMm.coerceIn(10, 400),
                        movement = item.movement.trim().ifBlank { "STATIC" }.take(24),
                        estMinutes = item.estMinutes.coerceIn(5, 180),
                        framingNote = item.framingNote.trim().take(200),
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun parseOfflineFountain(rawScript: String): List<BreakdownShotSuggestion> {
        val bounded = rawScript.take(MAX_SCRIPT_CHARS)
        val lines = bounded.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()

        val suggestions = mutableListOf<BreakdownShotSuggestion>()
        var sceneNum = 0
        var lastSlug = "ESTABLISHING LOCATION"
        val spokenCharacters = mutableSetOf<String>()

        for (line in lines) {
            if (suggestions.size >= MAX_GENERATED_SHOTS) break

            val headingMatch = sceneHeadingRegex.matchEntire(line)
            if (headingMatch != null) {
                sceneNum++
                spokenCharacters.clear()
                lastSlug = headingMatch.groupValues[1].take(48).trim()
                val isExterior = line.uppercase().startsWith("EXT")
                suggestions += BreakdownShotSuggestion(
                    sceneCode = "${sceneNum}A",
                    title = "Master — $lastSlug",
                    shotSize = if (isExterior) "EWS" else "WS",
                    lensMm = if (isExterior) 24 else 28,
                    movement = if (isExterior) "DOLLY" else "STATIC",
                    estMinutes = if (isExterior) 35 else 25,
                    framingNote = "Establish $lastSlug geography and blocking.",
                )
                continue
            }

            if (characterCueRegex.matches(line) &&
                !line.startsWith("CUT TO") &&
                !line.startsWith("FADE") &&
                !line.startsWith("DISSOLVE")
            ) {
                val charName = line.substringBefore("(").trim().take(24)
                if (charName.isNotEmpty() && spokenCharacters.add(charName)) {
                    val activeScene = sceneNum.coerceAtLeast(1)
                    val letter = ('B' + (spokenCharacters.size - 1).coerceAtMost(24))
                    val isFirstSpeaker = spokenCharacters.size == 1
                    suggestions += BreakdownShotSuggestion(
                        sceneCode = "$activeScene$letter",
                        title = "$charName Coverage",
                        shotSize = if (isFirstSpeaker) "MS" else "OTS",
                        lensMm = if (isFirstSpeaker) 50 else 85,
                        movement = "STATIC",
                        estMinutes = 20,
                        framingNote = "Eyeline clean on $charName in $lastSlug.",
                    )
                }
                continue
            }

            val lower = line.lowercase()
            val hasActionCue = listOf("close on", "insert", "macro", "track", "run", "reveal", "handheld", "push in")
                .any { lower.contains(it) }
            if (hasActionCue) {
                val activeScene = sceneNum.coerceAtLeast(1)
                val suffix = ('A' + (suggestions.size % 25))
                val movement = when {
                    lower.contains("handheld") || lower.contains("run") -> "HANDHELD"
                    lower.contains("track") || lower.contains("push") -> "DOLLY"
                    else -> "STATIC"
                }
                val shotSize = when {
                    lower.contains("insert") || lower.contains("macro") -> "ECU"
                    lower.contains("close") -> "CU"
                    else -> "MCU"
                }
                val lens = when (shotSize) {
                    "ECU" -> 100
                    "CU" -> 85
                    else -> 35
                }
                suggestions += BreakdownShotSuggestion(
                    sceneCode = "$activeScene$suffix",
                    title = line.take(56),
                    shotSize = shotSize,
                    lensMm = lens,
                    movement = movement,
                    estMinutes = 15,
                    framingNote = line.take(140),
                )
            }
        }

        if (suggestions.isEmpty()) {
            suggestions += BreakdownShotSuggestion(
                sceneCode = "1A",
                title = lines.first().take(52),
                shotSize = "MS",
                lensMm = 35,
                movement = "STATIC",
                estMinutes = 20,
                framingNote = lines.take(2).joinToString(" ").take(140),
            )
        }

        return suggestions.take(MAX_GENERATED_SHOTS)
    }
}
