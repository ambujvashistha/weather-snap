// app/src/main/java/com/ambuj/weathersnap/data/repository/ReportRepositoryImpl.kt
package com.ambuj.weathersnap.data.repository

import com.ambuj.weathersnap.data.local.ReportDao
import com.ambuj.weathersnap.data.local.entity.ReportEntity
import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.domain.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ReportRepositoryImpl @Inject constructor(
    private val dao: ReportDao
) : ReportRepository {

    override suspend fun saveReport(report: Report): Long = withContext(Dispatchers.IO) {
        report.draftId?.let { dao.findIdByDraft(it) }?.let { return@withContext it }
        val entity = ReportEntity(
            draftId = report.draftId,
            cityName = report.cityName,
            country = report.country,
            condition = report.condition,
            temperature = report.temperature,
            humidity = report.humidity,
            windSpeed = report.windSpeed,
            pressure = report.pressure,
            originalImagePath = report.originalImagePath,
            compressedImagePath = report.compressedImagePath,
            originalSizeKb = report.originalSizeKb,
            compressedSizeKb = report.compressedSizeKb,
            notes = report.notes,
            timestamp = report.timestamp
        )
        val inserted = dao.insertReport(entity)
        if (inserted != -1L) inserted
        else report.draftId?.let { dao.findIdByDraft(it) } ?: -1L
    }

    override suspend fun getReports(): List<Report> = withContext(Dispatchers.IO) {
        dao.getAllReports().map { it.toDomain() }
    }

    override suspend fun referencedImagePaths(): Set<String> = withContext(Dispatchers.IO) {
        (dao.getAllCompressedPaths() + dao.getAllOriginalPaths()).toSet()
    }

    private fun ReportEntity.toDomain() = Report(
        id = id,
        draftId = draftId,
        cityName = cityName,
        country = country,
        condition = condition,
        temperature = temperature,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        originalImagePath = originalImagePath,
        compressedImagePath = compressedImagePath,
        originalSizeKb = originalSizeKb,
        compressedSizeKb = compressedSizeKb,
        notes = notes,
        timestamp = timestamp
    )
}
