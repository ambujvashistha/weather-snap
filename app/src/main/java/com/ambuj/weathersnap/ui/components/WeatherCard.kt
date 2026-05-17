// app/src/main/java/com/ambuj/weathersnap/ui/components/WeatherCard.kt
package com.ambuj.weathersnap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.StatHumidity
import com.ambuj.weathersnap.ui.theme.StatHumidityBg
import com.ambuj.weathersnap.ui.theme.StatPressure
import com.ambuj.weathersnap.ui.theme.StatPressureBg
import com.ambuj.weathersnap.ui.theme.StatWind
import com.ambuj.weathersnap.ui.theme.StatWindBg
import com.ambuj.weathersnap.ui.theme.TextPrimary
import com.ambuj.weathersnap.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun WeatherSummary(
    weather: WeatherData,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = locationLine(weather),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = weather.condition,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(AccentLime)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "${weather.temperature.roundToInt()}°C",
                    color = AccentDark,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatChip(
                label = "Humidity",
                value = "${weather.humidity.roundToInt()}%",
                valueColor = StatHumidity,
                background = StatHumidityBg,
                modifier = Modifier.weight(1f)
            )
            StatChip(
                label = "Wind",
                value = "${formatWind(weather.windSpeed)} m/s",
                valueColor = StatWind,
                background = StatWindBg,
                modifier = Modifier.weight(1f)
            )
            StatChip(
                label = "Pressure",
                value = "${weather.pressure.roundToInt()}",
                valueColor = StatPressure,
                background = StatPressureBg,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun locationLine(w: WeatherData): String =
    if (w.country.isBlank()) w.cityName else "${w.cityName}, ${w.country}"

private fun formatWind(value: Double): String =
    "%.2f".format(value)
