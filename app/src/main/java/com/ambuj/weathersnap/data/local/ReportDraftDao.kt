// app/src/main/java/com/ambuj/weathersnap/data/local/ReportDraftDao.kt
package com.ambuj.weathersnap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ambuj.weathersnap.data.local.entity.ReportDraftEntity

@Dao
interface ReportDraftDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(draft: ReportDraftEntity)

    @Query("SELECT * FROM report_drafts WHERE draftId = :id")
    suspend fun get(id: String): ReportDraftEntity?

    @Query("SELECT * FROM report_drafts ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatest(): ReportDraftEntity?

    @Query("SELECT * FROM report_drafts")
    suspend fun getAll(): List<ReportDraftEntity>

    @Query("DELETE FROM report_drafts WHERE draftId = :id")
    suspend fun delete(id: String)
}
