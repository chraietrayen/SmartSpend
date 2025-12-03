package com.smartspend.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartspend.app.data.model.SmartTip
import com.smartspend.app.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Smart Tips Screen
 * Displays AI-generated spending advice
 */
class TipsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    
    // UI State
    private val _uiState = MutableStateFlow(TipsUiState())
    val uiState: StateFlow<TipsUiState> = _uiState.asStateFlow()
    
    // Smart tips
    private val _smartTips = MutableStateFlow<List<SmartTip>>(emptyList())
    val smartTips: StateFlow<List<SmartTip>> = _smartTips.asStateFlow()
    
    // Category breakdown
    private val _categoryBreakdown = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categoryBreakdown: StateFlow<Map<String, Double>> = _categoryBreakdown.asStateFlow()
    
    init {
        loadTips()
    }
    
    fun loadTips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // Generate smart tips
                val tips = repository.generateSmartTips()
                _smartTips.value = tips
                
                // Get category breakdown
                val breakdown = repository.getCategoryBreakdown()
                _categoryBreakdown.value = breakdown
                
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
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class TipsUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Factory for creating TipsViewModel with repository dependency
 */
class TipsViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TipsViewModel::class.java)) {
            return TipsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
