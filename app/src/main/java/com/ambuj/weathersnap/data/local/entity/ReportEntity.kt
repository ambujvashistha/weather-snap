// app/src/main/java/com/ambuj/weathersnap/data/local/entity/ReportEntity.kt
package com.ambuj.weathersnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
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
