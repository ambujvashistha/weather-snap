package com.ambuj.weathersnap

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.ui.theme.WeatherSnapTheme
import com.ambuj.weathersnap.ui.weather.ResumableDraft
import com.ambuj.weathersnap.ui.weather.WeatherScreenContent
import com.ambuj.weathersnap.ui.weather.WeatherUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherScreenContentTest {

    @get:Rule val composeRule = createComposeRule()

    private val sampleWeather = WeatherData(
        cityName = "Ben",
        country = "Iran",
        temperature = 17.0,
        humidity = 43.0,
        windSpeed = 3.83,
        pressure = 791.0,
        condition = "Partly cloudy"
    )

    @Test
    fun idle_showsHeaderAndHelperText() {
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Idle,
                    searchQuery = "",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = {},
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNodeWithText("WeatherSnap").assertIsDisplayed()
        composeRule.onNodeWithText("Live weather reports with camera evidence").assertIsDisplayed()
        composeRule.onNodeWithText("Reports").assertIsDisplayed()
        composeRule.onNodeWithText("Enter more than 2 letters to start city suggestions.").assertIsDisplayed()
    }

    @Test
    fun typingInSearchField_invokesQueryChange() {
        var lastQuery = ""
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Idle,
                    searchQuery = "",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = { lastQuery = it },
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = {},
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("Ben")
        assertEquals("Ben", lastQuery)
    }

    @Test
    fun reportsActionClick_triggersCallback() {
        var clicked = false
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Idle,
                    searchQuery = "",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = { clicked = true },
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Reports").performClick()
        assertTrue(clicked)
    }

    @Test
    fun success_showsWeatherAndCreateReport() {
        var createClicked = false
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Success(sampleWeather),
                    searchQuery = "Ben, Iran",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = {},
                    onCreateReportClick = { createClicked = true }
                )
            }
        }
        composeRule.onNodeWithText("Ben, Iran").assertIsDisplayed()
        composeRule.onNodeWithText("Partly cloudy").assertIsDisplayed()
        composeRule.onNodeWithText("17°C").assertIsDisplayed()
        composeRule.onNodeWithText("Camera and Room DB enabled").assertIsDisplayed()
        composeRule.onNodeWithText("Create Report").performClick()
        assertTrue(createClicked)
    }

    @Test
    fun suggestion_selectInvokesCallback() {
        var picked: CityResult? = null
        val london = CityResult(id = 42L, name = "London", country = "UK", latitude = 0.0, longitude = 0.0)
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Idle,
                    searchQuery = "Lon",
                    suggestions = listOf(london),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = { picked = it },
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = {},
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNodeWithText("London, UK").performClick()
        assertEquals(london, picked)
    }

    @Test
    fun resumeBanner_rendersAndFiresCallbacks() {
        var resumed: ResumableDraft? = null
        var discarded = false
        val draft = ResumableDraft(
            draftId = "x",
            cityLabel = "Ben, Iran",
            condition = "Partly cloudy",
            updatedAt = System.currentTimeMillis() - 2 * 60_000
        )
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Idle,
                    searchQuery = "",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = draft,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = { resumed = it },
                    onDiscardDraft = { discarded = true },
                    onReportsClick = {},
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Unsaved").assertIsDisplayed()
        composeRule.onNodeWithText("Ben, Iran").assertIsDisplayed()
        composeRule.onNodeWithText("Resume").performClick()
        assertEquals(draft, resumed)

        composeRule.onNodeWithText("Discard").performClick()
        assertTrue(discarded)
    }

    @Test
    fun errorState_rendersMessage() {
        composeRule.setContent {
            WeatherSnapTheme {
                WeatherScreenContent(
                    uiState = WeatherUiState.Error("Network unreachable"),
                    searchQuery = "",
                    suggestions = emptyList(),
                    suggestionsLoading = false,
                    resumable = null,
                    onQueryChange = {},
                    onSearch = {},
                    onCitySelected = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onReportsClick = {},
                    onCreateReportClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Network unreachable").assertIsDisplayed()
    }
}
