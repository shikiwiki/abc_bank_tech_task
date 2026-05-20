package com.example.abc.features.showcase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.abc.data.model.Attraction
import com.example.abc.data.model.Page
import com.example.abc.data.model.Statistics
import com.example.abc.data.model.TopCharacter
import com.example.abc.data.repository.DataProvider
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import kotlin.time.Duration.Companion.milliseconds

class ShowcaseViewModel(
    private val dataProvider: DataProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShowcaseUiState>(ShowcaseUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _currentPageIndex = MutableStateFlow(0)
    val currentPageIndex = _currentPageIndex.asStateFlow()

    val currentCity: StateFlow<Page?> = combine(
        uiState,
        _currentPageIndex
    ) { state, index ->
        (state as? ShowcaseUiState.Success)?.cities?.getOrNull(index)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    @OptIn(FlowPreview::class)
    private val _debouncedQuery = _searchQuery
        .debounce(300.milliseconds)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val filteredAttractions: StateFlow<List<Attraction>> = combine(
        currentCity,
        _debouncedQuery
    ) { city, query ->
        if (city == null) {
            emptyList()
        } else if (query.isBlank()) {
            city.items
        } else {
            city.items.filter { attraction ->
                attraction.title.contains(query, ignoreCase = true) ||
                        attraction.description.contains(query, ignoreCase = true) ||
                        attraction.category.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val statistics: StateFlow<Statistics> = combine(
        uiState,
        currentCity,
        filteredAttractions
    ) { state, city, attractions ->
        if (state !is ShowcaseUiState.Success) {
            return@combine Statistics("", 0, emptyList())
        }

        val textToAnalyze = attractions.joinToString(" ") {
            (it.title + " " + it.description).lowercase()
        }

        val topCharacters = textToAnalyze
            .filter { it.isLetter() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(3)
            .map { (first, second) -> TopCharacter(first, second) }

        Statistics(
            currentCity = city?.city ?: "",
            totalItems = city?.items?.size ?: 0,
            topCharacters = topCharacters
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Statistics("", 0, emptyList())
    )

    init {
        loadData()
    }

    fun loadData() {
        _uiState.value = ShowcaseUiState.Loading
        viewModelScope.launch {
            try {
                /*** Simulate network delay ***/
                delay(500.milliseconds)

                /*** Simulate occasional error (25% chance) ***/
                if (Math.random() < 0.25) {
                    _uiState.value =
                        ShowcaseUiState.Error("Failed to load data. Please, try again.")
                    return@launch
                }

                val pages = dataProvider.getAllPages()
                _uiState.value = ShowcaseUiState.Success(pages)
            } catch (e: Exception) {
                _uiState.value = ShowcaseUiState.Error(message = e.message ?: "Unknown error")
            }
        }
    }

    fun onCityChange(newIndex: Int) {
        _currentPageIndex.update { newIndex }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.update { query.trim() }
    }
}