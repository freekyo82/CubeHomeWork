package com.example.cubehomework.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class StockUiModel(
    val code: String,
    val name: String,
    val openingPrice: String,
    val highestPrice: String,
    val lowestPrice: String,
    val closingPrice: String,
    val change: String,
    val tradeVolume: String,
    val tradeValue: String,
    val transaction: String,
    val monthlyAveragePrice: String,
    val peRatio: String,
    val dividendYield: String,
    val pbRatio: String
) : Parcelable
