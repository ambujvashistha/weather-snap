// app/src/main/java/com/ambuj/weathersnap/domain/usecase/GetReportsUseCase.kt
package com.ambuj.weathersnap.domain.usecase

import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.domain.repository.ReportRepository
import javax.inject.Inject

class GetReportsUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(): List<Report> {
        return repository.getReports()
    }
}
