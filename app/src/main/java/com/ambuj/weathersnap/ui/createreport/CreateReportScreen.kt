// app/src/main/java/com/ambuj/weathersnap/ui/createreport/CreateReportScreen.kt
package com.ambuj.weathersnap.ui.createreport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.ui.components.HeaderCard
import com.ambuj.weathersnap.ui.components.InlineError
import com.ambuj.weathersnap.ui.components.PrimaryPillButton
import com.ambuj.weathersnap.ui.components.SurfaceCard
import com.ambuj.weathersnap.ui.components.WeatherSummary
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.AppBackground
import com.ambuj.weathersnap.ui.theme.SurfaceCardElevated
import com.ambuj.weathersnap.ui.theme.SurfaceOutline
import com.ambuj.weathersnap.ui.theme.TextMuted
import com.ambuj.weathersnap.ui.theme.TextPrimary
import com.ambuj.weathersnap.ui.theme.TextSecondary
import com.ambuj.weathersnap.ui.theme.WeatherSnapTheme

@Composable
fun CreateReportScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCamera: (draftId: String) -> Unit,
    onNavigateToReports: () -> Unit,
    // Individual typed params — avoids Long→Int boxing bug from Map<String,Any?> in Bundle
    hasCaptureResult: Boolean = false,
    captureOrigPath: String? = null,
    captureCompPath: String? = null,
    captureOrigKb: Long = 0L,
    captureCompKb: Long = 0L,
    onCameraResultConsumed: () -> Unit = {},
    viewModel: CreateReportViewModel = hiltViewModel()
) {
    val loadState by viewModel.loadState.collectAsState()
    val savePhase by viewModel.savePhase.collectAsState()
    val saveError by viewModel.saveError.collectAsState()
    val weather by viewModel.weather.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val compressedPath by viewModel.compressedImagePath.collectAsState()
    val origSize by viewModel.originalSizeKb.collectAsState()
    val compSize by viewModel.compressedSizeKb.collectAsState()

    // Fire when a real capture result arrives (typed params, no boxing issues)
    LaunchedEffect(hasCaptureResult, captureOrigPath, captureCompPath) {
        if (!hasCaptureResult) return@LaunchedEffect
        val orig = captureOrigPath ?: return@LaunchedEffect
        val comp = captureCompPath ?: return@LaunchedEffect
        viewModel.onImageCaptured(orig, comp, captureOrigKb, captureCompKb)
        onCameraResultConsumed()
    }

    LaunchedEffect(savePhase) {
        if (savePhase == SavePhase.SAVED) onNavigateToReports()
    }

    CreateReportContent(
        loadState = loadState,
        savePhase = savePhase,
        saveError = saveError,
        weather = weather,
        notes = notes,
        compressedPath = compressedPath,
        origKb = origSize,
        compKb = compSize,
        onBack = onNavigateBack,
        onCapture = { onNavigateToCamera(viewModel.draftId) },
        onNotesChange = viewModel::updateNotes,
        onSave = viewModel::save
    )
}

@Composable
fun CreateReportContent(
    loadState: DraftLoadState,
    savePhase: SavePhase,
    saveError: String?,
    weather: WeatherData?,
    notes: String,
    compressedPath: String?,
    origKb: Long,
    compKb: Long,
    onBack: () -> Unit,
    onCapture: () -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderCard(
                title = "Create Report",
                subtitle = "Capture, compress, annotate",
                actionLabel = "Back",
                onActionClick = onBack
            )

            when (val l = loadState) {
                is DraftLoadState.Loading -> SurfaceCard {
                    Text(
                        text = "Loading draft…",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is DraftLoadState.Error -> InlineError(message = l.message)
                is DraftLoadState.Ready -> {
                    if (weather != null) {
                        SurfaceCard { WeatherSummary(weather = weather) }
                    }
                    PhotoPreviewCard(
                        imagePath = compressedPath,
                        origKb = origKb,
                        compKb = compKb,
                        onCapture = onCapture
                    )
                    NotesCard(notes = notes, onNotesChange = onNotesChange)
                }
            }

            // ✅ Save button is ALWAYS here - outside the loadState block
            // It will never disappear, even after camera capture
            saveError?.let { InlineError(message = it) }
            PrimaryPillButton(
                text = if (savePhase == SavePhase.SAVING) "Saving…" else "Save Report",
                onClick = onSave,
                enabled = savePhase != SavePhase.SAVING
            )
        }
    }
}

