package com.weathersnap.app.ui.screens.create

import android.net.Uri
import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.weathersnap.app.data.repository.ReportRepository
import com.weathersnap.app.domain.model.Weather
import com.weathersnap.app.util.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import javax.inject.Inject

@Parcelize
data class CreateReportUiState(
    val weather: Weather,
    val capturedImageUri: String? = null,
    val processedSourceUri: String? = null,
    val originalSize: Long = 0L,
    val compressedSize: Long = 0L,
    val notes: String = "",
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val error: String? = null
) : Parcelable

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val weather: Weather = run {
        val weatherJson: String = checkNotNull(savedStateHandle["weatherJson"])
        Gson().fromJson(Uri.decode(weatherJson), Weather::class.java)
    }

    private val _uiState = MutableStateFlow(
        savedStateHandle.get<CreateReportUiState>("draft")
            ?: CreateReportUiState(weather = weather)
    )
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            uiState.collect { state ->
                // Persist draft so rotation / process death doesn't lose work
                if (!state.saveComplete) {
                    savedStateHandle["draft"] = state
                }
            }
        }
    }

    fun onImageCaptured(uri: Uri) {
        if (uri.toString() == _uiState.value.processedSourceUri) return

        viewModelScope.launch {
            _uiState.update { it.copy(processedSourceUri = uri.toString(), error = null) }
            runCatching { imageCompressor.compressImage(uri) }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            capturedImageUri = result.uri.toString(),
                            originalSize = result.originalSize,
                            compressedSize = result.compressedSize
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            processedSourceUri = null,
                            error = "Image processing failed: ${error.message}"
                        )
                    }
                }
        }
    }

    fun onNotesChange(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun saveReport() {
        val state = _uiState.value
        val imageUri = state.capturedImageUri ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            runCatching {
                repository.saveReport(
                    weather = state.weather,
                    imageUri = imageUri,
                    originalSize = state.originalSize,
                    compressedSize = state.compressedSize,
                    notes = state.notes
                )
            }.onSuccess {
                savedStateHandle.remove<CreateReportUiState>("draft")
                _uiState.update { it.copy(isSaving = false, saveComplete = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isSaving = false, error = "Failed to save: ${error.message}")
                }
            }
        }
    }
}
