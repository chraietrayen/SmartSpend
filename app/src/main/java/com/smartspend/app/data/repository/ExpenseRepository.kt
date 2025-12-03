package com.smartspend.app.data.repository

import com.smartspend.app.data.local.ExpenseDao
import com.smartspend.app.data.model.Expense
import com.smartspend.app.data.model.SmartTip
import com.smartspend.app.data.model.SpendingSummary
import com.smartspend.app.data.model.TipType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Repository for managing expenses and generating smart spending tips
 * Implements the AI logic for analyzing spending patterns
 */
class ExpenseRepository(private val expenseDao: ExpenseDao) {
    
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    
    suspend fun insertExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense)
    }
    
    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }
    
    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }
    
    suspend fun getExpenseById(id: Long): Expense? {
        return expenseDao.getExpenseById(id)
    }
    
    fun getExpensesByCategory(category: String): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategory(category)
    }
    
    /**
     * Get spending summary statistics
     */
    suspend fun getSpendingSummary(): SpendingSummary {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val weekAgo = today.minusDays(7)
        val monthAgo = today.minusDays(30)
        
        val todayStart = today.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val todayEnd = today.atTime(23, 59, 59).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        val yesterdayStart = yesterday.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val yesterdayEnd = yesterday.atTime(23, 59, 59).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        val weekStart = weekAgo.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val monthStart = monthAgo.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        val todayTotal = expenseDao.getTotalSpendingByDateRange(todayStart, todayEnd) ?: 0.0
        val yesterdayTotal = expenseDao.getTotalSpendingByDateRange(yesterdayStart, yesterdayEnd) ?: 0.0
        val weekTotal = expenseDao.getTotalSpendingByDateRange(weekStart, todayEnd) ?: 0.0
        val monthTotal = expenseDao.getTotalSpendingByDateRange(monthStart, todayEnd) ?: 0.0
        
        val topCategory = expenseDao.getTopCategoryByDateRange(weekStart, todayEnd)?.category ?: "None"
        val totalExpenses = expenseDao.getExpenseCount()
        
        val dailyAverage = if (totalExpenses > 0) monthTotal / 30.0 else 0.0
        
        return SpendingSummary(
            todayTotal = todayTotal,
            yesterdayTotal = yesterdayTotal,
            weekTotal = weekTotal,
            monthTotal = monthTotal,
            dailyAverage = dailyAverage,
            topCategory = topCategory,
            totalExpenses = totalExpenses
        )
    }
    
    /**
     * AI Logic: Generate smart tips based on spending patterns
     * This is the intelligent behavior of the app
     */
    suspend fun generateSmartTips(): List<SmartTip> {
        val tips = mutableListOf<SmartTip>()
        val summary = getSpendingSummary()
        
        // Rule 1: Compare today vs yesterday
        if (summary.todayTotal > 0 && summary.yesterdayTotal > 0) {
            val percentageChange = ((summary.todayTotal - summary.yesterdayTotal) / summary.yesterdayTotal) * 100
            
            when {
                percentageChange > 20 -> {
                    tips.add(
                        SmartTip(
                            title = "⚠️ High Spending Alert",
                            message = "You spent ${String.format("%.1f", percentageChange)}% more today than yesterday (${String.format("%.2f", summary.todayTotal)} vs ${String.format("%.2f", summary.yesterdayTotal)}). Try to limit unnecessary expenses!",
                            type = TipType.WARNING,
                            icon = "⚠️"
                        )
                    )
                }
                percentageChange < -20 -> {
                    tips.add(
                        SmartTip(
                            title = "✅ Great Progress!",
                            message = "Excellent! You spent ${String.format("%.1f", abs(percentageChange))}% less today than yesterday. Keep up the good work!",
                            type = TipType.SUCCESS,
                            icon = "✅"
                        )
                    )
                }
                else -> {
                    tips.add(
                        SmartTip(
                            title = "📊 Stable Spending",
                            message = "Your spending today is similar to yesterday. Maintaining consistency is good!",
                            type = TipType.INFO,
                            icon = "📊"
                        )
                    )
                }
            }
        }
        
        // Rule 2: Weekly spending analysis
        if (summary.weekTotal > 0) {
            val weeklyAverage = summary.weekTotal / 7.0
            val weeklyBudgetSuggestion = summary.monthTotal / 4.0
            
            if (summary.weekTotal > weeklyBudgetSuggestion && weeklyBudgetSuggestion > 0) {
                tips.add(
                    SmartTip(
                        title = "💰 Budget Reminder",
                        message = "Your weekly spending (${String.format("%.2f", summary.weekTotal)}) is above average. Consider setting a weekly budget of ${String.format("%.2f", weeklyBudgetSuggestion)} to stay on track.",
                        type = TipType.SUGGESTION,
                        icon = "💰"
                    )
                )
            }
        }
        
        // Rule 3: Category-based advice
        if (summary.topCategory != "None") {
            val categoryExpenses = getExpensesByCategory(summary.topCategory).first()
            val categoryTotal = categoryExpenses.sumOf { it.amount }
            val categoryPercentage = (categoryTotal / summary.weekTotal) * 100
            
            if (categoryPercentage > 40) {
                tips.add(
                    SmartTip(
                        title = "📈 Category Alert: ${summary.topCategory}",
                        message = "${summary.topCategory} takes up ${String.format("%.0f", categoryPercentage)}% of your weekly spending. Try finding cheaper alternatives or reducing frequency.",
                        type = TipType.WARNING,
                        icon = "📈"
                    )
                )
            }
        }
        
        // Rule 4: Daily average comparison
        if (summary.dailyAverage > 0 && summary.todayTotal > summary.dailyAverage * 1.5) {
            tips.add(
                SmartTip(
                    title = "🎯 Daily Budget Tip",
                    message = "Today's spending (${String.format("%.2f", summary.todayTotal)}) is much higher than your daily average (${String.format("%.2f", summary.dailyAverage)}). Tomorrow, try to keep it under control!",
                    type = TipType.SUGGESTION,
                    icon = "🎯"
                )
            )
        }
        
        // Rule 5: Positive reinforcement
        if (summary.todayTotal < summary.dailyAverage && summary.dailyAverage > 0) {
            tips.add(
                SmartTip(
                    title = "🌟 Smart Saver!",
                    message = "You're spending below your daily average today! This is great financial discipline. Keep it up!",
                    type = TipType.SUCCESS,
                    icon = "🌟"
                )
            )
        }
        
        // Rule 6: No spending today
        if (summary.todayTotal == 0.0 && summary.totalExpenses > 0) {
            tips.add(
                SmartTip(
                    title = "💚 Perfect Day",
                    message = "No expenses recorded today! Either you're being super careful with money, or don't forget to log your expenses.",
                    type = TipType.SUCCESS,
                    icon = "💚"
                )
            )
        }
        
        // Rule 7: First time user welcome
        if (summary.totalExpenses == 0) {
            tips.add(
                SmartTip(
                    title = "👋 Welcome to SmartSpend!",
                    message = "Start by adding your daily expenses. The more you track, the smarter our advice becomes!",
                    type = TipType.INFO,
                    icon = "👋"
                )
            )
        }
        
        // Rule 8: Spending trend over the month
        if (summary.monthTotal > 0) {
            val estimatedMonthlySpending = summary.dailyAverage * 30
            if (estimatedMonthlySpending > 10000) { // Adjust threshold as needed
                tips.add(
                    SmartTip(
                        title = "📉 Monthly Overview",
                        message = "At this rate, your monthly spending will be around ${String.format("%.2f", estimatedMonthlySpending)}. Consider reviewing your biggest expenses.",
                        type = TipType.INFO,
                        icon = "📉"
                    )
                )
            }
        }
        
        return tips.ifEmpty {
            listOf(
                SmartTip(
                    title = "💡 Keep Tracking",
                    message = "Track your expenses regularly to get personalized tips and insights!",
                    type = TipType.INFO,
                    icon = "💡"
                )
            )
        }
    }
    
    /**
     * Get expenses for the last 7 days for chart visualization
     */
    suspend fun getWeeklyExpensesData(): Map<String, Double> {
        val weeklyData = mutableMapOf<String, Double>()
        val today = LocalDate.now()
        
        for (i in 6 downTo 0) {
            val date = today.minusDays(i.toLong())
            val dayStart = date.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            val dayEnd = date.atTime(23, 59, 59).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            
            val dayTotal = expenseDao.getTotalSpendingByDateRange(dayStart, dayEnd) ?: 0.0
            weeklyData[date.dayOfWeek.name.substring(0, 3)] = dayTotal
        }
        
        return weeklyData
    }
    
    /**
     * Get category breakdown for pie chart or similar visualization
     */
    suspend fun getCategoryBreakdown(): Map<String, Double> {
        val weekAgo = LocalDate.now().minusDays(7)
        val today = LocalDate.now()
        val weekStart = weekAgo.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val todayEnd = today.atTime(23, 59, 59).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        val expenses = expenseDao.getExpensesByDateRange(weekStart, todayEnd).first()
        
        return expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .filter { it.value > 0 }
    }
}
