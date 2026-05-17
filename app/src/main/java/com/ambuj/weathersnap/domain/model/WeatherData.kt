// app/src/main/java/com/ambuj/weathersnap/domain/model/WeatherData.kt
package com.ambuj.weathersnap.domain.model

data class WeatherData(
    val cityName: String,
    val country: String,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val pressure: Double,
    val condition: String
)
