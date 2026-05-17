// app/src/main/java/com/ambuj/weathersnap/data/repository/WeatherRepositoryImpl.kt
package com.ambuj.weathersnap.data.repository

import com.ambuj.weathersnap.data.remote.GeocodingApi
import com.ambuj.weathersnap.data.remote.WeatherApi
import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi
) : WeatherRepository {

    override suspend fun searchCities(query: String): List<CityResult> {
        return try {
            val response = geocodingApi.searchCities(name = query)
            response.results?.map {
                CityResult(
                    id = it.id,
                    name = it.name,
                    country = it.country ?: "",
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getWeather(city: CityResult): WeatherData {
        val response = weatherApi.getWeather(latitude = city.latitude, longitude = city.longitude)
        val current = response.current ?: throw Exception("No weather data found")
        
        return WeatherData(
            cityName = city.name,
            country = city.country,
            temperature = current.temperature_2m,
            humidity = current.relative_humidity_2m,
            windSpeed = current.wind_speed_10m,
            pressure = current.surface_pressure,
            condition = mapWeatherCode(current.weather_code)
        )
    }

    private fun mapWeatherCode(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1 -> "Mainly clear"
            2 -> "Partly cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Light drizzle"
            56, 57 -> "Freezing drizzle"
            61, 63, 65 -> "Light rain"
            66, 67 -> "Freezing rain"
            71, 73, 75 -> "Light snow"
            77 -> "Snow grains"
            80, 81, 82 -> "Rain showers"
            85, 86 -> "Snow showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm with hail"
            else -> "Unknown (${code})"
        }
    }
}
