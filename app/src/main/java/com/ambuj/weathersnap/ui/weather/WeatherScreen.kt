// app/src/main/java/com/ambuj/weathersnap/ui/weather/WeatherScreen.kt
package com.ambuj.weathersnap.ui.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ambuj.weathersnap.domain.model.CityResult
import com.ambuj.weathersnap.domain.model.WeatherData
import com.ambuj.weathersnap.ui.components.EmptyState
import com.ambuj.weathersnap.ui.components.HeaderCard
import com.ambuj.weathersnap.ui.components.InlineError
import com.ambuj.weathersnap.ui.components.LoadingBlock
import com.ambuj.weathersnap.ui.components.PrimaryPillButton
import com.ambuj.weathersnap.ui.components.SurfaceCard
import com.ambuj.weathersnap.ui.components.WeatherSummary
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.AppBackground
import com.ambuj.weathersnap.ui.theme.SurfaceCardElevated
import com.ambuj.weathersnap.ui.theme.SurfaceOutline
import com.ambuj.weathersnap.ui.theme.TextMuted
import com.ambuj.weathersnap.ui.theme.TextPrimary
import com.ambuj.weathersnap.ui.theme.TextSecondary
import com.ambuj.weathersnap.ui.theme.WeatherSnapTheme
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen(
    onNavigateToCreateReport: (draftId: String) -> Unit,
    onNavigateToReports: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val suggestionsLoading by viewModel.suggestionsLoading.collectAsState()
    val resumable by viewModel.resumable.collectAsState()
    val scope = rememberCoroutineScope()

    // Re-check draft DB every time this screen is resumed (e.g. back from Reports after saving)
    LifecycleResumeEffect(Unit) {
        viewModel.refreshResumable()
        onPauseOrDispose {}
    }

    WeatherScreenContent(
        uiState = uiState,
        searchQuery = searchQuery,
        suggestions = suggestions,
        suggestionsLoading = suggestionsLoading,
        resumable = resumable,
        onQueryChange = viewModel::onQueryChanged,
        onSearch = viewModel::onSearchSubmitted,
        onCitySelected = viewModel::onCitySelected,
        onResumeDraft = { onNavigateToCreateReport(it.draftId) },
        onDiscardDraft = viewModel::discardResumable,
        onReportsClick = onNavigateToReports,
        onCreateReportClick = {
            scope.launch {
                val id = viewModel.beginReportDraft() ?: return@launch
                viewModel.refreshResumable()
                onNavigateToCreateReport(id)
            }
        }
    )
}

@Composable
fun WeatherScreenContent(
    uiState: WeatherUiState,
    searchQuery: String,
    suggestions: List<CityResult>,
    suggestionsLoading: Boolean,
    resumable: ResumableDraft?,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onCitySelected: (CityResult) -> Unit,
    onResumeDraft: (ResumableDraft) -> Unit,
    onDiscardDraft: () -> Unit,
    onReportsClick: () -> Unit,
    onCreateReportClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1C14),
                        AppBackground
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderCard(
                title = "WeatherSnap",
                subtitle = "Live weather reports with camera evidence",
                actionLabel = "Reports",
                onActionClick = onReportsClick
            )

            AnimatedVisibility(
                visible = resumable != null,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(180))
            ) {
                resumable?.let {
                    ResumeDraftBanner(
                        draft = it,
                        onResume = { onResumeDraft(it) },
                        onDiscard = onDiscardDraft
                    )
                }
            }

            CitySearchCard(
                query = searchQuery,
                onQueryChange = onQueryChange,
                onSearch = {
                    focusManager.clearFocus()
                    onSearch()
                }
            )

            AnimatedVisibility(
                visible = suggestions.isNotEmpty() || suggestionsLoading,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(180))
            ) {
                SuggestionList(
                    suggestions = suggestions,
                    isLoading = suggestionsLoading,
                    onSelect = {
                        focusManager.clearFocus()
                        onCitySelected(it)
                    }
                )
            }

            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 8 })
                        .togetherWith(fadeOut(tween(180)))
                },
                label = "weather-state"
            ) { state ->
                when (state) {
                    is WeatherUiState.Idle -> EmptyState(
                        title = "No weather loaded",
                        subtitle = "Enter more than 2 letters, choose a city, then search."
                    )
                    is WeatherUiState.Loading -> LoadingBlock()
                    is WeatherUiState.Success -> {
                        SurfaceCard {
                            WeatherSummary(weather = state.weather)
                            Spacer(modifier = Modifier.height(16.dp))
                            ReportReadinessRow()
                            Spacer(modifier = Modifier.height(16.dp))
                            PrimaryPillButton(
                                text = "Create Report",
                                onClick = onCreateReportClick
                            )
                        }
                    }
                    is WeatherUiState.Empty -> EmptyState(
                        title = "No matching cities",
                        subtitle = "Try a different query"
                    )
                    is WeatherUiState.Error -> InlineError(message = state.message)
                }
            }
        }
    }
}

