package com.smartspend.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartspend.app.data.model.Expense
import com.smartspend.app.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Add Expense Screen
 * Handles expense creation and validation
 */
class AddExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    
    // UI State
    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()
    
    fun updateAmount(amount: String) {
        _uiState.value = _uiState.value.copy(
            amount = amount,
            amountError = null
        )
    }
    
    fun updateCategory(category: String) {
        _uiState.value = _uiState.value.copy(
            category = category,
            categoryError = null
        )
    }
    
    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(
            description = description
        )
    }
    
    fun addExpense(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (!validateInput()) {
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val amount = _uiState.value.amount.toDoubleOrNull() ?: 0.0
                val expense = Expense(
                    amount = amount,
                    category = _uiState.value.category,
                    description = _uiState.value.description
                )
                
                repository.insertExpense(expense)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
                
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    private fun validateInput(): Boolean {
        var isValid = true
        
        val amount = _uiState.value.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.value = _uiState.value.copy(
                amountError = "Please enter a valid amount"
            )
            isValid = false
        }
        
        if (_uiState.value.category.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                categoryError = "Please select a category"
            )
            isValid = false
        }
        
        return isValid
    }
    
    fun resetForm() {
        _uiState.value = AddExpenseUiState()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class AddExpenseUiState(
    val amount: String = "",
    val category: String = "",
    val description: String = "",
    val amountError: String? = null,
    val categoryError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

/**
 * Factory for creating AddExpenseViewModel with repository dependency
 */
class AddExpenseViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddExpenseViewModel::class.java)) {
            return AddExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
