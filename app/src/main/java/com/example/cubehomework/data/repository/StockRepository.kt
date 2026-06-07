package com.example.cubehomework.data.repository

import com.example.cubehomework.data.remote.TwseApiService
import com.example.cubehomework.domain.model.StockUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class StockRepository @Inject constructor(
    private val apiService: TwseApiService
) {

    suspend fun getStocks(): List<StockUiModel> = coroutineScope {
        val bwibbuDeferred = async { apiService.getBwibbuAll() }
        val dayAvgDeferred = async { apiService.getStockDayAvgAll() }
        val dayDeferred = async { apiService.getStockDayAll() }

        val bwibbuMap = bwibbuDeferred.await().associateBy { it.code }
        val dayAvgMap = dayAvgDeferred.await().associateBy { it.code }
        val dayList = dayDeferred.await()

        dayList.mapNotNull { day ->
            val avg = dayAvgMap[day.code] ?: return@mapNotNull null
            val bwibbu = bwibbuMap[day.code]
            StockUiModel(
                code = day.code,
                name = day.name,
                openingPrice = day.openingPrice,
                highestPrice = day.highestPrice,
                lowestPrice = day.lowestPrice,
                closingPrice = day.closingPrice,
                change = day.change,
                tradeVolume = day.tradeVolume,
                tradeValue = day.tradeValue,
                transaction = day.transaction,
                monthlyAveragePrice = avg.monthlyAveragePrice,
                peRatio = bwibbu?.peRatio ?: "--",
                dividendYield = bwibbu?.dividendYield ?: "--",
                pbRatio = bwibbu?.pbRatio ?: "--"
            )
        }
    }
}
