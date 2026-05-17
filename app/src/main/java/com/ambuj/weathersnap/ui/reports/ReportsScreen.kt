// app/src/main/java/com/ambuj/weathersnap/ui/reports/ReportsScreen.kt
package com.ambuj.weathersnap.ui.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.ui.components.EmptyState
import com.ambuj.weathersnap.ui.components.HeaderCard
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.AppBackground
import com.ambuj.weathersnap.ui.theme.StatHumidityBg
import com.ambuj.weathersnap.ui.theme.StatPressure
import com.ambuj.weathersnap.ui.theme.StatPressureBg
import com.ambuj.weathersnap.ui.theme.StatWind
import com.ambuj.weathersnap.ui.theme.StatHumidity
import com.ambuj.weathersnap.ui.theme.StatWindBg
import com.ambuj.weathersnap.ui.components.SurfaceCard
import com.ambuj.weathersnap.ui.theme.SurfaceCard as SurfaceCardColor
import com.ambuj.weathersnap.ui.theme.SurfaceCardElevated
import com.ambuj.weathersnap.ui.theme.SurfaceOutline
import com.ambuj.weathersnap.ui.theme.TextPrimary
import com.ambuj.weathersnap.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
    onNavigateBack: () -> Unit,
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val reports by viewModel.reports.collectAsState()
    ReportsContent(reports = reports, onBack = onNavigateBack)
}

@Composable
fun ReportsContent(
    reports: List<Report>,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1C14),
                        AppBackground
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
                HeaderCard(
                    title = "Saved Reports",
                    subtitle = pluralStored(reports.size),
                    actionLabel = "Back",
                    onActionClick = onBack
                )
            }
            if (reports.isEmpty()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SurfaceCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF424726)), // Olive-ish background
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No reports yet",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Create and save a weather report to see image, notes, and weather details here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(reports, key = { it.id }) { report ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 6 }
                        ) {
                            ReportCard(report = report)
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

private fun pluralStored(count: Int): String =
    if (count == 1) "1 report stored locally" else "$count reports stored locally"

@Composable
private fun ReportCard(report: Report) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceCardColor)
            .border(1.dp, SurfaceOutline, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(AccentDark)
        ) {
            AsyncImage(
                model = report.compressedImagePath,
                contentDescription = "Report photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = locationLine(report),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = report.condition,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatTimestamp(report.timestamp),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentLime)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${report.temperature.roundToInt()}°C",
                    color = AccentDark,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportSizeChip(
                label = "Original",
                value = "${report.originalSizeKb} KB",
                modifier = Modifier.weight(1f),
                bg = StatPressureBg
            )
            ReportSizeChip(
                label = "Compressed",
                value = "${report.compressedSizeKb} KB",
                modifier = Modifier.weight(1f),
                bg = StatHumidityBg
            )
            CompressionDeltaPill(
                origKb = report.originalSizeKb,
                compKb = report.compressedSizeKb
            )
        }
        if (report.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCardElevated)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = report.notes,
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReadingBadge("Humidity", "${report.humidity.roundToInt()}%", StatHumidity)
            ReadingBadge("Wind", "%.2f m/s".format(report.windSpeed), StatWind)
            ReadingBadge("Pressure", "${report.pressure.roundToInt()}", StatPressure)
        }
    }
}

@Composable
private fun ReportSizeChip(
    label: String,
    value: String,
    bg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CompressionDeltaPill(origKb: Long, compKb: Long) {
    if (origKb <= 0L) return
    val percent = ((origKb - compKb).toDouble() / origKb * 100.0)
        .coerceAtLeast(0.0)
        .toInt()
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AccentLime)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Saved",
            color = AccentDark,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "-${percent}%",
            color = AccentDark,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ReadingBadge(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(modifier = Modifier.padding(end = 6.dp))
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun locationLine(r: Report): String =
    if (r.country.isBlank()) r.cityName else "${r.cityName}, ${r.country}"

private fun formatTimestamp(ts: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ts))

private val previewReport = Report(
    id = 1,
    draftId = "demo",
    cityName = "Ben",
    country = "Iran",
    condition = "Partly cloudy",
    temperature = 17.0,
    humidity = 43.0,
    windSpeed = 3.83,
    pressure = 791.0,
    originalImagePath = "/tmp/orig.jpg",
    compressedImagePath = "/tmp/comp.jpg",
    originalSizeKb = 552,
    compressedSizeKb = 84,
    notes = "Test_report",
    timestamp = System.currentTimeMillis() - 8L * 60 * 60 * 1000
)

@androidx.compose.ui.tooling.preview.Preview(
    name = "Reports - filled",
    showBackground = true,
    backgroundColor = 0xFF0F100D
)
@Composable
private fun ReportsFilledPreview() {
    com.ambuj.weathersnap.ui.theme.WeatherSnapTheme {
        ReportsContent(
            reports = listOf(previewReport),
            onBack = {}
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(
    name = "Reports - empty",
    showBackground = true,
    backgroundColor = 0xFF0F100D
)
@Composable
private fun ReportsEmptyPreview() {
    com.ambuj.weathersnap.ui.theme.WeatherSnapTheme {
        ReportsContent(
            reports = emptyList(),
            onBack = {}
        )
    }
}
