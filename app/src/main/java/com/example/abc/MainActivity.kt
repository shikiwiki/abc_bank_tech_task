package com.example.abc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.Modifier
import com.example.abc.features.showcase.ShowcasePage
import com.example.abc.features.showcase.ShowcaseViewModel
import com.example.abc.features.showcase.ShowcaseViewModelFactory
import com.example.abc.ui.theme.AbcTheme

class MainActivity : ComponentActivity() {
    private val showcaseViewModel: ShowcaseViewModel by viewModels {
        ShowcaseViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AbcTheme {
                ShowcasePage(
                    viewModel = showcaseViewModel,
                    modifier = Modifier
                )
            }
        }
    }
}