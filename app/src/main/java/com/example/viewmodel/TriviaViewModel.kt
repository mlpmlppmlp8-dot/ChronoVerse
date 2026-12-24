package com.example.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.HistoryRepository
import com.example.model.TriviaEventItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

enum class TriviaMode {
    CHRONO_DUEL,
    YEAR_GUESSER
}

@Immutable
data class TriviaUiState(
    val mode: TriviaMode = TriviaMode.CHRONO_DUEL,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val roundNumber: Int = 1,
    val duelLeft: TriviaEventItem? = null,
    val duelRight: TriviaEventItem? = null,
    val selectedDuelId: String? = null,
    val yearTarget: TriviaEventItem? = null,
    val guessedYear: Int = 1000,
    val isRoundRevealed: Boolean = false,
    val lastRoundCorrect: Boolean = false,
    val lastRoundPoints: Int = 0,
    val feedbackDetail: String = ""
) {
    val rankTitle: String
        get() = when {
            score >= 1200 -> "太史令 · 宙斯级大史官"
            score >= 700 -> "翰林学士 · 文明守望者"
            score >= 300 -> "博古通今 · 时空行者"
            else -> "史海初探 · 见习记录官"
        }
}

class TriviaViewModel(
    repository: HistoryRepository
) : ViewModel() {

    private val pool = repository.getTriviaPool()
    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    init {
        generateNextRound(TriviaMode.CHRONO_DUEL, resetRoundCounter = true)
    }

    fun switchMode(mode: TriviaMode) {
        if (_uiState.value.mode == mode) return
        generateNextRound(mode, resetRoundCounter = false)
    }

    fun answerDuel(chosenId: String) {
        val current = _uiState.value
        if (current.isRoundRevealed) return
        val left = current.duelLeft ?: return
        val right = current.duelRight ?: return

        val earlier = if (left.year <= right.year) left else right
        val isCorrect = earlier.id == chosenId
        val newStreak = if (isCorrect) current.streak + 1 else 0
        val points = if (isCorrect) 100 + (newStreak - 1) * 25 else 0
        val yearGap = abs(left.year - right.year)

        _uiState.update {
            it.copy(
                selectedDuelId = chosenId,
                isRoundRevealed = true,
                lastRoundCorrect = isCorrect,
                lastRoundPoints = points,
                score = it.score + points,
                streak = newStreak,
                bestStreak = maxOf(it.bestStreak, newStreak),
                feedbackDetail = "${earlier.title}（${earlier.formattedYear}）比另一事件早了约 $yearGap 年。${earlier.detail}"
            )
        }
    }

    fun updateGuessedYear(year: Int) {
        if (_uiState.value.isRoundRevealed) return
        _uiState.update { it.copy(guessedYear = year.coerceIn(-2600, 2000)) }
    }

    fun submitYearGuess() {
        val current = _uiState.value
        if (current.isRoundRevealed) return
        val target = current.yearTarget ?: return

        val errorYears = abs(current.guessedYear - target.year)
        val isCorrect = errorYears <= 150
        val points = when {
            errorYears <= 25 -> 200
            errorYears <= 80 -> 150
            errorYears <= 150 -> 100
            errorYears <= 300 -> 50
            else -> 0
        }
        val newStreak = if (isCorrect) current.streak + 1 else 0

        _uiState.update {
            it.copy(
                isRoundRevealed = true,
                lastRoundCorrect = isCorrect,
                lastRoundPoints = points,
                score = it.score + points,
                streak = newStreak,
                bestStreak = maxOf(it.bestStreak, newStreak),
                feedbackDetail = "真实年份为 ${target.formattedYear}（误差 $errorYears 年）。${target.detail}"
            )
        }
    }

    fun nextRound() {
        generateNextRound(_uiState.value.mode, resetRoundCounter = false)
    }

    private fun generateNextRound(mode: TriviaMode, resetRoundCounter: Boolean) {
        if (pool.size < 2) return
        val shuffled = pool.shuffled()
        val first = shuffled[0]
        // Ensure a distinct second item with different year for crisp Chronological Duels
        val second = shuffled.drop(1).firstOrNull { abs(it.year - first.year) >= 40 } ?: shuffled[1]
        val target = shuffled.first()

        _uiState.update { state ->
            state.copy(
                mode = mode,
                roundNumber = if (resetRoundCounter) 1 else state.roundNumber + 1,
                duelLeft = first,
                duelRight = second,
                selectedDuelId = null,
                yearTarget = target,
                guessedYear = 800,
                isRoundRevealed = false,
                lastRoundCorrect = false,
                lastRoundPoints = 0,
                feedbackDetail = ""
            )
        }
    }

    class Factory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TriviaViewModel(repository) as T
        }
    }
}
