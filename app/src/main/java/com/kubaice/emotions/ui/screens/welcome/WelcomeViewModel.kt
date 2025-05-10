package com.kubaice.emotions.ui.screens.welcome

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kubaice.emotions.domain.UserRepository
import com.kubaice.emotions.navigation.NavigationDestinations
import com.kubaice.emotions.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val navigator: Navigator
) : ViewModel() {

    init {
        Log.d(TAG, "init: Checking onboarding status")
        checkOnboardingStatus()
    }

    private fun checkOnboardingStatus() {
        viewModelScope.launch {
            val isCompleted = userRepository.isOnboardingCompleted()
            Log.d(TAG, "checkOnboardingStatus: isCompleted = $isCompleted")
            if (isCompleted) {
                navigator.navigate(
                    route = NavigationDestinations.HOME_SCREEN,
                    popUpTo = NavigationDestinations.WELCOME_SCREEN,
                    inclusive = true
                )
            } else {
                navigator.navigate(
                    route = NavigationDestinations.ONBOARDING_SCREEN,
                    popUpTo = NavigationDestinations.WELCOME_SCREEN,
                    inclusive = true
                )
            }
        }
    }

    companion object {
        private const val TAG = "WelcomeViewModel"
    }
}
