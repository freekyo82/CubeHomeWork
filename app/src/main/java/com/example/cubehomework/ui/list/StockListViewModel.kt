package com.example.cubehomework.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cubehomework.data.repository.StockRepository
import com.example.cubehomework.domain.model.StockUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockListViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var allStocks: List<StockUiModel> = emptyList()
    private var currentSortType: SortType = SortType.BY_CODE

    init {
        loadStocks()
    }

    fun loadStocks() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                allStocks = repository.getStocks()
                _uiState.value = UiState.Success(
                    items = allStocks.sortedByType(currentSortType),
                    sortType = currentSortType
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "載入失敗，請稍後再試")
            }
        }
    }

    fun onSortSelected(sortType: SortType) {
        val current = _uiState.value
        if (currentSortType == sortType && current is UiState.Success) return

        currentSortType = sortType
        if (current is UiState.Success) {
            _uiState.value = current.copy(
                items = allStocks.sortedByType(sortType),
                sortType = sortType
            )
        }
    }

    private fun List<StockUiModel>.sortedByType(sortType: SortType): List<StockUiModel> =
        when (sortType) {
            SortType.BY_CODE -> sortedByDescending { it.code }
            SortType.BY_CLOSING_PRICE -> sortedByDescending { it.closingPrice.toDoubleOrNull() ?: 0.0 }
            SortType.BY_CHANGE -> sortedByDescending { it.change.toDoubleOrNull() ?: Double.MIN_VALUE }
            SortType.BY_TRADE_VOLUME -> sortedByDescending { it.tradeVolume.replace(",", "").toLongOrNull() ?: 0L }
        }
}

sealed class UiState {
    object Loading : UiState()
    data class Success(val items: List<StockUiModel>, val sortType: SortType) : UiState()
    data class Error(val message: String) : UiState()
}

enum class SortType(val label: String) {
    BY_CODE("股票代號"),
    BY_CLOSING_PRICE("收盤價"),
    BY_CHANGE("漲跌價差"),
    BY_TRADE_VOLUME("成交股數")
}
