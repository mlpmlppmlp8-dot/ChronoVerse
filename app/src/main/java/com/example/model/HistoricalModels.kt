package com.example.model

import androidx.compose.runtime.Immutable

enum class EventCategory(val label: String) {
    ALL("全部史料"),
    EVENT("重大事件"),
    BIRTH("历史诞辰"),
    DEATH("伟人逝世"),
    HOLIDAY("节庆纪念")
}

enum class DataSourceType {
    LIVE_WIKIPEDIA,
    CURATED_ARCHIVE
}

@Immutable
data class HistoricalEvent(
    val id: String,
    val month: Int,
    val day: Int,
    val year: Int,
    val title: String,
    val summary: String,
    val category: EventCategory,
    val thumbnailUrl: String? = null,
    val articleUrl: String? = null,
    val region: String = "世界史",
    val source: DataSourceType = DataSourceType.CURATED_ARCHIVE
) {
    val formattedYear: String
        get() = when {
            year == 0 -> "传统节日"
            year < 0 -> "前 ${-year}"
            else -> year.toString()
        }

    val yearBadgeSuffix: String
        get() = when {
            year == 0 -> "纪念日"
            year < 0 -> "公元前"
            else -> "公元"
        }

    fun yearsAgoFrom(currentYear: Int = 2026): String? {
        if (year == 0) return null
        val diff = if (year < 0) currentYear - year - 1 else currentYear - year
        return if (diff > 0) "距今 $diff 年" else "当代纪元"
    }
}

@Immutable
data class CivilizationPhase(
    val startYear: Int,
    val endYear: Int,
    val empireName: String,
    val capital: String,
    val highlight: String,
    val landmark: String
)

@Immutable
data class CivilizationTrack(
    val id: String,
    val name: String,
    val regionTag: String,
    val accentColorHex: Long,
    val orbitIndex: Int,
    val phases: List<CivilizationPhase>
) {
    fun phaseAt(year: Int): CivilizationPhase {
        return phases.firstOrNull { year in it.startYear..it.endYear }
            ?: phases.minByOrNull { kotlin.math.abs(((it.startYear + it.endYear) / 2) - year) }
            ?: phases.first()
    }
}

enum class EpochArtwork {
    HERO_CHRONICLE,
    ERA_ANCIENT,
    ERA_VOYAGE
}

@Immutable
data class WorldEpoch(
    val id: String,
    val title: String,
    val subtitle: String,
    val spanText: String,
    val startYear: Int,
    val endYear: Int,
    val artwork: EpochArtwork,
    val summary: String,
    val milestones: List<String>,
    val inventions: List<String>,
    val figures: List<String>
)

@Immutable
data class ParallelEvent(
    val yearText: String,
    val title: String,
    val detail: String,
    val tag: String
)

@Immutable
data class ParallelCentury(
    val id: String,
    val centuryLabel: String,
    val themeTitle: String,
    val eastHeading: String,
    val westHeading: String,
    val collisionNote: String,
    val eastEvents: List<ParallelEvent>,
    val westEvents: List<ParallelEvent>
)

@Immutable
data class ButterflyStep(
    val yearText: String,
    val title: String,
    val consequence: String
)

@Immutable
data class ButterflyChain(
    val id: String,
    val title: String,
    val triggerYear: String,
    val triggerEvent: String,
    val steps: List<ButterflyStep>,
    val modernImpact: String
)

@Immutable
data class TriviaEventItem(
    val id: String,
    val year: Int,
    val title: String,
    val region: String,
    val hint: String,
    val detail: String
) {
    val formattedYear: String
        get() = if (year < 0) "公元前 ${-year} 年" else "公元 $year 年"
}
