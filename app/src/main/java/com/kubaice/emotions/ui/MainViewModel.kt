package com.kubaice.emotions.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.domain.UserRepository
import com.kubaice.emotions.navigation.NavigationDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _startDestination = MutableStateFlow(NavigationDestinations.WELCOME_SCREEN)
    val startDestination: StateFlow<String> = _startDestination.asStateFlow()

    init {
        checkOnboardingStatus()
    }

    private fun checkOnboardingStatus() {
        viewModelScope.launch {
            val isCompleted = userRepository.isOnboardingCompleted()
            if (isCompleted) {
                _startDestination.value = NavigationDestinations.HOME_SCREEN
            } else {
                _startDestination.value = NavigationDestinations.ONBOARDING_SCREEN
            }
            _isLoading.value = false
        }
    }
}