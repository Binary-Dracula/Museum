package com.school.museum.ui.splash

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object Ready : SplashUiState
    data class Error(val message: String) : SplashUiState
}

enum class SplashNavigation {
    LOGIN
}
