// app/src/main/java/com/ambuj/weathersnap/ui/weather/WeatherUiState.kt
package com.ambuj.weathersnap.ui.weather

import com.ambuj.weathersnap.domain.model.WeatherData

sealed interface WeatherUiState {
    object Idle : WeatherUiState
    object Loading : WeatherUiState
    data class Success(val weather: WeatherData) : WeatherUiState
    object Empty : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}
