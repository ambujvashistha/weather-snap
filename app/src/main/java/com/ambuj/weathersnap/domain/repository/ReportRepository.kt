// app/src/main/java/com/ambuj/weathersnap/domain/repository/ReportRepository.kt
package com.ambuj.weathersnap.domain.repository

import com.ambuj.weathersnap.domain.model.Report

interface ReportRepository {
    /**
     * Insert-or-return-existing keyed by [Report.draftId]. Idempotent: a duplicate
     * save attempt from the same draft returns the row that already exists,
     * never creates a second one.
     */
    suspend fun saveReport(report: Report): Long
    suspend fun getReports(): List<Report>
    suspend fun referencedImagePaths(): Set<String>
}
