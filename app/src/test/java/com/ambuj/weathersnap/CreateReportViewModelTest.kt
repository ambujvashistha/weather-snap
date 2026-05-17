package com.ambuj.weathersnap

import androidx.lifecycle.SavedStateHandle
import com.ambuj.weathersnap.domain.model.Report
import com.ambuj.weathersnap.domain.model.ReportDraft
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.ambuj.weathersnap.domain.repository.ReportRepository
import com.ambuj.weathersnap.domain.usecase.SaveReportUseCase
import com.ambuj.weathersnap.ui.createreport.CreateReportViewModel
import com.ambuj.weathersnap.ui.createreport.DraftLoadState
import com.ambuj.weathersnap.ui.createreport.SavePhase
import com.ambuj.weathersnap.util.ImageFileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CreateReportViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val draftRepo: ReportDraftRepository = mock()
    private val reportRepo: ReportRepository = mock()
    private val imageFiles: ImageFileManager = mock()

    private val sampleWeather = WeatherData(
        cityName = "Ben",
        country = "Iran",
        temperature = 17.0,
        humidity = 43.0,
        windSpeed = 3.83,
        pressure = 791.0,
        condition = "Partly cloudy"
    )

    private val draftId = "abc-123"

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads draft and exposes frozen weather`() = runTest(dispatcher) {
        whenever(draftRepo.get(draftId)).thenReturn(
            ReportDraft(
                draftId = draftId,
                weatherSnapshot = sampleWeather,
                originalImagePath = "/tmp/orig.jpg",
                compressedImagePath = "/tmp/comp.jpg",
                originalSizeKb = 552,
                compressedSizeKb = 84,
                notes = "Hello"
            )
        )
        val vm = buildVm()
        advanceUntilIdle()
        assertEquals(DraftLoadState.Ready, vm.loadState.value)
        assertEquals(sampleWeather, vm.weather.value)
        assertEquals("Hello", vm.notes.value)
    }

    @Test
    fun `save is idempotent on repeat clicks`() = runTest(dispatcher) {
        whenever(draftRepo.get(draftId)).thenReturn(
            ReportDraft(
                draftId = draftId,
                weatherSnapshot = sampleWeather,
                originalImagePath = "/tmp/orig.jpg",
                compressedImagePath = "/tmp/comp.jpg",
                originalSizeKb = 552,
                compressedSizeKb = 84,
                notes = ""
            )
        )
        whenever(imageFiles.copyDraftToReportStorage(eq(draftId), any(), any()))
            .thenReturn("/final/orig.jpg" to "/final/comp.jpg")
        whenever(reportRepo.saveReport(any())).thenReturn(7L)

        val vm = buildVm()
        advanceUntilIdle()
        vm.save()
        vm.save()
        vm.save()
        advanceUntilIdle()

        verify(reportRepo, times(1)).saveReport(any())
        verify(draftRepo, times(1)).delete(draftId)
        assertEquals(SavePhase.SAVED, vm.savePhase.value)
    }

    @Test
    fun `weather snapshot is the frozen draft value, not a refresh`() = runTest(dispatcher) {
        val draftWeather = sampleWeather.copy(temperature = 17.0)
        whenever(draftRepo.get(draftId)).thenReturn(
            ReportDraft(
                draftId = draftId,
                weatherSnapshot = draftWeather,
                originalImagePath = "/tmp/orig.jpg",
                compressedImagePath = "/tmp/comp.jpg",
                originalSizeKb = 1,
                compressedSizeKb = 1,
                notes = ""
            )
        )
        whenever(imageFiles.copyDraftToReportStorage(eq(draftId), any(), any()))
            .thenReturn("/p/orig.jpg" to "/p/comp.jpg")
        whenever(reportRepo.saveReport(any())).thenReturn(1L)

        val vm = buildVm()
        advanceUntilIdle()
        vm.save()
        advanceUntilIdle()

        val captor = argumentCaptor<Report>()
        verify(reportRepo).saveReport(captor.capture())
        val saved = captor.firstValue
        assertEquals(17.0, saved.temperature, 0.001)
        assertEquals(draftId, saved.draftId)
        assertNotNull(saved.draftId)
    }

    private fun buildVm(): CreateReportViewModel {
        val saveUseCase = SaveReportUseCase(reportRepo)
        return CreateReportViewModel(
            savedStateHandle = SavedStateHandle(mapOf("draftId" to draftId)),
            draftRepository = draftRepo,
            saveReportUseCase = saveUseCase,
            imageFiles = imageFiles
        )
    }
}

