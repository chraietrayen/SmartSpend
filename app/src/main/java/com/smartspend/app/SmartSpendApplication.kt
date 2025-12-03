package com.smartspend.app

import android.app.Application
import com.smartspend.app.data.local.SmartSpendDatabase
import com.smartspend.app.data.repository.ExpenseRepository

/**
 * Application class for SmartSpend
 * Initializes database and repository
 */
class SmartSpendApplication : Application() {
    
    // Lazy initialization of database
    val database by lazy { SmartSpendDatabase.getDatabase(this) }
    
    // Lazy initialization of repository
    val repository by lazy { ExpenseRepository(database.expenseDao()) }
}
