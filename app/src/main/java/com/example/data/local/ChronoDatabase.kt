package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CachedEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ChronoDatabase : RoomDatabase() {
    abstract fun historicalEventDao(): HistoricalEventDao

    companion object {
        @Volatile
        private var INSTANCE: ChronoDatabase? = null

        fun getInstance(context: Context): ChronoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChronoDatabase::class.java,
                    "chrono_atlas_cache.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
