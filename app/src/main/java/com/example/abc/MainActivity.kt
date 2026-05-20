package com.example.abc

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.example.abc.components.StatisticsBottomSheetDialog
import com.example.abc.adapters.AttractionAdapter
import com.example.abc.adapters.CarouselAdapter
import com.example.abc.data.repository.MockDataProvider
import com.example.abc.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val provider = MockDataProvider(applicationContext)
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(provider) as T
            }
        }
    }
    private val carouselAdapter = CarouselAdapter()
    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            viewModel.onCityChange(position)
            updateIndicators(position)
        }
    }
    private val attractionAdapter = AttractionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupRecyclerView()
        setupSearch()
        setupFab()

        observeViewModel()
    }

    private fun setupViewPager() {
        binding.viewPager.apply {
            adapter = carouselAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            registerOnPageChangeCallback(pageChangeCallback)
        }
    }

    private fun setupIndicators(count: Int) {
        val indicators = Array(count) {
            ImageView(this)
        }

        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(8, 0, 8, 0)
        }

        indicators.forEach { imageView ->
            imageView.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.indicator_inactive
                )
            )

            imageView.layoutParams = layoutParams

            binding.layoutIndicators.addView(imageView)
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerAttractions.adapter = attractionAdapter
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            viewModel.onSearchQueryChange(text?.toString() ?: "")
        }
    }

    private fun setupFab() {
        binding.fabStatistics.setOnClickListener {
            showStatisticsBottomSheet()
        }
    }

    private fun observeViewModel() {
        viewModel.pages.observe(this) { pages ->
            carouselAdapter.submitList(pages)
            binding.layoutIndicators.removeAllViews()
            setupIndicators(pages.size)
            updateIndicators(viewModel.currentPageIndex.value ?: 0)
        }

        viewModel.currentPageIndex.observe(this) { index ->
            if (index != binding.viewPager.currentItem) {
                binding.viewPager.setCurrentItem(index, true)
            }
        }

        viewModel.searchQuery.observe(this) { query ->
            if (binding.etSearch.text?.toString() != query) {
                binding.etSearch.setText(query)
                binding.etSearch.setSelection(query.length)
            }
        }

        viewModel.filteredAttractions.observe(this) { attractions ->
            attractionAdapter.submitList(attractions)

            val currentIndex = viewModel.currentPageIndex.value ?: 0
            viewModel.pages.value?.getOrNull(currentIndex)?.let { page ->
                binding.tvCityName.text =
                    getString(R.string.city_country_format, page.city, page.country)
            }
        }
    }

    private fun updateIndicators(position: Int) {
        val childCount = binding.layoutIndicators.childCount

        for (i in 0 until childCount) {
            val imageView = binding.layoutIndicators.getChildAt(i) as ImageView

            val drawableId =
                if (i == position) {
                    R.drawable.indicator_active
                } else {
                    R.drawable.indicator_inactive
                }

            imageView.setImageDrawable(
                ContextCompat.getDrawable(this, drawableId)
            )
        }
    }

    private fun showStatisticsBottomSheet() {
        val bottomSheet = StatisticsBottomSheetDialog()
        bottomSheet.show(supportFragmentManager, "StatisticsBottomSheet")
    }

    override fun onDestroy() {
        binding.viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}