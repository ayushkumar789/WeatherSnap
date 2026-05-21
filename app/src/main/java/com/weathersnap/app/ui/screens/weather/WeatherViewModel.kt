package com.weathersnap.app.ui.screens.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.app.data.repository.WeatherRepository
import com.weathersnap.app.domain.model.City
import com.weathersnap.app.domain.model.Weather
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeatherUiState(
    val searchQuery: String = "",
    val citySuggestions: List<City> = emptyList(),
    val selectedWeather: Weather? = null,
    val isLoadingCities: Boolean = false,
    val isLoadingWeather: Boolean = false,
    val error: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300)
                .filter { it.length > 2 }
                .distinctUntilChanged()
                .collectLatest { query ->
                    _uiState.update { it.copy(isLoadingCities = true, error = null) }
                    repository.searchCities(query).fold(
                        onSuccess = { cities ->
                            _uiState.update {
                                it.copy(citySuggestions = cities, isLoadingCities = false)
                            }
                        },
                        onFailure = { error ->
                            _uiState.update {
                                it.copy(
                                    error = "Unable to fetch city suggestions. Check your connection.",
                                    isLoadingCities = false
                                )
                            }
                        }
                    )
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                // Typing a non-empty query means the user wants a new search — clear current weather
                selectedWeather = if (query.isNotEmpty()) null else state.selectedWeather,
                citySuggestions = if (query.length <= 2) emptyList() else state.citySuggestions
            )
        }
        searchQueryFlow.value = query
    }

    fun onCitySelected(city: City) {
        // Clear the typed query text (field becomes empty) without touching selectedWeather,
        // since we're about to load fresh weather for this city.
        _uiState.update {
            it.copy(
                searchQuery = "",
                citySuggestions = emptyList(),
                isLoadingWeather = true,
                error = null
            )
        }
        // Silence the debounce pipeline so the empty query doesn't trigger a search.
        searchQueryFlow.value = ""

        viewModelScope.launch {
            repository.getWeather(city).fold(
                onSuccess = { weather ->
                    _uiState.update {
                        it.copy(selectedWeather = weather, isLoadingWeather = false)
                    }
                },
                onFailure = { _ ->
                    _uiState.update {
                        it.copy(
                            error = "Unable to fetch weather data. Check your connection.",
                            isLoadingWeather = false
                        )
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
