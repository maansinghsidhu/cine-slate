package com.northfield.cineslate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.WeakHashMap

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
        private val instances = WeakHashMap<Context, CineSlateDatabase>()

        fun getInstance(context: Context): CineSlateDatabase {
            val appContext = context.applicationContext ?: context
            return synchronized(this) {
                instances.getOrPut(appContext) {
                    Room.databaseBuilder(
                        appContext,
                        CineSlateDatabase::class.java,
                        "cineslate_production.db",
                    ).build()
                }
            }
        }
    }
}
