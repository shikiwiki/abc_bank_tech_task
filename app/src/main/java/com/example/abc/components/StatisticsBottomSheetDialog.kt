package com.example.abc.components

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.abc.MainViewModel
import com.example.abc.R
import com.example.abc.data.model.Statistics
import com.example.abc.databinding.DialogStatisticsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class StatisticsBottomSheetDialog : BottomSheetDialogFragment() {

    private var _binding: DialogStatisticsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels(ownerProducer = { requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadStatistics()
        viewModel.statistics.observe(viewLifecycleOwner) { stats ->
            stats?.let { updateStatistics(it) }
        }
    }

    private fun updateStatistics(statistics: Statistics) {
        with(binding) {
            tvTitle.text = getString(R.string.in_city_format, statistics.currentCity)
            tvTotalAttractions.text = getString(
                R.string.current_destination,
                statistics.totalItems
            )

            val charsText = statistics.topCharacters.joinToString("\n") { (char, count) ->
                getString(R.string.char_appears_format, char, count)
            }
            tvTopCharacters.text = charsText.ifEmpty { getString(R.string.no_data_available) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}