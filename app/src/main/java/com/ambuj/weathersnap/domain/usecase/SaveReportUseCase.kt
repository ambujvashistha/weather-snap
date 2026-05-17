// app/src/main/java/com/ambuj/weathersnap/domain/usecase/SaveReportUseCase.kt
package com.ambuj.weathersnap.domain.usecase

import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.domain.repository.ReportRepository
import javax.inject.Inject

class SaveReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(report: Report): Long = repository.saveReport(report)
}
