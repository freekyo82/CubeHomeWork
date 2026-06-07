package com.example.cubehomework.ui.sort

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.example.cubehomework.R
import com.example.cubehomework.databinding.FragmentSortBottomSheetBinding
import com.example.cubehomework.ui.list.SortType
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SortBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentSortBottomSheetBinding? = null
    private val binding get() = _binding!!

    companion object {
        const val TAG = "SortBottomSheetFragment"
        const val REQUEST_KEY = "sort_request"
        const val KEY_SORT_TYPE = "sort_type"
        private const val ARG_CURRENT_SORT = "current_sort"

        fun newInstance(currentSortType: SortType) = SortBottomSheetFragment().apply {
            arguments = bundleOf(ARG_CURRENT_SORT to currentSortType.name)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSortBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentSortType = SortType.valueOf(
            arguments?.getString(ARG_CURRENT_SORT) ?: SortType.BY_CODE.name
        )

        when (currentSortType) {
            SortType.BY_CODE -> binding.rbByCode.isChecked = true
            SortType.BY_CLOSING_PRICE -> binding.rbByClosingPrice.isChecked = true
            SortType.BY_CHANGE -> binding.rbByChange.isChecked = true
            SortType.BY_TRADE_VOLUME -> binding.rbByTradeVolume.isChecked = true
        }

        binding.radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val sortType = when (checkedId) {
                R.id.rbByCode -> SortType.BY_CODE
                R.id.rbByClosingPrice -> SortType.BY_CLOSING_PRICE
                R.id.rbByChange -> SortType.BY_CHANGE
                R.id.rbByTradeVolume -> SortType.BY_TRADE_VOLUME
                else -> SortType.BY_CODE
            }
            setFragmentResult(REQUEST_KEY, bundleOf(KEY_SORT_TYPE to sortType.name))
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
