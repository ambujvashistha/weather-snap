// app/src/main/java/com/ambuj/weathersnap/data/local/entity/ReportDraftEntity.kt
package com.ambuj.weathersnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted in-progress report. The draftId is a stable UUID created when the user
 * opens Create Report. Frozen weather snapshot (JSON) and the captured-image paths
 * survive process death + rotation. On Save we atomically promote this draft into
 * a [ReportEntity] keyed by draftId so retries cannot create duplicates.
 */
@Entity(tableName = "report_drafts")
data class ReportDraftEntity(
    @PrimaryKey val draftId: String,
    val weatherJson: String,
    val originalImagePath: String?,
    val compressedImagePath: String?,
    val originalSizeKb: Long,
    val compressedSizeKb: Long,
    val notes: String,
    val updatedAt: Long = System.currentTimeMillis()
)
