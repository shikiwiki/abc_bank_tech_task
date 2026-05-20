package com.example.abc

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.abc.data.model.Attraction
import com.example.abc.data.model.Page
import com.example.abc.data.model.Statistics
import com.example.abc.data.model.TopCharacter
import com.example.abc.data.repository.DataProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainViewModel(
    private val dataProvider: DataProvider
) : ViewModel() {

    private val _pages = MutableLiveData<List<Page>>()
    val pages: LiveData<List<Page>> = _pages

    private val _currentPageIndex = MutableLiveData(0)
    val currentPageIndex: LiveData<Int> = _currentPageIndex

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _filteredAttractions = MediatorLiveData<List<Attraction>>()
    val filteredAttractions: LiveData<List<Attraction>> = _filteredAttractions

    private val _statistics = MutableLiveData<Statistics>()
    val statistics: LiveData<Statistics> = _statistics

    private var searchJob: Job? = null

    init {
        loadData()
        setupFilters()
    }

    private fun loadData() {
        viewModelScope.launch {
            _pages.value = dataProvider.getAllPages()
        }
    }

    private fun setupFilters() {
        _filteredAttractions.addSource(_pages) { updateFilteredAttractions() }
        _filteredAttractions.addSource(_currentPageIndex) { updateFilteredAttractions() }
        _filteredAttractions.addSource(_searchQuery) { updateFilteredAttractions() }
    }

    fun onCityChange(newIndex: Int) {
        if (newIndex != _currentPageIndex.value) {
            _currentPageIndex.value = newIndex
        }
    }

    fun onSearchQueryChange(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300.milliseconds)
            _searchQuery.value = query
        }
    }

    private fun updateFilteredAttractions() {
        val currentIndex = _currentPageIndex.value ?: 0
        val query = _searchQuery.value.orEmpty().trim()
        val currentPage = _pages.value?.getOrNull(currentIndex) ?: return

        val filtered = if (query.isBlank()) {
            currentPage.items
        } else {
            currentPage.items.filter { attraction ->
                attraction.title.contains(query, ignoreCase = true) ||
                        attraction.description.contains(query, ignoreCase = true) ||
                        attraction.category.contains(query, ignoreCase = true)
            }
        }
        _filteredAttractions.value = filtered
    }

    fun loadStatistics() {
        _statistics.value = calculateStatistics()
    }

    fun calculateStatistics(): Statistics {
        val currentIndex = _currentPageIndex.value ?: 0
        val currentPage = _pages.value?.getOrNull(currentIndex)
        val currentList = _filteredAttractions.value.orEmpty()

        val text = currentList.joinToString(" ") {
            (it.title + " " + it.description).lowercase()
        }

        val topCharacters = text.asSequence()
            .filter { it.isLetter() }
            .groupingBy { it }
            .eachCount()
            .asSequence()
            .sortedByDescending { it.value }
            .take(3)
            .map { TopCharacter(it.key, it.value) }
            .toList()

        return Statistics(
            currentCity = currentPage?.city ?: "",
            totalItems = currentPage?.items?.size ?: 0,
            topCharacters = topCharacters
        )
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}
