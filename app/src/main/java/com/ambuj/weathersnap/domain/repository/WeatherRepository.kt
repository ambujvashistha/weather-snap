// app/src/main/java/com/ambuj/weathersnap/domain/repository/WeatherRepository.kt
package com.ambuj.weathersnap.domain.repository

import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.WeatherData

interface WeatherRepository {
    suspend fun searchCities(query: String): List<CityResult>
    suspend fun getWeather(city: CityResult): WeatherData
}
