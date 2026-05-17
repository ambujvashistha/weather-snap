// app/src/main/java/com/ambuj/weathersnap/ui/camera/CameraViewModel.kt
package com.ambuj.weathersnap.ui.camera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambuj.weathersnap.util.ImageFileManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class CaptureResult(
    val originalPath: String,
    val compressedPath: String,
    val originalKb: Long,
    val compressedKb: Long
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val imageFiles: ImageFileManager
) : ViewModel() {

    val draftId: String = checkNotNull(savedStateHandle["draftId"]) { "draftId missing" }

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    fun originalTarget(): File = imageFiles.newDraftOriginalFile(draftId)

    fun onImageCaptured(originalPath: String, onComplete: (CaptureResult) -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                val origKb = withContext(Dispatchers.IO) { File(originalPath).length() / 1024 }
                val compressedFile = imageFiles.newDraftCompressedFile(draftId)
                val compKb = imageFiles.compress(originalPath, compressedFile.absolutePath)
                onComplete(
                    CaptureResult(
                        originalPath = originalPath,
                        compressedPath = compressedFile.absolutePath,
                        originalKb = origKb,
                        compressedKb = compKb
                    )
                )
            } finally {
                _isProcessing.value = false
            }
        }
    }
}
