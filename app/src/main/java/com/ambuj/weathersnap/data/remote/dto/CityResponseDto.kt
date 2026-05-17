// app/src/main/java/com/ambuj/weathersnap/data/remote/dto/CityResponseDto.kt
package com.ambuj.weathersnap.data.remote.dto

data class CityResponseDto(
    val results: List<CityResultDto>?
)

data class CityResultDto(
    val id: Long,
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)
