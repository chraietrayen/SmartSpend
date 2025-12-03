package com.smartspend.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartspend.app.data.model.Expense
import com.smartspend.app.data.model.SmartTip
import com.smartspend.app.data.model.SpendingSummary
import com.smartspend.app.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home Screen
 * Manages UI state and business logic for the main dashboard
 */
class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    
    // UI State
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    // Recent expenses
    val recentExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .map { it.take(5) } // Show only 5 most recent
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // Spending summary
    private val _spendingSummary = MutableStateFlow<SpendingSummary?>(null)
    val spendingSummary: StateFlow<SpendingSummary?> = _spendingSummary.asStateFlow()
    
    // Smart tips
    private val _smartTips = MutableStateFlow<List<SmartTip>>(emptyList())
    val smartTips: StateFlow<List<SmartTip>> = _smartTips.asStateFlow()
    
    // Weekly data for chart
    private val _weeklyData = MutableStateFlow<Map<String, Double>>(emptyMap())
    val weeklyData: StateFlow<Map<String, Double>> = _weeklyData.asStateFlow()
    
    init {
        loadData()
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // Load spending summary
                val summary = repository.getSpendingSummary()
                _spendingSummary.value = summary
                
                // Generate smart tips
                val tips = repository.generateSmartTips()
                _smartTips.value = tips
                
                // Load weekly data
                val weekly = repository.getWeeklyExpensesData()
                _weeklyData.value = weekly
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(expense)
                loadData() // Refresh data after deletion
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Factory for creating HomeViewModel with repository dependency
 */
class HomeViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
