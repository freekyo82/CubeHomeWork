package com.example.cubehomework.ui.list

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.cubehomework.databinding.ItemStockBinding
import com.example.cubehomework.domain.model.StockUiModel

class StockAdapter(
    private val onItemClick: (StockUiModel) -> Unit
) : ListAdapter<StockUiModel, StockAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemStockBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(stock: StockUiModel) {
            binding.tvCode.text = stock.code
            binding.tvName.text = stock.name
            binding.tvOpeningPrice.text = stock.openingPrice
            binding.tvHighestPrice.text = stock.highestPrice
            binding.tvLowestPrice.text = stock.lowestPrice
            binding.tvMonthlyAvgPrice.text = stock.monthlyAveragePrice
            binding.tvTransaction.text = stock.transaction
            binding.tvTradeVolume.text = stock.tradeVolume
            binding.tvTradeValue.text = stock.tradeValue

            applyClosingPriceColor(stock)
            applyChangeColor(stock)

            binding.root.setOnClickListener { onItemClick(stock) }
        }

        private fun applyClosingPriceColor(stock: StockUiModel) {
            val closing = stock.closingPrice.replace(",", "").toDoubleOrNull() ?: 0.0
            val monthly = stock.monthlyAveragePrice.replace(",", "").toDoubleOrNull() ?: 0.0
            binding.tvClosingPrice.text = stock.closingPrice
            binding.tvClosingPrice.setTextColor(
                when {
                    closing > monthly -> Color.RED
                    closing < monthly -> Color.parseColor("#4CAF50")
                    else -> Color.BLACK
                }
            )
        }

        private fun applyChangeColor(stock: StockUiModel) {
            val change = stock.change.replace(",", "").toDoubleOrNull()
            binding.tvChange.text = stock.change
            binding.tvChange.setTextColor(
                when {
                    change != null && change > 0 -> Color.RED
                    change != null && change < 0 -> Color.parseColor("#4CAF50")
                    else -> Color.BLACK
                }
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<StockUiModel>() {
        override fun areItemsTheSame(oldItem: StockUiModel, newItem: StockUiModel) =
            oldItem.code == newItem.code

        override fun areContentsTheSame(oldItem: StockUiModel, newItem: StockUiModel) =
            oldItem == newItem
    }
}
