// app/src/main/java/com/ambuj/weathersnap/domain/usecase/SearchCitiesUseCase.kt
package com.ambuj.weathersnap.domain.usecase

import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): List<CityResult> {
        if (query.length <= 2) return emptyList()
        return repository.searchCities(query)
    }
}
