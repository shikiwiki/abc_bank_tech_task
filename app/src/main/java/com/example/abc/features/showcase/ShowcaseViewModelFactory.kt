package com.example.abc.features.showcase

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.abc.data.repository.MockDataProvider

class ShowcaseViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ShowcaseViewModel::class.java)) {
            "Unknown ViewModel class: $modelClass"
        }
        val dataProvider = MockDataProvider(context)
        return ShowcaseViewModel(dataProvider) as T
    }
}