@Composable
private fun ResumeDraftBanner(
    draft: ResumableDraft,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    SurfaceCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(AccentLime)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Unsaved",
                    color = AccentDark,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.padding(end = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.cityLabel,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${draft.condition} • ${relativeAgo(draft.updatedAt)}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(AccentLime)
                    .clickable(onClick = onResume),
            ) {
                Text(
                    text = "Resume",
                    color = AccentDark,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppBackground)
                    .border(1.dp, SurfaceOutline, RoundedCornerShape(22.dp))
                    .clickable(onClick = onDiscard),
            ) {
                Text(
                    text = "Discard",
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun relativeAgo(updatedAt: Long): String {
    val deltaMs = (System.currentTimeMillis() - updatedAt).coerceAtLeast(0)
    val mins = deltaMs / 60_000
    return when {
        mins < 1 -> "just now"
        mins < 60 -> "${mins} min ago"
        mins < 60 * 24 -> "${mins / 60} hr ago"
        else -> "${mins / 1440} d ago"
    }
}

@Composable
private fun CitySearchCard(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    SurfaceCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCardElevated)
                    .border(
                        width = 1.dp,
                        color = if (isFocused) AccentLime else SurfaceOutline,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                TextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    singleLine = true,
                    label = { Text("City") },
                    placeholder = { Text("Search a city", color = TextMuted) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { 
                        focusManager.clearFocus()
                        onSearch() 
                    }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedLabelColor = AccentLime,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = AccentLime
                    )
                )
            }
            Spacer(modifier = Modifier.padding(end = 10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AccentLime)
                    .clickable(onClick = onSearch)
                    .padding(horizontal = 22.dp)
            ) {
                Text(
                    text = "Search",
                    color = AccentDark,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter more than 2 letters to start city suggestions.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun SuggestionList(
    suggestions: List<CityResult>,
    isLoading: Boolean,
    onSelect: (CityResult) -> Unit
) {
    SurfaceCard(contentPadding = 12.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = AccentLime,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = "Finding cities...",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Column(
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                suggestions.forEachIndexed { index, city ->
                    if (index > 0 || isLoading) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            thickness = 0.5.dp,
                            color = SurfaceOutline.copy(alpha = 0.5f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(SurfaceCardElevated.copy(alpha = 0.3f))
                            .border(1.dp, SurfaceOutline.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                            .clickable { onSelect(city) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = city.getDisplayName(),
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportReadinessRow() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCardElevated)
            .border(1.dp, SurfaceOutline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Report readiness",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Camera and Room DB enabled",
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val previewWeather = WeatherData(
    cityName = "Ben",
    country = "Iran",
    temperature = 17.0,
    humidity = 43.0,
    windSpeed = 3.83,
    pressure = 791.0,
    condition = "Partly cloudy"
)

@Preview(name = "Weather - success", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun WeatherSuccessPreview() {
    WeatherSnapTheme {
        WeatherScreenContent(
            uiState = WeatherUiState.Success(previewWeather),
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
            onCreateReportClick = {}
        )
    }
}

@Preview(name = "Weather - resume banner", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun WeatherResumePreview() {
    WeatherSnapTheme {
        WeatherScreenContent(
            uiState = WeatherUiState.Success(previewWeather),
            searchQuery = "Ben",
            suggestions = emptyList(),
            suggestionsLoading = false,
            resumable = ResumableDraft(
                draftId = "demo",
                cityLabel = "Ben, Iran",
                condition = "Partly cloudy",
                updatedAt = System.currentTimeMillis() - 3 * 60_000
            ),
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

@Preview(name = "Weather - loading", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun WeatherLoadingPreview() {
    WeatherSnapTheme {
        WeatherScreenContent(
            uiState = WeatherUiState.Loading,
            searchQuery = "Be",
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

@Preview(name = "Weather - empty", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun WeatherEmptyPreview() {
    WeatherSnapTheme {
        WeatherScreenContent(
            uiState = WeatherUiState.Empty,
            searchQuery = "Zzz",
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

@Preview(name = "Weather - error", showBackground = true, backgroundColor = 0xFF0F100D)
@Composable
private fun WeatherErrorPreview() {
    WeatherSnapTheme {
        WeatherScreenContent(
            uiState = WeatherUiState.Error("Network unreachable"),
            searchQuery = "Ben",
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
