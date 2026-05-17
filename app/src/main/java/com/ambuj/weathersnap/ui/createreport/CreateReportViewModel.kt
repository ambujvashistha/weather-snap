// app/src/main/java/com/ambuj/weathersnap/ui/createreport/CreateReportViewModel.kt
package com.ambuj.weathersnap.ui.createreport

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.domain.model.ReportDraft
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.ambuj.weathersnap.domain.usecase.SaveReportUseCase
import com.ambuj.weathersnap.util.ImageFileManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SavePhase { IDLE, SAVING, SAVED }

sealed interface DraftLoadState {
    object Loading : DraftLoadState
    object Ready : DraftLoadState
    data class Error(val message: String) : DraftLoadState
}

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val draftRepository: ReportDraftRepository,
    private val saveReportUseCase: SaveReportUseCase,
    private val imageFiles: ImageFileManager
) : ViewModel() {

    val draftId: String = checkNotNull(savedStateHandle["draftId"]) { "draftId missing" }

    private val _loadState = MutableStateFlow<DraftLoadState>(DraftLoadState.Loading)
    val loadState: StateFlow<DraftLoadState> = _loadState.asStateFlow()

    private val _savePhase = MutableStateFlow(SavePhase.IDLE)
    val savePhase: StateFlow<SavePhase> = _savePhase.asStateFlow()

    private val _weather = MutableStateFlow<WeatherData?>(null)
    val weather: StateFlow<WeatherData?> = _weather.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _originalImagePath = MutableStateFlow<String?>(null)
    val originalImagePath: StateFlow<String?> = _originalImagePath.asStateFlow()

    private val _compressedImagePath = MutableStateFlow<String?>(null)
    val compressedImagePath: StateFlow<String?> = _compressedImagePath.asStateFlow()

    private val _originalSizeKb = MutableStateFlow(0L)
    val originalSizeKb: StateFlow<Long> = _originalSizeKb.asStateFlow()

    private val _compressedSizeKb = MutableStateFlow(0L)
    val compressedSizeKb: StateFlow<Long> = _compressedSizeKb.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private var notesJob: Job? = null

    init {
        viewModelScope.launch {
            val draft = draftRepository.get(draftId)
            if (draft == null) {
                _loadState.value = DraftLoadState.Error("Draft not found")
                return@launch
            }
            _weather.value = draft.weatherSnapshot
            _notes.value = draft.notes
            _originalImagePath.value = draft.originalImagePath
            _compressedImagePath.value = draft.compressedImagePath
            _originalSizeKb.value = draft.originalSizeKb
            _compressedSizeKb.value = draft.compressedSizeKb
            _loadState.value = DraftLoadState.Ready
        }
    }

    fun updateNotes(value: String) {
        _notes.value = value
        notesJob?.cancel()
        notesJob = viewModelScope.launch {
            delay(400)
            persistDraft()
        }
    }

    fun onImageCaptured(
        originalPath: String,
        compressedPath: String,
        origKb: Long,
        compKb: Long
    ) {
        _originalImagePath.value = originalPath
        _compressedImagePath.value = compressedPath
        _originalSizeKb.value = origKb
        _compressedSizeKb.value = compKb
        viewModelScope.launch { persistDraft() }
    }

    private suspend fun persistDraft() {
        val snap = _weather.value ?: return
        draftRepository.save(
            ReportDraft(
                draftId = draftId,
                weatherSnapshot = snap,
                originalImagePath = _originalImagePath.value,
                compressedImagePath = _compressedImagePath.value,
                originalSizeKb = _originalSizeKb.value,
                compressedSizeKb = _compressedSizeKb.value,
                notes = _notes.value
            )
        )
    }

    fun save() {
        if (_savePhase.value != SavePhase.IDLE) return
        val snap = _weather.value ?: return
        
        val draftOriginal = _originalImagePath.value
        val draftCompressed = _compressedImagePath.value
        
        if (draftOriginal == null || draftCompressed == null) {
            _saveError.value = "Please capture a photo first"
            return
        }

        _saveError.value = null
        _savePhase.value = SavePhase.SAVING

        viewModelScope.launch {
            try {
                notesJob?.cancel()
                persistDraft()

                val (finalOrig, finalComp) = imageFiles.copyDraftToReportStorage(
                    draftId = draftId,
                    draftOriginal = draftOriginal,
                    draftCompressed = draftCompressed
                )
                saveReportUseCase(
                    Report(
                        draftId = draftId,
                        cityName = snap.cityName,
                        country = snap.country,
                        condition = snap.condition,
                        temperature = snap.temperature,
                        humidity = snap.humidity,
                        windSpeed = snap.windSpeed,
                        pressure = snap.pressure,
                        originalImagePath = finalOrig,
                        compressedImagePath = finalComp,
                        originalSizeKb = _originalSizeKb.value,
                        compressedSizeKb = _compressedSizeKb.value,
                        notes = _notes.value
                    )
                )
                draftRepository.delete(draftId)
                imageFiles.deleteDraftFiles(draftId)
                _savePhase.value = SavePhase.SAVED
            } catch (e: Exception) {
                _saveError.value = e.message ?: "Failed to save"
                _savePhase.value = SavePhase.IDLE
            }
        }
    }
}
