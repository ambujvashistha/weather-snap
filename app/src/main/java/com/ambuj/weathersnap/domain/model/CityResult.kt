// app/src/main/java/com/ambuj/weathersnap/domain/model/CityResult.kt
package com.ambuj.weathersnap.domain.model

data class CityResult(
    val id: Long,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    fun getDisplayName() = if (country.isNotBlank()) "$name, $country" else name
}
