package com.kubaice.emotions.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.domain.StatsPeriod
import com.kubaice.emotions.domain.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class StatsUiState(
    val selectedPeriod: StatsPeriod = StatsPeriod.DAY,
    val availablePeriods: List<StatsPeriod> = emptyList(),
    val emotionStats: Map<String, Int> = emptyMap()
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        observeAvailablePeriods()
        observeEmotionStats()
    }

    private fun observeAvailablePeriods() {
        statsRepository.getAvailablePeriods()
            .onEach { periods ->
                _uiState.update { it.copy(availablePeriods = periods) }
            }
            .launchIn(viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeEmotionStats() {
        _uiState.map { it.selectedPeriod }
            .distinctUntilChanged()
            .flatMapLatest { period ->
                statsRepository.getEmotionStats(period)
            }
            .onEach { stats ->
                _uiState.update { it.copy(emotionStats = stats) }
            }
            .launchIn(viewModelScope)
    }

    fun selectPeriod(period: StatsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }
}
