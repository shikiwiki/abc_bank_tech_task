package com.example.abc.features.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.abc.R
import com.example.abc.data.model.Attraction
import com.example.abc.data.model.Page
import com.example.abc.data.model.Statistics
import com.example.abc.features.showcase.components.AttractionItem
import com.example.abc.features.showcase.components.CitiesView
import com.example.abc.features.showcase.components.PagerIndicator
import com.example.abc.features.showcase.components.SearchBar
import com.example.abc.ui.components.bottom_sheet.StatisticsBottomSheet

@Composable
fun ShowcasePage(
    viewModel: ShowcaseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentPageIndex by viewModel.currentPageIndex.collectAsStateWithLifecycle()
    val filteredAttractions by viewModel.filteredAttractions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statistics by viewModel.statistics.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is ShowcaseUiState.Success -> {
            ShowcaseContent(
                cityPages = state.cities,
                filteredAttractions = filteredAttractions,
                statistics = statistics,
                currentPageIndex = currentPageIndex,
                onCityChange = viewModel::onCityChange,
                searchQuery = searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = modifier
            )
        }

        ShowcaseUiState.Loading -> LoadingScreen()

        is ShowcaseUiState.Error -> ErrorScreen(
            message = state.message,
            onRetry = { viewModel.loadData() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowcaseContent(
    cityPages: List<Page>,
    filteredAttractions: List<Attraction>,
    statistics: Statistics,
    currentPageIndex: Int,
    onCityChange: (Int) -> Unit,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStatisticsBottomSheet by remember { mutableStateOf(false) }

    val cityPagerState = rememberPagerState(initialPage = currentPageIndex) { cityPages.size }

    if (showStatisticsBottomSheet)
        StatisticsBottomSheet(
            statistics = statistics,
            onDismiss = { showStatisticsBottomSheet = false },
        )

    LaunchedEffect(currentPageIndex) {
        if (cityPagerState.currentPage != currentPageIndex && currentPageIndex in cityPages.indices) {
            cityPagerState.animateScrollToPage(currentPageIndex)
        }
    }

    LaunchedEffect(cityPagerState.currentPage) {
        onCityChange(cityPagerState.currentPage)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = { showStatisticsBottomSheet = true }) {
                Icon(
                    Icons.Default.Analytics,
                    contentDescription = stringResource(R.string.statistics)
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                CitiesView(
                    pages = cityPages,
                    pagerState = cityPagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
                PagerIndicator(
                    pageCount = cityPages.size,
                    currentPage = cityPagerState.currentPage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }

            stickyHeader {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                )
            }

            item {
                val currentPage = cityPages.getOrNull(currentPageIndex)
                currentPage?.let {
                    Text(
                        text = stringResource(R.string.city_country_format, it.city, it.country),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            if (filteredAttractions.isEmpty() && searchQuery.isNotBlank()) {
                item {
                    Text(
                        text = stringResource(R.string.no_attraction_found, searchQuery),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            } else {
                items(filteredAttractions, key = { it.id }) { attraction ->
                    AttractionItem(attraction = attraction)
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}