package com.northfield.cineslate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductionEntity::class,
        ShotEntity::class,
        SlateTakeEntity::class,
        ScriptDocumentEntity::class,
        CustomSensorEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CineSlateDatabase : RoomDatabase() {
    abstract fun dao(): CineSlateDao

    companion object {
        @Volatile
        private var instance: CineSlateDatabase? = null

        fun getInstance(context: Context): CineSlateDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineSlateDatabase::class.java,
                    "cineslate_production.db",
                ).build().also { instance = it }
            }
        }
    }
}
