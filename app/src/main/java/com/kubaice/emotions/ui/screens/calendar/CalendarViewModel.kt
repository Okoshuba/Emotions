package com.kubaice.emotions.ui.screens.calendar

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.data.db.emotion.EmotionEntity
import com.kubaice.emotions.domain.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.*
import javax.inject.Inject

data class CalendarUiState(
    val currentDate: Calendar = Calendar.getInstance(),
    val selectedDate: Calendar? = Calendar.getInstance(),
    val emotionsByDay: Map<Int, EmotionEntity> = emptyMap(),
    val emotionsForSelectedDay: List<EmotionEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        observeEmotionsByMonth()
        observeEmotionsByDay()
    }

    private fun observeEmotionsByMonth() {
        _uiState
            .map { it.currentDate }
            .distinctUntilChanged { old, new ->
                old.get(Calendar.MONTH) == new.get(Calendar.MONTH) &&
                        old.get(Calendar.YEAR) == new.get(Calendar.YEAR)
            }
            .flatMapLatest { date ->
                Log.d(TAG, "Fetching emotions for month: ${date.get(Calendar.MONTH) + 1}/${date.get(Calendar.YEAR)}")
                calendarRepository.getEmotionsByMonth(date)
            }
            .onEach { emotions ->
                _uiState.update { it.copy(emotionsByDay = emotions) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeEmotionsByDay() {
        _uiState
            .map { it.selectedDate }
            .distinctUntilChanged()
            .flatMapLatest { date ->
                if (date == null) {
                    Log.d(TAG, "No date selected, returning empty list")
                    flowOf(emptyList())
                } else {
                    Log.d(TAG, "Fetching emotions for day: ${date.time}")
                    calendarRepository.getEmotionsForDay(date)
                }
            }
            .onEach { emotions ->
                _uiState.update { it.copy(emotionsForSelectedDay = emotions) }
            }
            .launchIn(viewModelScope)
    }

    fun nextMonth() {
        Log.d(TAG, "nextMonth() called")
        _uiState.update { state ->
            val next = (state.currentDate.clone() as Calendar).apply {
                add(Calendar.MONTH, 1)
            }
            state.copy(currentDate = next, selectedDate = null)
        }
    }

    fun previousMonth() {
        Log.d(TAG, "previousMonth() called")
        _uiState.update { state ->
            val prev = (state.currentDate.clone() as Calendar).apply {
                add(Calendar.MONTH, -1)
            }
            if (prev.get(Calendar.YEAR) >= 1970) {
                state.copy(currentDate = prev, selectedDate = null)
            } else {
                state
            }
        }
    }

    fun selectDate(day: Int) {
        Log.d(TAG, "selectDate() called with: day = $day")
        _uiState.update { state ->
            val newDate = (state.currentDate.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
            }
            state.copy(selectedDate = newDate)
        }
    }

    companion object {
        private const val TAG = "CalendarViewModel"
    }
}
