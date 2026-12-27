package com.northfield.cineslate.domain

import kotlin.math.floor

enum class SmpteFrameRate(
    val label: String,
    val nominalFps: Int,
    val exactFps: Double,
    val isDropFrame: Boolean = false,
) {
    FPS_23_976("23.976", 24, 24000.0 / 1001.0),
    FPS_24("24", 24, 24.0),
    FPS_25("25", 25, 25.0),
    FPS_29_97("29.97 DF", 30, 30000.0 / 1001.0, isDropFrame = true),
    FPS_30("30", 30, 30.0),
    FPS_60("60", 60, 60.0),
    ;

    companion object {
        fun fromName(name: String): SmpteFrameRate {
            return entries.firstOrNull { it.name == name } ?: FPS_23_976
        }
    }
}

data class TimecodeParts(
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val frames: Int,
    val isDropFrame: Boolean,
) {
    fun format(): String {
        val sep = if (isDropFrame) ";" else ":"
        return "%02d:%02d:%02d%s%02d".format(hours, minutes, seconds, sep, frames)
    }
}

object TimecodeEngine {
    private const val HOURS_PER_DAY = 24L

    fun formatElapsedMs(
        elapsedMs: Long,
        fps: SmpteFrameRate,
        baseOffsetMs: Long = 0L,
    ): String {
        return partsFromMs(elapsedMs, fps, baseOffsetMs).format()
    }

    fun partsFromMs(
        elapsedMs: Long,
        fps: SmpteFrameRate,
        baseOffsetMs: Long = 0L,
    ): TimecodeParts {
        val totalMs = (elapsedMs.coerceAtLeast(0L) + baseOffsetMs.coerceAtLeast(0L))
        val totalFrames = floor(totalMs / 1000.0 * fps.exactFps).toLong().coerceAtLeast(0L)
        return partsFromTotalFrames(totalFrames, fps)
    }

    fun partsFromTotalFrames(
        totalFrames: Long,
        fps: SmpteFrameRate,
    ): TimecodeParts {
        val nominal = fps.nominalFps.toLong()
        val framesPerDay = nominal * 3600L * HOURS_PER_DAY
        val wrapped = ((totalFrames % framesPerDay) + framesPerDay) % framesPerDay

        if (!fps.isDropFrame) {
            val frames = (wrapped % nominal).toInt()
            val totalSeconds = wrapped / nominal
            val seconds = (totalSeconds % 60L).toInt()
            val totalMinutes = totalSeconds / 60L
            val minutes = (totalMinutes % 60L).toInt()
            val hours = ((totalMinutes / 60L) % HOURS_PER_DAY).toInt()
            return TimecodeParts(hours, minutes, seconds, frames, isDropFrame = false)
        }

        // Standard SMPTE 29.97 drop-frame adjustment (drop frames 00 & 01 at each minute except every 10th)
        val dropFrames = 2L
        val framesPer10Min = (nominal * 600L) - (dropFrames * 9L)
        val d = wrapped / framesPer10Min
        val m = wrapped % framesPer10Min
        val adjustedFrames = if (m >= dropFrames) {
            wrapped + dropFrames * 9L * d + dropFrames * ((m - dropFrames) / (nominal * 60L - dropFrames))
        } else {
            wrapped + dropFrames * 9L * d
        }

        val frames = (adjustedFrames % nominal).toInt()
        val totalSeconds = adjustedFrames / nominal
        val seconds = (totalSeconds % 60L).toInt()
        val totalMinutes = totalSeconds / 60L
        val minutes = (totalMinutes % 60L).toInt()
        val hours = ((totalMinutes / 60L) % HOURS_PER_DAY).toInt()
        return TimecodeParts(hours, minutes, seconds, frames, isDropFrame = true)
    }

    fun formatDurationBrief(durationMs: Long): String {
        val totalSec = (durationMs.coerceAtLeast(0L) / 1000L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return "%02d:%02d".format(min, sec)
    }

    fun nextSceneCode(currentScene: String): String {
        val trimmed = currentScene.trim().uppercase()
        if (trimmed.isEmpty()) return "1A"
        val digits = trimmed.takeWhile { it.isDigit() }
        val suffix = trimmed.drop(digits.length)
        return when {
            digits.isNotEmpty() && suffix.isEmpty() -> "${digits}A"
            digits.isNotEmpty() && suffix.length == 1 && suffix[0] in 'A'..'Y' ->
                "$digits${(suffix[0] + 1)}"
            digits.isNotEmpty() -> "${(digits.toIntOrNull() ?: 1) + 1}A"
            else -> "1A"
        }
    }
}