@Composable
private fun PhotoPreviewCard(
    imagePath: String?,
    origKb: Long,
    compKb: Long,
    onCapture: () -> Unit
) {
    SurfaceCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCardElevated)
                .border(1.dp, SurfaceOutline, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (imagePath == null) {
                Text(
                    text = "Photo preview",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(280)) + scaleIn(tween(280), initialScale = 0.96f),
                    exit = fadeOut(tween(180))
                ) {
                    AsyncImage(
                        model = imagePath,
                        contentDescription = "Captured photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (origKb > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SizeBadge(label = "Original", value = "${origKb} KB")
                SizeBadge(label = "Compressed", value = "${compKb} KB")
                CompressionDeltaBadge(origKb = origKb, compKb = compKb)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        PrimaryPillButton(
            text = if (imagePath == null) "Capture Photo" else "Retake Photo",
            onClick = onCapture
        )
    }
}

@Composable
private fun SizeBadge(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.padding(end = 8.dp))
        Text(
            text = value,
            color = TextPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CompressionDeltaBadge(origKb: Long, compKb: Long) {
    if (origKb <= 0L) return
    val percent = ((origKb - compKb).toDouble() / origKb * 100.0)
        .coerceAtLeast(0.0)
        .toInt()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AccentLime)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = "-${percent}%",
            color = AccentDark,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

private val previewWeather = WeatherData(
    cityName = "Ben",
    country = "Iran",
    temperature = 17.0,
    humidity = 43.0,
    windSpeed = 3.83,
    pressure = 791.0,
    condition = "Partly cloudy"
)

@Preview(name = "Create - empty preview", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun CreateReportEmptyPreview() {
    WeatherSnapTheme {
        CreateReportContent(
            loadState = DraftLoadState.Ready,
            savePhase = SavePhase.IDLE,
            saveError = null,
            weather = previewWeather,
            notes = "",
            compressedPath = null,
            origKb = 0,
            compKb = 0,
            onBack = {},
            onCapture = {},
            onNotesChange = {},
            onSave = {}
        )
    }
}

@Preview(name = "Create - with photo", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun CreateReportFilledPreview() {
    WeatherSnapTheme {
        CreateReportContent(
            loadState = DraftLoadState.Ready,
            savePhase = SavePhase.IDLE,
            saveError = null,
            weather = previewWeather,
            notes = "Captured on the ridge, mostly clear.",
            compressedPath = "/tmp/preview.jpg",
            origKb = 552,
            compKb = 84,
            onBack = {},
            onCapture = {},
            onNotesChange = {},
            onSave = {}
        )
    }
}

@Preview(name = "Create - saving", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun CreateReportSavingPreview() {
    WeatherSnapTheme {
        CreateReportContent(
            loadState = DraftLoadState.Ready,
            savePhase = SavePhase.SAVING,
            saveError = null,
            weather = previewWeather,
            notes = "Saving in progress.",
            compressedPath = "/tmp/preview.jpg",
            origKb = 552,
            compKb = 84,
            onBack = {},
            onCapture = {},
            onNotesChange = {},
            onSave = {}
        )
    }
}

@Composable
private fun NotesCard(
    notes: String,
    onNotesChange: (String) -> Unit
) {
    SurfaceCard {
        Text(
            text = "Field Notes",
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AppBackground)
                .border(1.dp, SurfaceOutline, RoundedCornerShape(14.dp))
        ) {
            TextField(
                value = notes,
                onValueChange = onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Notes", color = TextMuted) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AccentLime
                )
            )
        }
    }
}
