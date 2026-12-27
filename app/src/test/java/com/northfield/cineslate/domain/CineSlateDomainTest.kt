package com.northfield.cineslate.domain

import com.northfield.cineslate.data.billing.AppTier
import com.northfield.cineslate.data.billing.EntitlementPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CineSlateDomainTest {
    @Test
    fun opticsEngine_fullFrame50mm_matchesOpticalFormula() {
        val ff = OpticsEngine.findSensor("full_frame")
        val fov = OpticsEngine.calculateFov(
            sensor = ff,
            focalLengthMm = 50.0,
            subjectDistanceMeters = 5.0,
            squeeze = AnamorphicSqueeze.SPHERICAL_1X,
        )
        // 2 * atan(36 / 100) = ~39.598 deg
        assertEquals(39.6, fov.horizontalDeg, 0.15)
        assertEquals(27.0, fov.verticalDeg, 0.2)
        assertEquals(50.0, fov.equivalent35mmFocalLengthMm, 0.1)
        assertTrue(fov.sceneWidthMeters > 3.5 && fov.sceneWidthMeters < 3.7)
    }

    @Test
    fun opticsEngine_anamorphicSqueeze_widensHorizontalFov() {
        val s35 = OpticsEngine.findSensor("arri_alexa_35")
        val spherical = OpticsEngine.calculateFov(s35, 35.0, 3.0, AnamorphicSqueeze.SPHERICAL_1X)
        val anamorphic = OpticsEngine.calculateFov(s35, 35.0, 3.0, AnamorphicSqueeze.ANAMORPHIC_20X)
        assertTrue(anamorphic.horizontalDeg > spherical.horizontalDeg + 25.0)
    }

    @Test
    fun opticsEngine_dofHyperfocalAndInfinityBoundary() {
        val ff = OpticsEngine.findSensor("full_frame")
        val dofClose = OpticsEngine.calculateDof(ff, 50.0, 2.0, 3.0)
        assertFalse(dofClose.isInfinityFar)
        assertTrue(dofClose.nearLimitMeters < 3.0)
        assertTrue(dofClose.farLimitMeters > 3.0)
        assertEquals(100, dofClose.inFrontPct + dofClose.behindPct)

        val dofFar = OpticsEngine.calculateDof(ff, 24.0, 8.0, 12.0)
        assertTrue(dofFar.isInfinityFar)
        assertEquals(Double.POSITIVE_INFINITY, dofFar.farLimitMeters, 0.0)
    }

    @Test
    fun timecodeEngine_formatsDropAndNonDropCorrectly() {
        val tc24 = TimecodeEngine.formatElapsedMs(elapsedMs = 1500L, fps = SmpteFrameRate.FPS_24)
        assertEquals("00:00:01:12", tc24)

        val tcDrop = TimecodeEngine.formatElapsedMs(elapsedMs = 60_100L, fps = SmpteFrameRate.FPS_29_97)
        assertTrue(tcDrop.contains(";"))
        assertEquals("1B", TimecodeEngine.nextSceneCode("1A"))
        assertEquals("2A", TimecodeEngine.nextSceneCode("1Z"))
    }

    @Test
    fun teleprompterEngine_wordCountAndScrollVelocity() {
        val script = "Roll sound. Action on the wet pier before the ferry arrives."
        assertEquals(11, TeleprompterEngine.countWords(script))
        val seconds = TeleprompterEngine.estimateReadDurationSeconds(script, 132)
        assertEquals(5, seconds)
        assertEquals("01:05", TeleprompterEngine.formatDurationMmSs(65))
        val pxPerSec = TeleprompterEngine.computeScrollPixelsPerSecond(500f, script, 132)
        assertEquals(100f, pxPerSec, 0.1f)
    }

    @Test
    fun scriptBreakdownParser_extractsFountainAndJsonSafely() {
        val fountain = """
            INT. SUBWAY PLATFORM - NIGHT
            
            ELENA
            Check the lens gate before the train pulls in.
            Close on the brass watch face.
        """.trimIndent()
        val offline = ScriptBreakdownParser.parseOfflineFountain(fountain)
        assertTrue(offline.size >= 2)
        assertEquals("1A", offline.first().sceneCode)

        val fencedJson = """
            ```json
            [
              {"sceneCode":"4A","title":"Hero Steadicam Reveal","shotSize":"MS","lensMm":35,"movement":"STEADICAM","estMinutes":30,"framingNote":"Low angle"}
            ]
            ```
        """.trimIndent()
        val parsed = ScriptBreakdownParser.parseGeminiJsonResponse(fencedJson)
        assertEquals(1, parsed.size)
        assertEquals("4A", parsed.first().sceneCode)
        assertEquals(35, parsed.first().lensMm)
    }

    @Test
    fun csvExportCodec_escapesFormulaInjectionWithoutDoubleQuoting() {
        assertEquals("'=CMD()", CsvExportCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("\"'=SUM(A1,B1)\"", CsvExportCodec.sanitizeCsvCell("=SUM(A1,B1)"))
        assertEquals("'+123", CsvExportCodec.sanitizeCsvCell("+123"))
        assertEquals("'-danger", CsvExportCodec.sanitizeCsvCell("-danger"))
        assertEquals("'@evil", CsvExportCodec.sanitizeCsvCell("@evil"))

        val csv = CsvExportCodec.exportShotListCsv(
            productionTitle = "Test, Shoot",
            shots = listOf(
                ShotExportItem("1A", 1, "=Formula", "CU", 50, "STATIC", 20, "PLANNED", "Note"),
            ),
        )
        assertTrue(csv.contains("\"Test, Shoot\""))
        assertTrue(csv.contains("'=Formula"))
    }

    @Test
    fun productionBackupCodec_rejectsOversizedPayloadsAndCapsShots() {
        val payload = ProductionBackupPayload(
            productionTitle = "Short Film",
            director = "Dir",
            dp = "DP",
            cameraBody = "Alexa 35",
            defaultFps = "FPS_24",
            defaultSensorId = "arri_alexa_35",
            shots = List(5) { ShotExportItem("1A", it + 1, "Shot $it", "MS", 35, "STATIC", 15, "PLANNED", "") },
            takes = emptyList(),
            scriptTitle = "Scene 1",
            scriptBody = "Hello set",
        )
        val encoded = ProductionBackupCodec.encode(payload)
        val decoded = ProductionBackupCodec.decodeBounded(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(5, decoded.getOrThrow().shots.size)

        val oversized = "x".repeat(ProductionBackupCodec.MAX_IMPORT_BYTES + 10)
        assertTrue(ProductionBackupCodec.decodeBounded(oversized).isFailure)
    }

    @Test
    fun productionAnalytics_computesScheduleVariance() {
        val summary = ProductionAnalytics.computeScheduleVariance(
            shots = listOf(
                ShotScheduleInput(estMinutes = 30, isCompleted = true),
                ShotScheduleInput(estMinutes = 20, isCompleted = false),
            ),
            takes = listOf(
                TakeScheduleInput(durationMs = 120_000L, isCircled = true),
            ),
        )
        assertEquals(2, summary.totalShots)
        assertEquals(1, summary.completedShots)
        assertEquals(20, summary.remainingPlannedMinutes)
        assertEquals(1, summary.circledTakesCount)
    }

    @Test
    fun entitlementPolicy_neverUnlocksOnPendingPurchaseAlone() {
        assertEquals(
            AppTier.FREE,
            EntitlementPolicy.resolveTier(
                hasVerifiedPurchase = false,
                hasPendingPurchase = true,
                previewEnabled = true,
            ),
        )
        assertEquals(
            AppTier.PRO,
            EntitlementPolicy.resolveTier(
                hasVerifiedPurchase = true,
                hasPendingPurchase = false,
                previewEnabled = false,
            ),
        )
        assertEquals(
            AppTier.PRO,
            EntitlementPolicy.resolveTier(
                hasVerifiedPurchase = false,
                hasPendingPurchase = false,
                previewEnabled = true,
            ),
        )
    }
}
