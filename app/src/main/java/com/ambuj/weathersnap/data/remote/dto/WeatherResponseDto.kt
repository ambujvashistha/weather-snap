// app/src/main/java/com/ambuj/weathersnap/data/remote/dto/WeatherResponseDto.kt
package com.ambuj.weathersnap.data.remote.dto

data class WeatherResponseDto(
    val current: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    val temperature_2m: Double,
    val relative_humidity_2m: Double,
    val wind_speed_10m: Double,
    val surface_pressure: Double,
    val weather_code: Int
)
