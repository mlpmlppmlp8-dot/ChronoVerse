package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.DataSourceType
import com.example.model.EventCategory
import com.example.model.HistoricalEvent

@Entity(
    tableName = "cached_on_this_day_events",
    indices = [Index(value = ["month", "day"])]
)
data class CachedEventEntity(
    @PrimaryKey val id: String,
    val month: Int,
    val day: Int,
    val year: Int,
    val title: String,
    val summary: String,
    val categoryName: String,
    val thumbnailUrl: String?,
    val articleUrl: String?,
    val region: String,
    val sourceName: String,
    val cachedAtMillis: Long
) {
    fun toDomain(): HistoricalEvent = HistoricalEvent(
        id = id,
        month = month,
        day = day,
        year = year,
        title = title,
        summary = summary,
        category = runCatching { EventCategory.valueOf(categoryName) }.getOrDefault(EventCategory.EVENT),
        thumbnailUrl = thumbnailUrl,
        articleUrl = articleUrl,
        region = region,
        source = runCatching { DataSourceType.valueOf(sourceName) }.getOrDefault(DataSourceType.LIVE_WIKIPEDIA)
    )

    companion object {
        fun fromDomain(event: HistoricalEvent, now: Long = System.currentTimeMillis()): CachedEventEntity =
            CachedEventEntity(
                id = event.id,
                month = event.month,
                day = event.day,
                year = event.year,
                title = event.title,
                summary = event.summary,
                categoryName = event.category.name,
                thumbnailUrl = event.thumbnailUrl,
                articleUrl = event.articleUrl,
                region = event.region,
                sourceName = event.source.name,
                cachedAtMillis = now
            )
    }
}
