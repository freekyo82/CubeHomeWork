package com.example.cubehomework.ui.detail

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.cubehomework.databinding.FragmentStockDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StockDetailFragment : Fragment() {

    private var _binding: FragmentStockDetailBinding? = null
    private val binding get() = _binding!!

    private val args: StockDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val stock = args.stock
        (requireActivity() as AppCompatActivity).supportActionBar?.title = stock.name

        with(binding) {
            tvCode.text = stock.code
            tvName.text = stock.name
            tvPeRatio.text = stock.peRatio
            tvDividendYield.text = "${stock.dividendYield}%"
            tvPbRatio.text = stock.pbRatio

            tvOpeningPrice.text = stock.openingPrice
            tvHighestPrice.text = stock.highestPrice
            tvLowestPrice.text = stock.lowestPrice
            tvMonthlyAvgPrice.text = stock.monthlyAveragePrice
            tvTradeVolume.text = stock.tradeVolume
            tvTradeValue.text = stock.tradeValue
            tvTransaction.text = stock.transaction

            val closing = stock.closingPrice.replace(",", "").toDoubleOrNull() ?: 0.0
            val monthly = stock.monthlyAveragePrice.replace(",", "").toDoubleOrNull() ?: 0.0
            tvClosingPrice.text = stock.closingPrice
            tvClosingPrice.setTextColor(
                when {
                    closing > monthly -> Color.RED
                    closing < monthly -> Color.parseColor("#4CAF50")
                    else -> Color.BLACK
                }
            )

            val change = stock.change.replace(",", "").toDoubleOrNull()
            tvChange.text = stock.change
            tvChange.setTextColor(
                when {
                    change != null && change > 0 -> Color.RED
                    change != null && change < 0 -> Color.parseColor("#4CAF50")
                    else -> Color.BLACK
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
