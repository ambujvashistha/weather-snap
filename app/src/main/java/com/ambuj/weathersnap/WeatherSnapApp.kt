// app/src/main/java/com/ambuj/weathersnap/WeatherSnapApp.kt
package com.ambuj.weathersnap

import android.app.Application
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.ambuj.weathersnap.domain.repository.ReportRepository
import com.ambuj.weathersnap.util.ImageFileManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class WeatherSnapApp : Application() {

    @Inject lateinit var draftRepo: ReportDraftRepository
    @Inject lateinit var reportRepo: ReportRepository
    @Inject lateinit var imageFiles: ImageFileManager

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ioScope.launch {
            // Drop draft folders for any draftId that's no longer tracked,
            // and report images that aren't referenced by a saved row.
            imageFiles.clearUnusedDraftData(draftRepo.allIds())
            imageFiles.deleteUnlinkedImages(reportRepo.referencedImagePaths())
        }
    }
}
