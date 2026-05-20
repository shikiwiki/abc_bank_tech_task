package com.example.abc.features.showcase

import com.example.abc.data.model.Page

sealed interface ShowcaseUiState {
    data class Success(
        val cities: List<Page> = emptyList(),
    ) : ShowcaseUiState

    data class Error(val message: String) : ShowcaseUiState

    data object Loading : ShowcaseUiState
}