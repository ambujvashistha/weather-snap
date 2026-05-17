// app/src/main/java/com/ambuj/weathersnap/data/remote/WeatherApi.kt
package com.ambuj.weathersnap.data.remote

import com.ambuj.weathersnap.data.remote.dto.WeatherResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,surface_pressure,weather_code",
        @Query("wind_speed_unit") windSpeedUnit: String = "ms"
    ): WeatherResponseDto
}
