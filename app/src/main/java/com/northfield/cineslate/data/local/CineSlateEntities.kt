package com.northfield.cineslate.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "productions")
data class ProductionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val director: String,
    val dp: String,
    val cameraBody: String,
    val defaultFps: String,
    val defaultSensorId: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "shots",
    foreignKeys = [
        ForeignKey(
            entity = ProductionEntity::class,
            parentColumns = ["id"],
            childColumns = ["productionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("productionId"), Index(value = ["productionId", "sortOrder"])],
)
data class ShotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productionId: Long,
    val sortOrder: Int,
    val sceneCode: String,
    val shotNumber: Int,
    val title: String,
    val shotSize: String,
    val lensMm: Int,
    val movement: String,
    val framingNote: String,
    val estMinutes: Int,
    val status: String,
    val isCompleted: Boolean,
    val updatedAt: Long,
)

@Entity(
    tableName = "slate_takes",
    foreignKeys = [
        ForeignKey(
            entity = ProductionEntity::class,
            parentColumns = ["id"],
            childColumns = ["productionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("productionId")],
)
data class SlateTakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productionId: Long,
    val shotId: Long?,
    val roll: String,
    val scene: String,
    val takeNumber: Int,
    val timecodeStart: String,
    val timecodeDurationMs: Long,
    val fps: String,
    val cameraTag: String,
    val isMos: Boolean,
    val isCircled: Boolean,
    val notes: String,
    val createdAt: Long,
)

@Entity(
    tableName = "scripts",
    foreignKeys = [
        ForeignKey(
            entity = ProductionEntity::class,
            parentColumns = ["id"],
            childColumns = ["productionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("productionId")],
)
data class ScriptDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productionId: Long,
    val title: String,
    val bodyText: String,
    val defaultWpm: Int,
    val fontSizeSp: Int,
    val mirrorHorizontal: Boolean,
    val mirrorVertical: Boolean,
    val updatedAt: Long,
)

@Entity(tableName = "custom_sensors")
data class CustomSensorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val widthMm: Double,
    val heightMm: Double,
    val cocMm: Double,
    val createdAt: Long,
)
