package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoricalEventDao {

    @Query("SELECT * FROM cached_on_this_day_events WHERE month = :month AND day = :day ORDER BY year DESC")
    fun observeEventsForDate(month: Int, day: Int): Flow<List<CachedEventEntity>>

    @Query("SELECT MAX(cachedAtMillis) FROM cached_on_this_day_events WHERE month = :month AND day = :day")
    suspend fun getLastCachedTimestamp(month: Int, day: Int): Long?

    @Query("SELECT * FROM cached_on_this_day_events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: String): CachedEventEntity?

    @Query("DELETE FROM cached_on_this_day_events WHERE month = :month AND day = :day")
    suspend fun deleteEventsForDate(month: Int, day: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<CachedEventEntity>)

    @Transaction
    suspend fun replaceEventsForDate(month: Int, day: Int, events: List<CachedEventEntity>) {
        deleteEventsForDate(month, day)
        insertAll(events)
    }
}
