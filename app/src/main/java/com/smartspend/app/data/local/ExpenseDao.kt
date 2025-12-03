package com.smartspend.app.data.local

import androidx.room.*
import com.smartspend.app.data.model.Expense
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Expense operations
 */
@Dao
interface ExpenseDao {
    
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>
    
    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): Expense?
    
    @Query("SELECT * FROM expenses WHERE timestamp >= :startDate AND timestamp <= :endDate ORDER BY timestamp DESC")
    fun getExpensesByDateRange(startDate: String, endDate: String): Flow<List<Expense>>
    
    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY timestamp DESC")
    fun getExpensesByCategory(category: String): Flow<List<Expense>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long
    
    @Update
    suspend fun updateExpense(expense: Expense)
    
    @Delete
    suspend fun deleteExpense(expense: Expense)
    
    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
    
    @Query("SELECT SUM(amount) FROM expenses WHERE timestamp >= :startDate AND timestamp <= :endDate")
    suspend fun getTotalSpendingByDateRange(startDate: String, endDate: String): Double?
    
    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE timestamp >= :startDate AND timestamp <= :endDate GROUP BY category ORDER BY total DESC LIMIT 1")
    suspend fun getTopCategoryByDateRange(startDate: String, endDate: String): CategoryTotal?
    
    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getExpenseCount(): Int
}

data class CategoryTotal(
    val category: String,
    val total: Double
)
