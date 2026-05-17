// app/src/main/java/com/ambuj/weathersnap/data/local/ReportDao.kt
package com.ambuj.weathersnap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ambuj.weathersnap.data.local.entity.ReportEntity

@Dao
interface ReportDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReport(report: ReportEntity): Long

    @Query("SELECT id FROM reports WHERE draftId = :draftId LIMIT 1")
    suspend fun findIdByDraft(draftId: String): Long?

    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    suspend fun getAllReports(): List<ReportEntity>

    @Query("SELECT compressedImagePath FROM reports")
    suspend fun getAllCompressedPaths(): List<String>

    @Query("SELECT originalImagePath FROM reports")
    suspend fun getAllOriginalPaths(): List<String>
}
