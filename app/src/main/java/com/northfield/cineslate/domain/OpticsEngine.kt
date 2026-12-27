package com.northfield.cineslate.domain

import kotlin.math.atan
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.tan

data class CameraSensorPreset(
    val id: String,
    val name: String,
    val widthMm: Double,
    val heightMm: Double,
    val circleOfConfusionMm: Double,
    val isCustom: Boolean = false,
) {
    val diagonalMm: Double
        get() = hypot(widthMm, heightMm)

    val cropFactorFromFullFrame: Double
        get() = FULL_FRAME_DIAGONAL_MM / diagonalMm

    companion object {
        const val FULL_FRAME_WIDTH_MM = 36.0
        const val FULL_FRAME_HEIGHT_MM = 24.0
        val FULL_FRAME_DIAGONAL_MM: Double = hypot(FULL_FRAME_WIDTH_MM, FULL_FRAME_HEIGHT_MM)
    }
}

enum class AspectFrameGuide(
    val label: String,
    val ratio: Double,
) {
    SCOPE_239("2.39:1 Scope", 2.39),
    FLAT_185("1.85:1 Flat", 1.85),
    UHD_169("16:9 UHD", 16.0 / 9.0),
    OPEN_GATE_43("4:3 Open Gate", 4.0 / 3.0),
    VERTICAL_916("9:16 Vertical", 9.0 / 16.0),
}

enum class AnamorphicSqueeze(
    val factor: Double,
    val label: String,
) {
    SPHERICAL_1X(1.0, "1.0x Spherical"),
    ANAMORPHIC_133X(1.33, "1.33x Anamorphic"),
    ANAMORPHIC_18X(1.8, "1.8x Anamorphic"),
    ANAMORPHIC_20X(2.0, "2.0x Anamorphic"),
}

data class FovCalculation(
    val horizontalDeg: Double,
    val verticalDeg: Double,
    val diagonalDeg: Double,
    val equivalent35mmFocalLengthMm: Double,
    val cropFactor: Double,
    val sceneWidthMeters: Double,
    val sceneHeightMeters: Double,
    val effectiveAspectRatio: Double,
)

data class DofCalculation(
    val hyperfocalMeters: Double,
    val nearLimitMeters: Double,
    val farLimitMeters: Double,
    val totalDofMeters: Double,
    val isInfinityFar: Boolean,
    val inFrontPct: Int,
    val behindPct: Int,
)

object OpticsEngine {
    val builtInSensors: List<CameraSensorPreset> = listOf(
        CameraSensorPreset(
            id = "full_frame",
            name = "Full Frame 36x24",
            widthMm = 36.0,
            heightMm = 24.0,
            circleOfConfusionMm = 0.029,
        ),
        CameraSensorPreset(
            id = "arri_alexa_35",
            name = "ARRI Alexa 35 (S35)",
            widthMm = 27.99,
            heightMm = 19.22,
            circleOfConfusionMm = 0.022,
        ),
        CameraSensorPreset(
            id = "super_35",
            name = "Super 35 (3-Perf)",
            widthMm = 24.89,
            heightMm = 18.66,
            circleOfConfusionMm = 0.020,
        ),
        CameraSensorPreset(
            id = "red_vraptor_vv",
            name = "RED V-Raptor VV",
            widthMm = 40.96,
            heightMm = 21.60,
            circleOfConfusionMm = 0.031,
        ),
        CameraSensorPreset(
            id = "bmpcc_6k",
            name = "BMPCC 6K (S35)",
            widthMm = 23.10,
            heightMm = 12.99,
            circleOfConfusionMm = 0.018,
        ),
        CameraSensorPreset(
            id = "mft",
            name = "Micro Four Thirds",
            widthMm = 17.30,
            heightMm = 13.00,
            circleOfConfusionMm = 0.015,
        ),
        CameraSensorPreset(
            id = "aps_c",
            name = "APS-C Cinema",
            widthMm = 23.50,
            heightMm = 15.60,
            circleOfConfusionMm = 0.019,
        ),
        CameraSensorPreset(
            id = "mobile_1_128",
            name = "Mobile 1/1.28\" Main",
            widthMm = 9.80,
            heightMm = 7.30,
            circleOfConfusionMm = 0.008,
        ),
    )

