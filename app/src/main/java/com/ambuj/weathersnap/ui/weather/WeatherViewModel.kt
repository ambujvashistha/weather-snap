// app/src/main/java/com/ambuj/weathersnap/ui/weather/WeatherViewModel.kt
package com.ambuj.weathersnap.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.ReportDraft
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.ambuj.weathersnap.domain.usecase.GetWeatherUseCase
import com.ambuj.weathersnap.domain.usecase.SearchCitiesUseCase
import com.ambuj.weathersnap.util.ImageFileManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ResumableDraft(
    val draftId: String,
    val cityLabel: String,
    val condition: String,
    val updatedAt: Long
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val getWeatherUseCase: GetWeatherUseCase,
    private val draftRepository: ReportDraftRepository,
    private val imageFiles: ImageFileManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _suggestions = MutableStateFlow<List<CityResult>>(emptyList())
    val suggestions: StateFlow<List<CityResult>> = _suggestions.asStateFlow()

    private val _suggestionsLoading = MutableStateFlow(false)
    val suggestionsLoading: StateFlow<Boolean> = _suggestionsLoading.asStateFlow()

    private val _resumable = MutableStateFlow<ResumableDraft?>(null)
    val resumable: StateFlow<ResumableDraft?> = _resumable.asStateFlow()

    private val suggestionCache = HashMap<String, List<CityResult>>()
    private var searchJob: Job? = null

    init {
        refreshResumable()
    }

    fun refreshResumable() {
        viewModelScope.launch {
            _resumable.value = draftRepository.getLatest()?.let { (draft, updatedAt) ->
                ResumableDraft(
                    draftId = draft.draftId,
                    cityLabel = buildLabel(draft),
                    condition = draft.weatherSnapshot.condition,
                    updatedAt = updatedAt
                )
            }
        }
    }

    fun discardResumable() {
        val current = _resumable.value ?: return
        _resumable.value = null
        viewModelScope.launch {
            draftRepository.delete(current.draftId)
            imageFiles.deleteDraftFiles(current.draftId)
        }
    }

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.length <= 2) {
            _suggestions.value = emptyList()
            _suggestionsLoading.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            fetchSuggestions(query)
        }
    }

    private suspend fun fetchSuggestions(query: String) {
        suggestionCache[query]?.let {
            _suggestions.value = it
            return
        }
        _suggestionsLoading.value = true
        val results = searchCitiesUseCase(query)
        _suggestionsLoading.value = false
        suggestionCache[query] = results
        if (_searchQuery.value == query) _suggestions.value = results
    }

    fun onCitySelected(city: CityResult) {
        _suggestions.value = emptyList()
        _searchQuery.value = city.getDisplayName()
        fetchWeather(city)
    }

    fun onSearchSubmitted() {
        val q = _searchQuery.value
        if (q.length <= 2) return
        viewModelScope.launch {
            val results = suggestionCache[q] ?: searchCitiesUseCase(q).also { suggestionCache[q] = it }
            if (results.isEmpty()) {
                _uiState.value = WeatherUiState.Empty
            } else {
                onCitySelected(results.first())
            }
        }
    }

    private fun fetchWeather(city: CityResult) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            getWeatherUseCase(city).fold(
                onSuccess = { _uiState.value = WeatherUiState.Success(it) },
                onFailure = { _uiState.value = WeatherUiState.Error(it.message ?: "Failed to load weather") }
            )
        }
    }

    suspend fun beginReportDraft(): String? {
        val state = _uiState.value as? WeatherUiState.Success ?: return null
        val draftId = UUID.randomUUID().toString()
        draftRepository.save(
            ReportDraft(
                draftId = draftId,
                weatherSnapshot = state.weather,
                originalImagePath = null,
                compressedImagePath = null,
                originalSizeKb = 0,
                compressedSizeKb = 0,
                notes = ""
            )
        )
        return draftId
    }

    private fun buildLabel(draft: ReportDraft): String =
        if (draft.weatherSnapshot.country.isBlank()) draft.weatherSnapshot.cityName
        else "${draft.weatherSnapshot.cityName}, ${draft.weatherSnapshot.country}"
}
