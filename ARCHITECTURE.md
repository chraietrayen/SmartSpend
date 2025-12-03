# SmartSpend - Project Architecture Documentation

## Overview

SmartSpend follows the **MVVM (Model-View-ViewModel)** architectural pattern with Clean Architecture principles. This document explains the architecture in detail.

---

## Architecture Layers

### 1. **Data Layer** 📦

Located in: `com.smartspend.app.data`

#### Components:

**a) Models** (`data/model/`)
- `Expense.kt`: Entity representing a single expense record
- `SmartTip.kt`: Model for AI-generated tips
- `SpendingSummary.kt`: Aggregated spending statistics

**b) Local Database** (`data/local/`)
- `SmartSpendDatabase.kt`: Room database singleton
- `ExpenseDao.kt`: Data Access Object with database queries

**c) Repository** (`data/repository/`)
- `ExpenseRepository.kt`: Single source of truth for data
  - Manages all database operations
  - Contains AI logic for generating smart tips
  - Aggregates data for summaries and analytics

#### Responsibilities:
- ✅ Data persistence (Room)
- ✅ Data retrieval and transformation
- ✅ Business logic for AI tips
- ✅ Exposing Flow for reactive updates

---

### 2. **Domain Layer** 🧠

In this simplified architecture, domain logic resides in the Repository.

#### Key Functions:
- `generateSmartTips()`: AI rule-based tip generation
- `getSpendingSummary()`: Calculates spending statistics
- `getWeeklyExpensesData()`: Prepares chart data
- `getCategoryBreakdown()`: Category-wise analysis

---

### 3. **Presentation Layer** 🎨

Located in: `com.smartspend.app.ui`

#### ViewModels (`ui/viewmodel/`)

**HomeViewModel**
- Manages home screen state
- Fetches expenses, summary, and weekly data
- Handles expense deletion
- Provides smart tips preview

**AddExpenseViewModel**
- Manages add expense form state
- Validates user input
- Handles expense creation
- Provides form feedback

**TipsViewModel**
- Manages tips screen state
- Fetches all smart tips
- Provides category breakdown

#### Screens (`ui/screens/`)

**HomeScreen**
- Main dashboard with spending overview
- Recent expenses list
- Quick access to tips
- FAB for adding expenses

**AddExpenseScreen**
- Form for entering expense details
- Category dropdown
- Input validation
- Success/error feedback

**TipsScreen**
- Displays all AI-generated tips
- Category breakdown visualization
- Color-coded tip cards

#### Theme (`ui/theme/`)
- `Color.kt`: App color palette
- `Theme.kt`: Material 3 theme configuration
- `Type.kt`: Typography definitions

#### Navigation (`ui/navigation/`)
- `Screen.kt`: Navigation route definitions
- `AppNavigation.kt`: Compose navigation graph

---

## Data Flow

### Reading Data (Expenses List)

```
┌─────────────────┐
│  HomeScreen     │
│  (Composable)   │
└────────┬────────┘
         │ observes StateFlow
         ▼
┌─────────────────┐
│  HomeViewModel  │
└────────┬────────┘
         │ collects Flow
         ▼
┌─────────────────┐
│ ExpenseRepo     │
└────────┬────────┘
         │ queries
         ▼
┌─────────────────┐
│  ExpenseDao     │
└────────┬────────┘
         │ SQL query
         ▼
┌─────────────────┐
│  Room Database  │
└─────────────────┘
```

### Writing Data (Add Expense)

```
┌─────────────────┐
│ AddExpenseScreen│ ← User taps "Add Expense"
└────────┬────────┘
         │ calls addExpense()
         ▼
┌─────────────────┐
│ AddExpenseVM    │ ← Validates input
└────────┬────────┘
         │ calls insertExpense()
         ▼
┌─────────────────┐
│ ExpenseRepo     │
└────────┬────────┘
         │ inserts
         ▼
┌─────────────────┐
│  ExpenseDao     │
└────────┬────────┘
         │ SQL insert
         ▼
┌─────────────────┐
│  Room Database  │ → Flow emits update
└─────────────────┘    ↓
                       HomeScreen auto-updates
```

---

## AI Logic Architecture

### Smart Tip Generation Flow

```
User adds expense → Database updated → Flow emits
                                         ↓
                     HomeViewModel calls loadData()
                                         ↓
                   Repository.generateSmartTips()
                                         ↓
                        ┌────────────────────────────┐
                        │  AI Rule Engine            │
                        │  (8 intelligent rules)     │
                        └────────────────────────────┘
                                         ↓
                          ┌──────────────┴──────────────┐
                          ▼                             ▼
                    Analyze spending            Apply rules
                    - Compare today/yesterday   - Rule 1: Daily comparison
                    - Calculate weekly total    - Rule 2: Weekly budget
                    - Find top category         - Rule 3: Category analysis
                    - Compute daily average     - Rule 4: Daily average
                                                - Rule 5: Positive feedback
                                                - Rule 6: No spending
                                                - Rule 7: First user
                                                - Rule 8: Monthly trend
                                         ↓
                            Generate List<SmartTip>
                                         ↓
                              StateFlow emits tips
                                         ↓
                               UI displays tips
```

### Rule Priority

1. **High Priority**: Daily comparison (immediate feedback)
2. **Medium Priority**: Weekly/category analysis
3. **Low Priority**: General encouragement

---

## Dependency Injection

### Manual DI Implementation

SmartSpend uses manual dependency injection:

