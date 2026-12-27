package com.northfield.cineslate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Room DAO consolidating CRUD queries across productions, shots, takes, scripts, and sensors.
@Dao
@Suppress("TooManyFunctions")
interface CineSlateDao {
    @Query("SELECT * FROM productions ORDER BY updatedAt DESC")
    fun observeProductions(): Flow<List<ProductionEntity>>

    @Query("SELECT COUNT(*) FROM productions")
    suspend fun countProductions(): Int

    @Query("SELECT * FROM productions WHERE id = :id LIMIT 1")
    suspend fun getProductionById(id: Long): ProductionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduction(entity: ProductionEntity): Long

    @Update
    suspend fun updateProduction(entity: ProductionEntity)

    @Query("DELETE FROM productions WHERE id = :id")
    suspend fun deleteProductionById(id: Long)

    @Query("SELECT * FROM shots WHERE productionId = :productionId ORDER BY sortOrder ASC, id ASC")
    fun observeShots(productionId: Long): Flow<List<ShotEntity>>

    @Query("SELECT * FROM shots WHERE productionId = :productionId ORDER BY sortOrder ASC, id ASC")
    suspend fun getShotsOnce(productionId: Long): List<ShotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShot(entity: ShotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShots(entities: List<ShotEntity>)

    @Update
    suspend fun updateShot(entity: ShotEntity)

    @Update
    suspend fun updateShots(entities: List<ShotEntity>)

    @Query("DELETE FROM shots WHERE id = :shotId")
    suspend fun deleteShotById(shotId: Long)

    @Query("SELECT * FROM slate_takes WHERE productionId = :productionId ORDER BY createdAt DESC, id DESC")
    fun observeTakes(productionId: Long): Flow<List<SlateTakeEntity>>

    @Query("SELECT * FROM slate_takes WHERE productionId = :productionId ORDER BY createdAt DESC, id DESC")
    suspend fun getTakesOnce(productionId: Long): List<SlateTakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTake(entity: SlateTakeEntity): Long

    @Update
    suspend fun updateTake(entity: SlateTakeEntity)

    @Query("DELETE FROM slate_takes WHERE id = :takeId")
    suspend fun deleteTakeById(takeId: Long)

    @Query("SELECT * FROM scripts WHERE productionId = :productionId ORDER BY updatedAt DESC LIMIT 1")
    fun observeScriptForProduction(productionId: Long): Flow<ScriptDocumentEntity?>

    @Query("SELECT * FROM scripts WHERE productionId = :productionId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getScriptOnce(productionId: Long): ScriptDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(entity: ScriptDocumentEntity): Long

    @Update
    suspend fun updateScript(entity: ScriptDocumentEntity)

    @Query("SELECT * FROM custom_sensors ORDER BY createdAt DESC")
    fun observeCustomSensors(): Flow<List<CustomSensorEntity>>

    @Query("SELECT * FROM custom_sensors ORDER BY createdAt DESC")
    suspend fun getCustomSensorsOnce(): List<CustomSensorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomSensor(entity: CustomSensorEntity): Long

    @Query("DELETE FROM custom_sensors WHERE id = :id")
    suspend fun deleteCustomSensorById(id: Long)

    @Transaction
    suspend fun replaceShotsOrder(shots: List<ShotEntity>) {
        updateShots(shots)
    }
}
