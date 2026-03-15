package com.kubaice.emotions.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.data.db.emotion.EmotionEntity
import com.kubaice.emotions.domain.EmotionRepository
import com.kubaice.emotions.domain.UserRepository
import com.kubaice.emotions.ui.models.UserModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val emotionRepository: EmotionRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    userModel = UserModel(
                        name = userRepository.getUser()?.username ?: "",
                        age = userRepository.getUser()?.age ?: 0,
                    )
                )
            }
        }
    }

    fun onEmotionTypeChange(type: String) {
        Log.d(TAG, "onEmotionTypeChange: type = $type")
        _uiState.value = _uiState.value.copy(selectedEmotion = type)
    }

    fun onIntensityChange(intensity: Int) {
        Log.d(TAG, "onIntensityChange: intensity = $intensity")
        _uiState.value = _uiState.value.copy(intensity = intensity)
    }

    fun onNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun saveEmotion() {
        Log.d(TAG, "saveEmotion() called with state: ${_uiState.value}")
        viewModelScope.launch {
            try {
                val emotion = EmotionEntity(
                    emotionType = _uiState.value.selectedEmotion,
                    intensity = _uiState.value.intensity,
                    note = _uiState.value.note
                )
                emotionRepository.addEmotion(emotion)
                Log.d(TAG, "saveEmotion: success")
                _uiState.value = HomeUiState() // Reset
            } catch (e: Exception) {
                Log.w(TAG, "saveEmotion: failed", e)
            }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel"
    }
}

data class HomeUiState(
    val selectedEmotion: String = "Happy",
    val intensity: Int = 5,
    val note: String = "",
    val userModel: UserModel? = null,
)