```kotlin
SmartSpendApplication
    ↓
creates Database
    ↓
creates Repository (with DAO)
    ↓
MainActivity gets Repository
    ↓
ViewModelFactory gets Repository
    ↓
ViewModel created with Repository
```

**Why not Hilt/Dagger?**
- Simpler for small projects
- Easier to understand
- Less boilerplate
- Suitable for university projects

---

## State Management

### StateFlow vs LiveData

SmartSpend uses **StateFlow** (recommended for Compose):

**Advantages:**
- ✅ Better Compose integration
- ✅ Built on Kotlin Coroutines
- ✅ Type-safe
- ✅ Can be collected in Composables
- ✅ Supports lifecycle-aware collection

**Example:**
```kotlin
// In ViewModel
private val _uiState = MutableStateFlow(HomeUiState())
val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

// In Composable
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```

---

## Database Schema

### Expense Table

```sql
CREATE TABLE expenses (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    amount REAL NOT NULL,
    category TEXT NOT NULL,
    description TEXT NOT NULL,
    timestamp TEXT NOT NULL
);

-- Indexes
CREATE INDEX index_expenses_timestamp ON expenses(timestamp);
CREATE INDEX index_expenses_category ON expenses(category);
```

### Queries Used

1. **Get All Expenses**: `SELECT * FROM expenses ORDER BY timestamp DESC`
2. **Date Range**: `SELECT * WHERE timestamp >= ? AND timestamp <= ?`
3. **Category Filter**: `SELECT * WHERE category = ?`
4. **Sum by Date**: `SELECT SUM(amount) WHERE timestamp >= ? AND <= ?`
5. **Top Category**: `SELECT category, SUM(amount) GROUP BY category ORDER BY total DESC LIMIT 1`

---

## Navigation Architecture

### Compose Navigation Graph

```
┌──────────────┐
│  MainActivity│
└──────┬───────┘
       │ creates NavController
       ▼
┌──────────────┐
│ AppNavigation│ ← Navigation Host
└──────┬───────┘
       │
       ├─────► HomeScreen (start destination)
       │          ├─→ Add Expense button → AddExpenseScreen
       │          └─→ View Tips button → TipsScreen
       │
       ├─────► AddExpenseScreen
       │          └─→ Back/Success → HomeScreen
       │
       └─────► TipsScreen
                  └─→ Back button → HomeScreen
```

### Navigation Actions

```kotlin
// Navigate forward
navController.navigate(Screen.AddExpense.route)

// Navigate back
navController.popBackStack()

// Navigate with result handling
LaunchedEffect(uiState.isSuccess) {
    if (uiState.isSuccess) {
        navController.popBackStack()
    }
}
```

---

## Error Handling

### Strategy

1. **Try-Catch in ViewModels**
   - Wrap repository calls
   - Update UI state with error message

2. **Form Validation**
   - Validate before database operations
   - Show field-specific errors

3. **Null Safety**
   - Use Kotlin null safety
   - Elvis operator for defaults

**Example:**
```kotlin
try {
    val summary = repository.getSpendingSummary()
    _spendingSummary.value = summary
    _uiState.value = _uiState.value.copy(isLoading = false)
} catch (e: Exception) {
    _uiState.value = _uiState.value.copy(
        isLoading = false,
        error = e.message
    )
}
```

---

## Performance Considerations

### Optimizations

1. **Flow for Reactive Updates**
   - Database changes automatically propagate to UI
   - No manual refresh needed

2. **StateFlow with WhileSubscribed**
   - Stops collecting when app is backgrounded
   - Saves resources

3. **Lazy Loading**
   - Show only 5 recent expenses on home
   - Load more on demand

4. **Coroutines for Background Work**
   - All database operations on IO dispatcher
   - UI remains responsive

5. **Room Database Optimization**
   - Proper indexes on timestamp and category
   - Efficient queries with date ranges

---

## Testing Strategy

### Unit Tests

**Repository Tests:**
- Test AI rule logic
- Test data aggregation
- Mock DAO responses

**ViewModel Tests:**
- Test state updates
- Test user input handling
- Mock repository

### UI Tests

**Compose Tests:**
- Test navigation flow
- Test form validation
- Test button clicks

---

## Security Considerations

1. **No Network Calls**: All data local, no API keys needed
2. **Input Validation**: Prevent invalid data entry
3. **SQL Injection**: Room prevents with parameterized queries
4. **Data Privacy**: No data leaves device

---

## Scalability

### How to Extend

**Add New Tip Rule:**
```kotlin
// In ExpenseRepository.generateSmartTips()
// Add Rule 9: Weekend spending
if (isWeekend() && summary.todayTotal > weekdayAverage * 1.5) {
    tips.add(SmartTip(
        title = "Weekend Alert",
        message = "Weekend spending is higher than usual",
        type = TipType.INFO
    ))
}
```

**Add New Screen:**
1. Create Composable in `ui/screens/`
2. Create ViewModel in `ui/viewmodel/`
3. Add route in `Screen.kt`
4. Add composable in `AppNavigation.kt`

**Add New Database Entity:**
1. Create entity class
2. Add to Room database `@Database` annotation
3. Create DAO interface
4. Update repository

---

## Conclusion

SmartSpend's architecture is:
- ✅ **Clean**: Separated concerns
- ✅ **Testable**: Each layer independent
- ✅ **Maintainable**: Easy to modify
- ✅ **Scalable**: Simple to extend
- ✅ **Modern**: Uses latest Android best practices

Perfect for university projects and demonstrating professional Android development skills! 🚀
