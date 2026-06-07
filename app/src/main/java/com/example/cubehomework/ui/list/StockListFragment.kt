package com.example.cubehomework.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cubehomework.R
import com.example.cubehomework.databinding.FragmentStockListBinding
import com.example.cubehomework.domain.model.StockUiModel
import com.example.cubehomework.ui.sort.SortBottomSheetFragment
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StockListFragment : Fragment() {

    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StockListViewModel by viewModels()
    private lateinit var adapter: StockAdapter
    private var displayedSortType: SortType? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupMenu()
        observeUiState()
        setupFragmentResultListener()
    }

    private fun setupRecyclerView() {
        adapter = StockAdapter { stock -> navigateToDetail(stock) }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun setupMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_stock_list, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return if (menuItem.itemId == R.id.action_sort) {
                    showSortBottomSheet()
                    true
                } else false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupFragmentResultListener() {
        parentFragmentManager.setFragmentResultListener(
            SortBottomSheetFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val sortTypeName = bundle.getString(SortBottomSheetFragment.KEY_SORT_TYPE) ?: return@setFragmentResultListener
            viewModel.onSortSelected(SortType.valueOf(sortTypeName))
        }
    }

    private fun showSortBottomSheet() {
        val currentSortType = (viewModel.uiState.value as? UiState.Success)?.sortType ?: SortType.BY_CODE
        SortBottomSheetFragment.newInstance(currentSortType)
            .show(parentFragmentManager, SortBottomSheetFragment.TAG)
    }

    private fun navigateToDetail(stock: StockUiModel) {
        val action = StockListFragmentDirections.actionStockListFragmentToStockDetailFragment(stock)
        findNavController().navigate(action)
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is UiState.Loading -> showLoading()
                        is UiState.Success -> showSuccess(state)
                        is UiState.Error -> showError(state.message)
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    private fun showSuccess(state: UiState.Success) {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE

        val shouldScrollToTop = displayedSortType != null && displayedSortType != state.sortType
        displayedSortType = state.sortType

        adapter.submitList(state.items) {
            if (shouldScrollToTop) {
                binding.recyclerView.scrollToPosition(0)
            }
        }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE)
            .setAction("重試") { viewModel.loadStocks() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
