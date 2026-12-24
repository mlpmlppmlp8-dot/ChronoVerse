package com.example.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.HistoryRepository
import com.example.model.CivilizationPhase
import com.example.model.DataSourceType
import com.example.model.EventCategory
import com.example.model.HistoricalEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.random.Random

@Immutable
data class SelectedDate(
    val month: Int,
    val day: Int
) {
    val displayTitle: String
        get() = "${month}月${day}日"

    fun nextDay(): SelectedDate {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2024) // leap year so Feb 29 works smoothly
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return SelectedDate(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    fun previousDay(): SelectedDate {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2024)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return SelectedDate(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    companion object {
        fun today(): SelectedDate {
            val cal = Calendar.getInstance()
            return SelectedDate(
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun daysInMonth(month: Int): Int = when (month) {
            2 -> 29
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }
}

@Immutable
data class TodayHistoryUiState(
    val selectedDate: SelectedDate = SelectedDate.today(),
    val isToday: Boolean = true,
    val selectedCategory: EventCategory = EventCategory.ALL,
    val searchQuery: String = "",
    val events: List<HistoricalEvent> = emptyList(),
    val totalCountForDate: Int = 0,
    val isSyncing: Boolean = false,
    val isLiveData: Boolean = false,
    val syncNotice: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayHistoryViewModel(
    private val repository: HistoryRepository
) : ViewModel() {

    private val todayDate = SelectedDate.today()
    private val _selectedDate = MutableStateFlow(todayDate)
    private val _selectedCategory = MutableStateFlow(EventCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _syncNotice = MutableStateFlow<String?>(null)

    private val rawEventsFlow = _selectedDate.flatMapLatest { date ->
        repository.observeEventsForDate(date.month, date.day)
    }

    val uiState: StateFlow<TodayHistoryUiState> = combine(
        _selectedDate,
        _selectedCategory,
        _searchQuery,
        rawEventsFlow,
        combine(_isSyncing, _syncNotice) { syncing, notice -> syncing to notice }
    ) { date, category, query, allEvents, syncPair ->
        val trimmedQuery = query.trim()
        val filtered = allEvents.filter { event ->
            val matchesCategory = category == EventCategory.ALL || event.category == category
            val matchesQuery = trimmedQuery.isEmpty() ||
                event.title.contains(trimmedQuery, ignoreCase = true) ||
                event.summary.contains(trimmedQuery, ignoreCase = true) ||
                event.formattedYear.contains(trimmedQuery, ignoreCase = true) ||
                event.region.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        TodayHistoryUiState(
            selectedDate = date,
            isToday = date == todayDate,
            selectedCategory = category,
            searchQuery = query,
            events = filtered,
            totalCountForDate = allEvents.size,
            isSyncing = syncPair.first,
            isLiveData = allEvents.any { it.source == DataSourceType.LIVE_WIKIPEDIA },
            syncNotice = syncPair.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayHistoryUiState(selectedDate = todayDate)
    )

    init {
        syncCurrentDate(forceRefresh = false)
    }

    fun selectDate(month: Int, day: Int) {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, SelectedDate.daysInMonth(safeMonth))
        val target = SelectedDate(safeMonth, safeDay)
        if (_selectedDate.value != target) {
            _selectedDate.value = target
            _syncNotice.value = null
            syncCurrentDate(forceRefresh = false)
        }
    }

    fun stepDay(forward: Boolean) {
        val next = if (forward) _selectedDate.value.nextDay() else _selectedDate.value.previousDay()
        selectDate(next.month, next.day)
    }

    fun jumpToToday() {
        selectDate(todayDate.month, todayDate.day)
    }

    fun jumpToRandomDay() {
        val randomMonth = Random.nextInt(1, 13)
        val randomDay = Random.nextInt(1, SelectedDate.daysInMonth(randomMonth) + 1)
        selectDate(randomMonth, randomDay)
    }

    fun selectCategory(category: EventCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun retrySync() {
        syncCurrentDate(forceRefresh = true)
    }

    fun getEraContextForYear(year: Int): List<Pair<String, CivilizationPhase>> =
        repository.getEraContextForYear(year)

    suspend fun loadEventDetail(eventId: String): HistoricalEvent? =
        repository.getEventById(eventId)

    private fun syncCurrentDate(forceRefresh: Boolean) {
        val date = _selectedDate.value
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.syncEventsForDate(date.month, date.day, forceRefresh)
            _isSyncing.value = false
            _syncNotice.update {
                if (result.isFailure) "当前处于离线馆藏模式，连网后可同步维基实时史库" else null
            }
        }
    }

    class Factory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodayHistoryViewModel(repository) as T
        }
    }
}
