package com.example.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.HistoryRepository
import com.example.model.ButterflyChain
import com.example.model.CivilizationPhase
import com.example.model.CivilizationTrack
import com.example.model.ParallelCentury
import com.example.model.WorldEpoch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class CivilizationSnapshot(
    val track: CivilizationTrack,
    val activePhase: CivilizationPhase
)

@Immutable
data class AtlasUiState(
    val selectedYear: Int = 750,
    val selectedCivilizationId: String = "china",
    val snapshots: List<CivilizationSnapshot> = emptyList(),
    val epochs: List<WorldEpoch> = emptyList(),
    val parallelCenturies: List<ParallelCentury> = emptyList(),
    val selectedCenturyIndex: Int = 1,
    val butterflyChains: List<ButterflyChain> = emptyList(),
    val expandedButterflyId: String = "butterfly_1453"
) {
    val formattedYear: String
        get() = when {
            selectedYear < 0 -> "公元前 ${-selectedYear} 年"
            selectedYear == 0 -> "公元元年"
            else -> "公元 $selectedYear 年"
        }

    val selectedSnapshot: CivilizationSnapshot?
        get() = snapshots.firstOrNull { it.track.id == selectedCivilizationId } ?: snapshots.firstOrNull()
}

class AtlasViewModel(
    private val repository: HistoryRepository
) : ViewModel() {

    private val allCivs = repository.getCivilizations()
    private val allEpochs = repository.getWorldEpochs()
    private val allCenturies = repository.getParallelCenturies()
    private val allChains = repository.getButterflyChains()

    private val _uiState = MutableStateFlow(
        AtlasUiState(
            selectedYear = 750,
            selectedCivilizationId = allCivs.first().id,
            snapshots = computeSnapshots(750),
            epochs = allEpochs,
            parallelCenturies = allCenturies,
            selectedCenturyIndex = 1,
            butterflyChains = allChains,
            expandedButterflyId = allChains.first().id
        )
    )
    val uiState: StateFlow<AtlasUiState> = _uiState.asStateFlow()

    fun updateYear(year: Int) {
        val clamped = year.coerceIn(-3000, 2026)
        _uiState.update { state ->
            state.copy(
                selectedYear = clamped,
                snapshots = computeSnapshots(clamped)
            )
        }
    }

    fun selectCivilization(civId: String) {
        _uiState.update { it.copy(selectedCivilizationId = civId) }
    }

    fun selectParallelCentury(index: Int) {
        val safeIndex = index.coerceIn(0, (allCenturies.size - 1).coerceAtLeast(0))
        _uiState.update { it.copy(selectedCenturyIndex = safeIndex) }
    }

    fun toggleButterflyChain(chainId: String) {
        _uiState.update { state ->
            state.copy(
                expandedButterflyId = if (state.expandedButterflyId == chainId) "" else chainId
            )
        }
    }

    fun getEpochById(epochId: String): WorldEpoch? = repository.getEpochById(epochId)

    private fun computeSnapshots(year: Int): List<CivilizationSnapshot> {
        return allCivs.map { civ ->
            CivilizationSnapshot(track = civ, activePhase = civ.phaseAt(year))
        }
    }

    class Factory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AtlasViewModel(repository) as T
        }
    }
}
