// app/src/main/java/com/ambuj/weathersnap/domain/usecase/GetWeatherUseCase.kt
package com.ambuj.weathersnap.domain.usecase

import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(city: CityResult): Result<WeatherData> {
        return try {
            val weather = repository.getWeather(city)
            Result.success(weather)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
