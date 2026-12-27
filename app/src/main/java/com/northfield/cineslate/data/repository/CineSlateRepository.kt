package com.northfield.cineslate.data.repository

import com.northfield.cineslate.data.local.CineSlateDao
import com.northfield.cineslate.data.local.CustomSensorEntity
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.ScriptDocumentEntity
import com.northfield.cineslate.data.local.ShotEntity
import com.northfield.cineslate.data.local.SlateTakeEntity
import com.northfield.cineslate.data.preferences.CineSlatePreferences
import com.northfield.cineslate.domain.BreakdownShotSuggestion
import com.northfield.cineslate.domain.ProductionBackupCodec
import com.northfield.cineslate.domain.ProductionBackupPayload
import com.northfield.cineslate.domain.ShotExportItem
import com.northfield.cineslate.domain.TakeExportItem
import kotlinx.coroutines.flow.Flow

class CineSlateRepository(
    private val dao: CineSlateDao,
    private val prefs: CineSlatePreferences,
) {
    fun observeProductions(): Flow<List<ProductionEntity>> = dao.observeProductions()
    fun observeShots(productionId: Long): Flow<List<ShotEntity>> = dao.observeShots(productionId)
    fun observeTakes(productionId: Long): Flow<List<SlateTakeEntity>> = dao.observeTakes(productionId)
    fun observeScript(productionId: Long): Flow<ScriptDocumentEntity?> = dao.observeScriptForProduction(productionId)
    fun observeCustomSensors(): Flow<List<CustomSensorEntity>> = dao.observeCustomSensors()

    suspend fun ensureSeeded(): Long {
        val currentPrefs = prefs.getSnapshot()
        if (dao.countProductions() > 0 && currentPrefs.activeProductionId > 0L) {
            val existing = dao.getProductionById(currentPrefs.activeProductionId)
            if (existing != null) return existing.id
        }
        if (dao.countProductions() == 0) {
            val now = System.currentTimeMillis()
            val prodId = dao.insertProduction(
                ProductionEntity(
                    title = "Neon Harbor — Reel 01",
                    director = "M. Singh",
                    dp = "A. Rivera",
                    cameraBody = "ARRI Alexa 35",
                    defaultFps = "FPS_23_976",
                    defaultSensorId = "arri_alexa_35",
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            val starterShots = listOf(
                ShotEntity(
                    productionId = prodId,
                    sortOrder = 0,
                    sceneCode = "1A",
                    shotNumber = 1,
                    title = "Wet Pier Establishing",
                    shotSize = "EWS",
                    lensMm = 21,
                    movement = "DOLLY",
                    framingNote = "Low sodium vapor reflections, 2.39:1 horizon low.",
                    estMinutes = 35,
                    status = "SHOT",
                    isCompleted = true,
                    updatedAt = now,
                ),
                ShotEntity(
                    productionId = prodId,
                    sortOrder = 1,
                    sceneCode = "1B",
                    shotNumber = 2,
                    title = "Maya Checks Timecode",
                    shotSize = "CU",
                    lensMm = 50,
                    movement = "STATIC",
                    framingNote = "Shallow T2.0 focus pull from watch to eyes.",
                    estMinutes = 25,
                    status = "SETUP",
                    isCompleted = false,
                    updatedAt = now,
                ),
                ShotEntity(
                    productionId = prodId,
                    sortOrder = 2,
                    sceneCode = "1C",
                    shotNumber = 3,
                    title = "Walk & Talk Down Dock",
                    shotSize = "MS",
                    lensMm = 35,
                    movement = "STEADICAM",
                    framingNote = "Lead actors backward at brisk pace, keep crane backlit.",
                    estMinutes = 40,
                    status = "PLANNED",
                    isCompleted = false,
                    updatedAt = now,
                ),
                ShotEntity(
                    productionId = prodId,
                    sortOrder = 3,
                    sceneCode = "2A",
                    shotNumber = 4,
                    title = "Radio Briefcase Insert",
                    shotSize = "ECU",
                    lensMm = 85,
                    movement = "TILT",
                    framingNote = "Macro latch snap + red tally LED glint.",
                    estMinutes = 15,
                    status = "PLANNED",
                    isCompleted = false,
                    updatedAt = now,
                ),
            )
            dao.insertShots(starterShots)

            dao.insertTake(
                SlateTakeEntity(
                    productionId = prodId,
                    shotId = null,
                    roll = "A001",
                    scene = "1A",
                    takeNumber = 1,
                    timecodeStart = "01:14:22:08",
                    timecodeDurationMs = 38_000L,
                    fps = "23.976",
                    cameraTag = "A CAM",
                    isMos = false,
                    isCircled = true,
                    notes = "Clean dolly settle, hero boat horn at tail.",
                    createdAt = now - 300_000L,
                ),
            )

            dao.insertScript(
                ScriptDocumentEntity(
                    productionId = prodId,
                    title = "Scene 1 — Pier Monologue",
                    bodyText = """
                        EXT. NEON HARBOR PIER - NIGHT
                        
                        Rain beads on the sodium floodlights. MAYA checks her wrist monitor and steps toward the water.
                        
                        MAYA
                        Roll sound. We only get one tide window before the ferry cuts across the frame.
                        [BEAT]
                        Keep the 35mm low on the wet planks, hold two seconds after the horn, and follow me to the boat house.
                    """.trimIndent(),
                    defaultWpm = 140,
                    fontSizeSp = 30,
                    mirrorHorizontal = false,
                    mirrorVertical = false,
                    updatedAt = now,
                ),
            )

            prefs.setActiveProductionId(prodId)
            return prodId
        }

        val firstId = 1L
        prefs.setActiveProductionId(firstId)
        return firstId
    }

    suspend fun createProduction(
        title: String,
        director: String,
        dp: String,
        cameraBody: String,
        defaultFps: String,
        defaultSensorId: String,
    ): Long {
        val now = System.currentTimeMillis()
        val id = dao.insertProduction(
            ProductionEntity(
                title = title.trim().ifBlank { "Untitled Shoot" },
                director = director.trim(),
                dp = dp.trim(),
                cameraBody = cameraBody.trim().ifBlank { "Cinema Camera" },
                defaultFps = defaultFps,
                defaultSensorId = defaultSensorId,
                createdAt = now,
                updatedAt = now,
            ),
        )
        dao.insertScript(
            ScriptDocumentEntity(
                productionId = id,
                title = "Scene 1 Script",
                bodyText = "INT. STUDIO STAGE - DAY\n\nTALENT\nWelcome to set. Tap Play to scroll at your target WPM.",
                defaultWpm = 135,
                fontSizeSp = 30,
                mirrorHorizontal = false,
                mirrorVertical = false,
                updatedAt = now,
            ),
        )
        prefs.setActiveProductionId(id)
        return id
    }

    suspend fun addShot(
        productionId: Long,
        sceneCode: String,
        title: String,
        shotSize: String,
        lensMm: Int,
        movement: String,
        estMinutes: Int,
        framingNote: String,
    ) {
        val existing = dao.getShotsOnce(productionId)
        val nextSort = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val nextNum = (existing.maxOfOrNull { it.shotNumber } ?: 0) + 1
        dao.insertShot(
            ShotEntity(
                productionId = productionId,
                sortOrder = nextSort,
                sceneCode = sceneCode.trim().ifBlank { "1A" },
                shotNumber = nextNum,
                title = title.trim().ifBlank { "New Setup" },
                shotSize = shotSize.trim().ifBlank { "MS" },
                lensMm = lensMm.coerceIn(8, 600),
                movement = movement.trim().ifBlank { "STATIC" },
                framingNote = framingNote.trim(),
                estMinutes = estMinutes.coerceIn(5, 240),
                status = "PLANNED",
                isCompleted = false,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun appendBreakdownShots(
        productionId: Long,
        suggestions: List<BreakdownShotSuggestion>,
    ) {
        val existing = dao.getShotsOnce(productionId)
        var sort = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        var num = (existing.maxOfOrNull { it.shotNumber } ?: 0) + 1
        val now = System.currentTimeMillis()
        val entities = suggestions.map { item ->
            ShotEntity(
                productionId = productionId,
                sortOrder = sort++,
                sceneCode = item.sceneCode,
                shotNumber = num++,
                title = item.title,
                shotSize = item.shotSize,
                lensMm = item.lensMm,
                movement = item.movement,
                framingNote = item.framingNote,
                estMinutes = item.estMinutes,
                status = "PLANNED",
                isCompleted = false,
                updatedAt = now,
            )
        }
        dao.insertShots(entities)
    }

    suspend fun toggleShotCompleted(shot: ShotEntity) {
        val nextCompleted = !shot.isCompleted
        dao.updateShot(
            shot.copy(
                isCompleted = nextCompleted,
                status = if (nextCompleted) "SHOT" else "PLANNED",
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun moveShot(productionId: Long, shotId: Long, delta: Int) {
        val list = dao.getShotsOnce(productionId).toMutableList()
        val index = list.indexOfFirst { it.id == shotId }
        if (index < 0) return
        val target = (index + delta).coerceIn(0, list.lastIndex)
        if (target == index) return
        val moved = list.removeAt(index)
        list.add(target, moved)
        val reindexed = list.mapIndexed { idx, item ->
            item.copy(sortOrder = idx, updatedAt = System.currentTimeMillis())
        }
        dao.replaceShotsOrder(reindexed)
    }

    suspend fun deleteShot(shotId: Long) = dao.deleteShotById(shotId)

    suspend fun logSlateTake(
        productionId: Long,
        roll: String,
        scene: String,
        takeNumber: Int,
        timecodeStart: String,
        durationMs: Long,
        fps: String,
        cameraTag: String,
        isMos: Boolean,
        isCircled: Boolean,
        notes: String,
    ) {
        dao.insertTake(
            SlateTakeEntity(
                productionId = productionId,
                shotId = null,
                roll = roll.trim().ifBlank { "A001" },
                scene = scene.trim().ifBlank { "1A" },
                takeNumber = takeNumber.coerceAtLeast(1),
                timecodeStart = timecodeStart,
                timecodeDurationMs = durationMs.coerceAtLeast(0L),
                fps = fps,
                cameraTag = cameraTag.trim().ifBlank { "A CAM" },
                isMos = isMos,
                isCircled = isCircled,
                notes = notes.trim(),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleTakeCircled(take: SlateTakeEntity) {
        dao.updateTake(take.copy(isCircled = !take.isCircled))
    }

    suspend fun deleteTake(takeId: Long) = dao.deleteTakeById(takeId)

    suspend fun saveScript(
        productionId: Long,
        title: String,
        bodyText: String,
        defaultWpm: Int,
        fontSizeSp: Int,
        mirrorHorizontal: Boolean,
        mirrorVertical: Boolean,
    ) {
        val existing = dao.getScriptOnce(productionId)
        val now = System.currentTimeMillis()
        if (existing == null) {
            dao.insertScript(
                ScriptDocumentEntity(
                    productionId = productionId,
                    title = title.ifBlank { "Scene Script" },
                    bodyText = bodyText,
                    defaultWpm = defaultWpm.coerceIn(60, 260),
                    fontSizeSp = fontSizeSp.coerceIn(18, 54),
                    mirrorHorizontal = mirrorHorizontal,
                    mirrorVertical = mirrorVertical,
                    updatedAt = now,
                ),
            )
        } else {
            dao.updateScript(
                existing.copy(
                    title = title.ifBlank { existing.title },
                    bodyText = bodyText,
                    defaultWpm = defaultWpm.coerceIn(60, 260),
                    fontSizeSp = fontSizeSp.coerceIn(18, 54),
                    mirrorHorizontal = mirrorHorizontal,
                    mirrorVertical = mirrorVertical,
                    updatedAt = now,
                ),
            )
        }
    }

    suspend fun addCustomSensor(name: String, widthMm: Double, heightMm: Double, cocMm: Double) {
        dao.insertCustomSensor(
            CustomSensorEntity(
                name = name.trim().ifBlank { "Custom Sensor" }.take(40),
                widthMm = widthMm.coerceIn(4.0, 80.0),
                heightMm = heightMm.coerceIn(3.0, 60.0),
                cocMm = cocMm.coerceIn(0.005, 0.05),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteCustomSensor(id: Long) = dao.deleteCustomSensorById(id)

    suspend fun buildProductionJsonBackup(productionId: Long): String? {
        val prod = dao.getProductionById(productionId) ?: return null
        val shots = dao.getShotsOnce(productionId).map {
            ShotExportItem(
                sceneCode = it.sceneCode,
                shotNumber = it.shotNumber,
                title = it.title,
                shotSize = it.shotSize,
                lensMm = it.lensMm,
                movement = it.movement,
                estMinutes = it.estMinutes,
                status = it.status,
                framingNote = it.framingNote,
            )
        }
        val takes = dao.getTakesOnce(productionId).map {
            TakeExportItem(
                roll = it.roll,
                scene = it.scene,
                takeNumber = it.takeNumber,
                timecodeStart = it.timecodeStart,
                durationMs = it.timecodeDurationMs,
                fps = it.fps,
                cameraTag = it.cameraTag,
                isMos = it.isMos,
                isCircled = it.isCircled,
                notes = it.notes,
            )
        }
        val script = dao.getScriptOnce(productionId)
        return ProductionBackupCodec.encode(
            ProductionBackupPayload(
                productionTitle = prod.title,
                director = prod.director,
                dp = prod.dp,
                cameraBody = prod.cameraBody,
                defaultFps = prod.defaultFps,
                defaultSensorId = prod.defaultSensorId,
                shots = shots,
                takes = takes,
                scriptTitle = script?.title ?: "Scene Script",
                scriptBody = script?.bodyText ?: "",
            ),
        )
    }

    suspend fun importProductionJsonBackup(rawJson: String): Result<Long> {
        val decoded = ProductionBackupCodec.decodeBounded(rawJson)
        return decoded.mapCatching { payload ->
            val now = System.currentTimeMillis()
            val prodId = dao.insertProduction(
                ProductionEntity(
                    title = payload.productionTitle,
                    director = payload.director,
                    dp = payload.dp,
                    cameraBody = payload.cameraBody,
                    defaultFps = payload.defaultFps,
                    defaultSensorId = payload.defaultSensorId,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            val shotEntities = payload.shots.mapIndexed { idx, s ->
                ShotEntity(
                    productionId = prodId,
                    sortOrder = idx,
                    sceneCode = s.sceneCode,
                    shotNumber = s.shotNumber,
                    title = s.title,
                    shotSize = s.shotSize,
                    lensMm = s.lensMm,
                    movement = s.movement,
                    framingNote = s.framingNote,
                    estMinutes = s.estMinutes,
                    status = s.status,
                    isCompleted = s.status == "SHOT",
                    updatedAt = now,
                )
            }
            dao.insertShots(shotEntities)
            for (t in payload.takes) {
                dao.insertTake(
                    SlateTakeEntity(
                        productionId = prodId,
                        shotId = null,
                        roll = t.roll,
                        scene = t.scene,
                        takeNumber = t.takeNumber,
                        timecodeStart = t.timecodeStart,
                        timecodeDurationMs = t.durationMs,
                        fps = t.fps,
                        cameraTag = t.cameraTag,
                        isMos = t.isMos,
                        isCircled = t.isCircled,
                        notes = t.notes,
                        createdAt = now,
                    ),
                )
            }
            dao.insertScript(
                ScriptDocumentEntity(
                    productionId = prodId,
                    title = payload.scriptTitle.ifBlank { "Imported Script" },
                    bodyText = payload.scriptBody,
                    defaultWpm = 140,
                    fontSizeSp = 30,
                    mirrorHorizontal = false,
                    mirrorVertical = false,
                    updatedAt = now,
                ),
            )
            prefs.setActiveProductionId(prodId)
            prodId
        }
    }

    suspend fun getProductionSnapshot(productionId: Long): ProductionEntity? = dao.getProductionById(productionId)
    suspend fun getShotsSnapshot(productionId: Long): List<ShotEntity> = dao.getShotsOnce(productionId)
    suspend fun getTakesSnapshot(productionId: Long): List<SlateTakeEntity> = dao.getTakesOnce(productionId)
    suspend fun getScriptSnapshot(productionId: Long): ScriptDocumentEntity? = dao.getScriptOnce(productionId)
    suspend fun getCustomSensorsSnapshot(): List<CustomSensorEntity> = dao.getCustomSensorsOnce()
}
