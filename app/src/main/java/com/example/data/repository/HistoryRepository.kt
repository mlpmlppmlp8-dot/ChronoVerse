package com.example.data.repository

import android.content.Context
import com.example.data.curated.CuratedOnThisDayCatalog
import com.example.data.curated.WorldHistoryAtlasData
import com.example.data.local.CachedEventEntity
import com.example.data.local.ChronoDatabase
import com.example.data.local.HistoricalEventDao
import com.example.data.remote.NetworkClient
import com.example.data.remote.OnThisDayResponse
import com.example.data.remote.WikiEventDto
import com.example.data.remote.WikimediaApiService
import com.example.model.ButterflyChain
import com.example.model.CivilizationPhase
import com.example.model.CivilizationTrack
import com.example.model.DataSourceType
import com.example.model.EventCategory
import com.example.model.HistoricalEvent
import com.example.model.ParallelCentury
import com.example.model.TriviaEventItem
import com.example.model.WorldEpoch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Locale

class HistoryRepository(
    private val dao: HistoricalEventDao,
    private val zhWikiApi: WikimediaApiService,
    private val enWikiApi: WikimediaApiService
) {
    private val cacheTtlMillis = 12L * 60L * 60L * 1000L // 12 hours

    fun observeEventsForDate(month: Int, day: Int): Flow<List<HistoricalEvent>> {
        return dao.observeEventsForDate(month, day).map { cachedEntities ->
            if (cachedEntities.isNotEmpty()) {
                cachedEntities.map { it.toDomain() }
            } else {
                CuratedOnThisDayCatalog.getCuratedEventsForDate(month, day)
            }
        }
    }

    /**
     * Fetches fresh "On This Day" chronicles from Wikimedia REST API (Chinese primary, English fallback)
     * and stores them in Room for instant subsequent offline reads.
     */
    suspend fun syncEventsForDate(month: Int, day: Int, forceRefresh: Boolean = false): Result<Int> =
        withContext(Dispatchers.IO) {
            try {
                if (!forceRefresh) {
                    val lastCached = dao.getLastCachedTimestamp(month, day)
                    if (lastCached != null && (System.currentTimeMillis() - lastCached) < cacheTtlMillis) {
                        return@withContext Result.success(0)
                    }
                }

                val mm = String.format(Locale.US, "%02d", month)
                val dd = String.format(Locale.US, "%02d", day)

                val response: OnThisDayResponse = runCatching {
                    zhWikiApi.getOnThisDay(mm, dd)
                }.getOrElse {
                    enWikiApi.getOnThisDay(mm, dd)
                }

                val mappedEvents = mapResponseToEvents(month, day, response)
                if (mappedEvents.isNotEmpty()) {
                    val curatedExact = CuratedOnThisDayCatalog.getCuratedEventsForDate(month, day)
                        .filter { !it.id.startsWith("curated_fallback_") }
                    val merged = (curatedExact + mappedEvents)
                        .distinctBy { "${it.year}_${it.title.take(12)}" }
                        .sortedByDescending { it.year }

                    val now = System.currentTimeMillis()
                    dao.replaceEventsForDate(
                        month = month,
                        day = day,
                        events = merged.map { CachedEventEntity.fromDomain(it, now) }
                    )
                    Result.success(merged.size)
                } else {
                    Result.success(0)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun getEventById(eventId: String): HistoricalEvent? = withContext(Dispatchers.IO) {
        dao.getEventById(eventId)?.toDomain()
            ?: CuratedOnThisDayCatalog.findCuratedById(eventId)
    }

    fun getEraContextForYear(year: Int): List<Pair<String, CivilizationPhase>> =
        WorldHistoryAtlasData.eraContextForYear(year)

    fun getCivilizations(): List<CivilizationTrack> = WorldHistoryAtlasData.civilizations

    fun getWorldEpochs(): List<WorldEpoch> = WorldHistoryAtlasData.worldEpochs

    fun getEpochById(epochId: String): WorldEpoch? =
        WorldHistoryAtlasData.worldEpochs.firstOrNull { it.id == epochId }

    fun getParallelCenturies(): List<ParallelCentury> = WorldHistoryAtlasData.parallelCenturies

    fun getButterflyChains(): List<ButterflyChain> = WorldHistoryAtlasData.butterflyChains

    fun getTriviaPool(): List<TriviaEventItem> = WorldHistoryAtlasData.triviaPool

    private fun mapResponseToEvents(
        month: Int,
        day: Int,
        response: OnThisDayResponse
    ): List<HistoricalEvent> {
        val result = mutableListOf<HistoricalEvent>()

        fun appendCategory(
            dtos: List<WikiEventDto>?,
            category: EventCategory,
            limit: Int,
            tagPrefix: String
        ) {
            dtos.orEmpty().take(limit).forEachIndexed { idx, dto ->
                val rawText = dto.text?.trim().orEmpty()
                if (rawText.isBlank()) return@forEachIndexed
                val primaryPage = dto.pages?.firstOrNull()
                val title = primaryPage?.normalizedtitle?.takeIf { it.isNotBlank() }
                    ?: rawText.take(36)
                val summary = buildString {
                    append(rawText)
                    val extract = primaryPage?.extract?.trim()
                    if (!extract.isNullOrBlank() && !rawText.contains(extract.take(16))) {
                        append("\n\n")
                        append(extract)
                    }
                }
                val thumb = primaryPage?.thumbnail?.source
                val article = primaryPage?.contentUrls?.mobile?.page
                    ?: primaryPage?.contentUrls?.desktop?.page
                val year = dto.year ?: 0

                result.add(
                    HistoricalEvent(
                        id = "wiki_${month}_${day}_${tagPrefix}_${year}_$idx",
                        month = month,
                        day = day,
                        year = year,
                        title = title,
                        summary = summary,
                        category = category,
                        thumbnailUrl = thumb,
                        articleUrl = article,
                        region = inferRegionTag(rawText, category),
                        source = DataSourceType.LIVE_WIKIPEDIA
                    )
                )
            }
        }

        appendCategory(response.selected, EventCategory.EVENT, 12, "sel")
        appendCategory(response.events, EventCategory.EVENT, 24, "evt")
        appendCategory(response.births, EventCategory.BIRTH, 14, "bth")
        appendCategory(response.deaths, EventCategory.DEATH, 12, "dth")
        appendCategory(response.holidays, EventCategory.HOLIDAY, 6, "hol")

        return result
    }

    private fun inferRegionTag(text: String, category: EventCategory): String {
        return when {
            category == EventCategory.HOLIDAY -> "世界节庆"
            text.contains("中国") || text.contains("清") || text.contains("明") || text.contains("唐") || text.contains("汉") -> "华夏脉络"
            text.contains("航天") || text.contains("太空") || text.contains("月球") || text.contains("发现") || text.contains("发明") -> "科学探索"
            text.contains("美国") || text.contains("美洲") || text.contains("纽约") -> "美洲风云"
            text.contains("法国") || text.contains("英国") || text.contains("德国") || text.contains("罗马") || text.contains("欧洲") -> "欧洲史诗"
            text.contains("日本") || text.contains("朝鲜") || text.contains("亚洲") -> "亚太历史"
            else -> "全球纪事"
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: HistoryRepository? = null

        fun getInstance(context: Context): HistoryRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: run {
                    val db = ChronoDatabase.getInstance(context)
                    val okHttp = NetworkClient.createOkHttpClient(context)
                    HistoryRepository(
                        dao = db.historicalEventDao(),
                        zhWikiApi = NetworkClient.createZhWikiService(okHttp),
                        enWikiApi = NetworkClient.createEnWikiService(okHttp)
                    ).also { INSTANCE = it }
                }
            }
        }
    }
}
