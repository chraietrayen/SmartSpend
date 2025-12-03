package com.smartspend.app.data.model

/**
 * Summary of spending statistics
 */
data class SpendingSummary(
    val todayTotal: Double,
    val yesterdayTotal: Double,
    val weekTotal: Double,
    val monthTotal: Double,
    val dailyAverage: Double,
    val topCategory: String,
    val totalExpenses: Int
)
