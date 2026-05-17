// app/src/main/java/com/ambuj/weathersnap/domain/model/Report.kt
package com.ambuj.weathersnap.domain.model

data class Report(
    val id: Long = 0,
    val draftId: String? = null,
    val cityName: String,
    val country: String,
    val condition: String,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val pressure: Double,
    val originalImagePath: String,
    val compressedImagePath: String,
    val originalSizeKb: Long,
    val compressedSizeKb: Long,
    val notes: String,
    val timestamp: Long = System.currentTimeMillis()
)
