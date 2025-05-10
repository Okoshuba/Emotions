package com.kubaice.emotions.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Navigator @Inject constructor() {
    private val _navigationActions = MutableSharedFlow<NavigationAction>(extraBufferCapacity = 1)
    val navigationActions = _navigationActions.asSharedFlow()

    fun navigate(route: String, popUpTo: String? = null, inclusive: Boolean = false) {
        _navigationActions.tryEmit(NavigationAction.Navigate(route, popUpTo, inclusive))
    }

    fun popBackStack() {
        _navigationActions.tryEmit(NavigationAction.PopBackStack)
    }
}

sealed class NavigationAction {
    data class Navigate(val route: String, val popUpTo: String? = null, val inclusive: Boolean = false) : NavigationAction()
    object PopBackStack : NavigationAction()
}
