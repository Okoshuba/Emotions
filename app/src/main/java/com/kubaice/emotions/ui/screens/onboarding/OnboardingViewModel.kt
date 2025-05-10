package com.kubaice.emotions.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.data.db.user.UserEntity
import com.kubaice.emotions.domain.UserRepository
import com.kubaice.emotions.navigation.NavigationDestinations
import com.kubaice.emotions.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val navigator: Navigator
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun onAgeChange(age: String) {
        _uiState.value = _uiState.value.copy(age = age)
    }

    fun onGenderChange(gender: String) {
        _uiState.value = _uiState.value.copy(gender = gender)
    }

    fun onZodiacChange(zodiac: String) {
        _uiState.value = _uiState.value.copy(zodiac = zodiac)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val user = UserEntity(
                username = _uiState.value.name,
                age = _uiState.value.age.toIntOrNull(),
                gender = _uiState.value.gender,
                zodiacSign = _uiState.value.zodiac,
                isOnboardingCompleted = true
            )
            userRepository.saveUser(user)
            navigator.navigate(
                route = NavigationDestinations.HOME_SCREEN,
                popUpTo = NavigationDestinations.ONBOARDING_SCREEN,
                inclusive = true
            )
        }
    }
}

data class OnboardingUiState(
    val name: String = "",
    val age: String = "",
    val gender: String = "",
    val zodiac: String = ""
)
