// app/src/main/java/com/ambuj/weathersnap/data/repository/ReportDraftRepositoryImpl.kt
package com.ambuj.weathersnap.data.repository

import com.ambuj.weathersnap.data.local.ReportDraftDao
import com.ambuj.weathersnap.data.local.entity.ReportDraftEntity
import com.ambuj.weathersnap.domain.model.ReportDraft
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ReportDraftRepositoryImpl @Inject constructor(
    private val dao: ReportDraftDao,
    private val gson: Gson
) : ReportDraftRepository {

    override suspend fun get(draftId: String): ReportDraft? = withContext(Dispatchers.IO) {
        dao.get(draftId)?.toDomain()
    }

    override suspend fun getLatest(): Pair<ReportDraft, Long>? = withContext(Dispatchers.IO) {
        dao.getLatest()?.let { it.toDomain() to it.updatedAt }
    }

    override suspend fun save(draft: ReportDraft) = withContext(Dispatchers.IO) {
        dao.upsert(
            ReportDraftEntity(
                draftId = draft.draftId,
                weatherJson = gson.toJson(draft.weatherSnapshot),
                originalImagePath = draft.originalImagePath,
                compressedImagePath = draft.compressedImagePath,
                originalSizeKb = draft.originalSizeKb,
                compressedSizeKb = draft.compressedSizeKb,
                notes = draft.notes
            )
        )
    }

    override suspend fun delete(draftId: String) = withContext(Dispatchers.IO) {
        dao.delete(draftId)
    }

    override suspend fun allIds(): Set<String> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.draftId }.toSet()
    }

    private fun ReportDraftEntity.toDomain(): ReportDraft = ReportDraft(
        draftId = draftId,
        weatherSnapshot = gson.fromJson(weatherJson, WeatherData::class.java),
        originalImagePath = originalImagePath,
        compressedImagePath = compressedImagePath,
        originalSizeKb = originalSizeKb,
        compressedSizeKb = compressedSizeKb,
        notes = notes
    )
}
