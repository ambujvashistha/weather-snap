// app/src/main/java/com/ambuj/weathersnap/domain/model/ReportDraft.kt
package com.ambuj.weathersnap.domain.model

/**
 * In-progress report state that must survive rotation and process death.
 * [weatherSnapshot] is frozen at the moment Create Report opened — we never
 * silently refresh it, even if the user lingers on the screen.
 */
data class ReportDraft(
    val draftId: String,
    val weatherSnapshot: WeatherData,
    val originalImagePath: String?,
    val compressedImagePath: String?,
    val originalSizeKb: Long,
    val compressedSizeKb: Long,
    val notes: String
)
