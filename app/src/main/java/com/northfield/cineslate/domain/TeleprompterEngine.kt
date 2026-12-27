package com.northfield.cineslate.domain

import kotlin.math.ceil

object TeleprompterEngine {
    private val wordRegex = Regex("\\S+")

    fun countWords(scriptText: String): Int {
        if (scriptText.isBlank()) return 0
        return wordRegex.findAll(scriptText).count()
    }

    fun estimateReadDurationSeconds(
        scriptText: String,
        wordsPerMinute: Int,
    ): Int {
        val words = countWords(scriptText)
        if (words == 0) return 0
        val safeWpm = wordsPerMinute.coerceIn(50, 320)
        return ceil(words.toDouble() / safeWpm.toDouble() * 60.0).toInt().coerceAtLeast(1)
    }

    fun computeScrollPixelsPerSecond(
        scrollableRangePx: Float,
        scriptText: String,
        wordsPerMinute: Int,
    ): Float {
        if (scrollableRangePx <= 0f) return 0f
        val durationSec = estimateReadDurationSeconds(scriptText, wordsPerMinute).coerceAtLeast(1)
        return scrollableRangePx / durationSec.toFloat()
    }

    fun formatDurationMmSs(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return "%02d:%02d".format(minutes, seconds)
    }
}
