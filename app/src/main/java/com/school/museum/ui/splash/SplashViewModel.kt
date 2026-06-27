package com.school.museum.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.school.museum.data.repository.StartupRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SplashViewModel(
    private val startupRepository: StartupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _navigation = MutableSharedFlow<SplashNavigation>(extraBufferCapacity = 1)
    val navigation: SharedFlow<SplashNavigation> = _navigation.asSharedFlow()

    private var started = false

    fun start() {
        if (started) {
            return
        }
        started = true
        _uiState.value = SplashUiState.Loading

        viewModelScope.launch {
            runCatching {
                startupRepository.warmUp()
                delay(900)
            }.onSuccess {
                _uiState.value = SplashUiState.Ready
                _navigation.tryEmit(SplashNavigation.LOGIN)
            }.onFailure { throwable ->
                _uiState.value = SplashUiState.Error(
                    throwable.message ?: "Unknown startup error"
                )
                started = false
            }
        }
    }
}
