// app/src/main/java/com/ambuj/weathersnap/domain/repository/ReportDraftRepository.kt
package com.ambuj.weathersnap.domain.repository

import com.ambuj.weathersnap.domain.model.ReportDraft

interface ReportDraftRepository {
    suspend fun get(draftId: String): ReportDraft?
    suspend fun getLatest(): Pair<ReportDraft, Long>?
    suspend fun save(draft: ReportDraft)
    suspend fun delete(draftId: String)
    suspend fun allIds(): Set<String>
}