    fun findSensor(
        id: String,
        customSensors: List<CameraSensorPreset> = emptyList(),
    ): CameraSensorPreset = (builtInSensors + customSensors).firstOrNull { it.id == id } ?: builtInSensors[1]

    fun calculateFov(
        sensor: CameraSensorPreset,
        focalLengthMm: Double,
        subjectDistanceMeters: Double,
        squeeze: AnamorphicSqueeze = AnamorphicSqueeze.SPHERICAL_1X,
    ): FovCalculation {
        val safeFocal = focalLengthMm.coerceIn(4.0, 600.0)
        val safeDistance = subjectDistanceMeters.coerceIn(0.25, 500.0)
        val effectiveWidthMm = (sensor.widthMm * squeeze.factor).coerceAtLeast(1.0)
        val safeHeightMm = sensor.heightMm.coerceAtLeast(1.0)
        val effectiveDiagMm = hypot(effectiveWidthMm, safeHeightMm)

        val hFovRad = 2.0 * atan(effectiveWidthMm / (2.0 * safeFocal))
        val vFovRad = 2.0 * atan(safeHeightMm / (2.0 * safeFocal))
        val dFovRad = 2.0 * atan(effectiveDiagMm / (2.0 * safeFocal))

        val sceneW = 2.0 * safeDistance * tan(hFovRad / 2.0)
        val sceneH = 2.0 * safeDistance * tan(vFovRad / 2.0)

        return FovCalculation(
            horizontalDeg = Math.toDegrees(hFovRad),
            verticalDeg = Math.toDegrees(vFovRad),
            diagonalDeg = Math.toDegrees(dFovRad),
            equivalent35mmFocalLengthMm = safeFocal * sensor.cropFactorFromFullFrame,
            cropFactor = sensor.cropFactorFromFullFrame,
            sceneWidthMeters = sceneW,
            sceneHeightMeters = sceneH,
            effectiveAspectRatio = effectiveWidthMm / safeHeightMm,
        )
    }

    fun calculateDof(
        sensor: CameraSensorPreset,
        focalLengthMm: Double,
        apertureTStop: Double,
        subjectDistanceMeters: Double,
    ): DofCalculation {
        val fMm = focalLengthMm.coerceIn(4.0, 600.0)
        val stop = apertureTStop.coerceIn(1.0, 32.0)
        val cocMm = sensor.circleOfConfusionMm.coerceIn(0.004, 0.05)
        val distanceMm = subjectDistanceMeters.coerceIn(0.25, 500.0) * 1000.0

        val hyperfocalMm = (fMm * fMm) / (stop * cocMm) + fMm
        val nearNumerator = distanceMm * (hyperfocalMm - fMm)
        val nearDenominator = (hyperfocalMm + distanceMm - (2.0 * fMm)).coerceAtLeast(1.0)
        val nearMm = (nearNumerator / nearDenominator).coerceAtLeast(fMm)

        val isInfinity = distanceMm >= (hyperfocalMm - fMm)
        val farMm = if (isInfinity) {
            Double.POSITIVE_INFINITY
        } else {
            val farDenom = (hyperfocalMm - distanceMm).coerceAtLeast(1.0)
            distanceMm * (hyperfocalMm - fMm) / farDenom
        }

        val nearMeters = nearMm / 1000.0
        val farMeters = if (isInfinity) Double.POSITIVE_INFINITY else farMm / 1000.0
        val totalMeters = if (isInfinity) Double.POSITIVE_INFINITY else (farMeters - nearMeters).coerceAtLeast(0.0)

        val (frontPct, behindPct) = if (isInfinity || totalMeters <= 0.0001) {
            0 to 100
        } else {
            val front = ((subjectDistanceMeters - nearMeters) / totalMeters * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
            front to (100 - front)
        }

        return DofCalculation(
            hyperfocalMeters = hyperfocalMm / 1000.0,
            nearLimitMeters = nearMeters,
            farLimitMeters = farMeters,
            totalDofMeters = totalMeters,
            isInfinityFar = isInfinity,
            inFrontPct = frontPct,
            behindPct = behindPct,
        )
    }
}
