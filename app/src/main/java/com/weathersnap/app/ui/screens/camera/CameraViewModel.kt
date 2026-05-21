package com.weathersnap.app.ui.screens.camera

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class CameraUiState(
    val isCapturing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun setCapturing(capturing: Boolean) {
        _uiState.value = _uiState.value.copy(isCapturing = capturing)
    }

    fun setError(message: String?) {
        _uiState.value = _uiState.value.copy(error = message)
    }
}
