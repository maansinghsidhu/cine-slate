package com.northfield.cineslate.domain

import kotlin.math.roundToInt

data class ShotScheduleInput(
    val estMinutes: Int,
    val isCompleted: Boolean,
)

data class TakeScheduleInput(
    val durationMs: Long,
    val isCircled: Boolean,
)

data class ScheduleVarianceSummary(
    val totalShots: Int,
    val completedShots: Int,
    val totalPlannedMinutes: Int,
    val remainingPlannedMinutes: Int,
    val loggedTakesCount: Int,
    val circledTakesCount: Int,
    val totalRecordedRollMinutes: Int,
    val varianceMinutes: Int,
    val paceLabel: String,
)

object ProductionAnalytics {
    fun computeScheduleVariance(
        shots: List<ShotScheduleInput>,
        takes: List<TakeScheduleInput>,
    ): ScheduleVarianceSummary {
        val totalShots = shots.size
        val completedShots = shots.count { it.isCompleted }
        val totalPlanned = shots.sumOf { it.estMinutes.coerceAtLeast(0) }
        val completedPlanned = shots.filter { it.isCompleted }.sumOf { it.estMinutes.coerceAtLeast(0) }
        val remainingPlanned = (totalPlanned - completedPlanned).coerceAtLeast(0)

        val totalTakeMs = takes.sumOf { it.durationMs.coerceAtLeast(0L) }
        val loggedMinutes = (totalTakeMs / 60_000.0).roundToInt()
        val circledCount = takes.count { it.isCircled }

        // Each completed setup typically requires ~3x recorded take duration in set turnarounds
        val estimatedActualCompletedMinutes = if (completedShots == 0) {
            0
        } else {
            (loggedMinutes * 2.5).roundToInt().coerceAtLeast(completedShots * 5)
        }
        val variance = if (completedShots == 0) 0 else estimatedActualCompletedMinutes - completedPlanned

        val paceLabel = when {
            completedShots == 0 -> "Not Started"
            variance > 10 -> "+${variance}m Behind"
            variance < -10 -> "${variance}m Ahead"
            else -> "On Schedule"
        }

        return ScheduleVarianceSummary(
            totalShots = totalShots,
            completedShots = completedShots,
            totalPlannedMinutes = totalPlanned,
            remainingPlannedMinutes = remainingPlanned,
            loggedTakesCount = takes.size,
            circledTakesCount = circledCount,
            totalRecordedRollMinutes = loggedMinutes,
            varianceMinutes = variance,
            paceLabel = paceLabel,
        )
    }
}
