# SmartSpend - Intelligent Personal Spending Assistant 💰🤖

<div align="center">

![SmartSpend Banner](https://img.shields.io/badge/Android-SmartSpend-4CAF50?style=for-the-badge&logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-7F52FF?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Latest-4285F4?style=for-the-badge&logo=jetpackcompose)
![Room Database](https://img.shields.io/badge/Room-2.6.1-FFA000?style=for-the-badge)

**A simple, intelligent spending tracker that gives you AI-powered financial advice**

</div>

---

## 📱 About The Project

**SmartSpend** is an Android mobile application that helps users track their daily expenses and provides intelligent spending advice using AI-powered logic. Built with modern Android development practices, it demonstrates clean architecture, MVVM pattern, and beautiful Material 3 UI with Jetpack Compose.

### ✨ Key Features

- **🤖 AI-Powered Tips**: Get smart, personalized spending advice based on your habits
  - Daily spending comparisons
  - Weekly budget recommendations
  - Category-specific suggestions
  - Positive reinforcement for good behavior

- **📊 Visual Analytics**: 
  - Weekly spending chart
  - Category breakdown with percentages
  - Real-time spending summaries

- **💾 Local Storage**: 
  - All data stored securely using Room Database
  - Fast, offline-first architecture

- **🎨 Modern UI**: 
  - Clean, intuitive interface built with Jetpack Compose
  - Material 3 design language
  - Smooth animations and transitions

- **📈 Spending Insights**:
  - Today vs Yesterday comparison
  - Weekly and monthly totals
  - Top spending categories
  - Daily average calculations

---

## 🏗️ Project Structure

```
SmartSpend/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/smartspend/app/
│   │       │   ├── data/
│   │       │   │   ├── local/
│   │       │   │   │   ├── ExpenseDao.kt          # Database operations
│   │       │   │   │   └── SmartSpendDatabase.kt  # Room database
│   │       │   │   ├── model/
│   │       │   │   │   ├── Expense.kt             # Expense entity
│   │       │   │   │   ├── SmartTip.kt            # Smart tip model
│   │       │   │   │   └── SpendingSummary.kt     # Summary data
│   │       │   │   └── repository/
│   │       │   │       └── ExpenseRepository.kt   # Data layer + AI Logic
│   │       │   │
│   │       │   ├── ui/
│   │       │   │   ├── navigation/
│   │       │   │   │   ├── Screen.kt              # Navigation routes
│   │       │   │   │   └── AppNavigation.kt       # Nav graph
│   │       │   │   ├── screens/
│   │       │   │   │   ├── HomeScreen.kt          # Main dashboard
│   │       │   │   │   ├── AddExpenseScreen.kt    # Add expense form
│   │       │   │   │   └── TipsScreen.kt          # AI tips display
│   │       │   │   ├── theme/
│   │       │   │   │   ├── Color.kt               # App colors
│   │       │   │   │   ├── Theme.kt               # Material theme
│   │       │   │   │   └── Type.kt                # Typography
│   │       │   │   └── viewmodel/
│   │       │   │       ├── HomeViewModel.kt       # Home logic
│   │       │   │       ├── AddExpenseViewModel.kt # Add expense logic
│   │       │   │       └── TipsViewModel.kt       # Tips logic
│   │       │   │
│   │       │   ├── MainActivity.kt                # Entry point
│   │       │   └── SmartSpendApplication.kt       # App initialization
│   │       │
│   │       ├── res/
│   │       │   ├── values/
│   │       │   │   ├── strings.xml
│   │       │   │   ├── colors.xml
│   │       │   │   ├── themes.xml
│   │       │   │   └── dimens.xml
│   │       │   └── xml/
│   │       │       ├── backup_rules.xml
│   │       │       └── data_extraction_rules.xml
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   ├── build.gradle.kts                           # App-level build config
│   └── proguard-rules.pro
│
├── build.gradle.kts                               # Project-level build config
├── settings.gradle.kts                            # Gradle settings
├── gradle.properties                              # Project properties
└── README.md                                      # This file
```

---

## 🧠 AI Logic Explained

The "intelligence" in SmartSpend comes from **rule-based AI logic** (not machine learning). Here's how it works:

### 📊 Smart Tip Generation Rules

1. **Daily Comparison**:
   - If spending today > yesterday by 20%+ → ⚠️ Warning
   - If spending today < yesterday by 20%+ → ✅ Success message
   - Otherwise → 📊 Stable spending info

2. **Weekly Budget Analysis**:
   - Compares weekly total against monthly average
   - Suggests budget limits if spending is high

3. **Category Monitoring**:
   - Identifies top spending category
   - Warns if category exceeds 40% of weekly spending
   - Suggests alternatives

4. **Daily Average Tracking**:
   - Calculates 30-day average
   - Alerts if today's spending exceeds 1.5× average
   - Praises spending below average

5. **Trend Analysis**:
   - Projects monthly spending based on current rate
   - Provides overview and recommendations

6. **Behavioral Reinforcement**:
   - Positive feedback for good habits
   - Welcome messages for new users
   - Reminders to track regularly

**All logic is in**: `ExpenseRepository.kt` → `generateSmartTips()` function

---

## 🏛️ Architecture: MVVM Pattern

```
┌─────────────────────────────────────────────────────┐
│                    UI Layer                         │
│  (Jetpack Compose Screens)                         │
│  - HomeScreen, AddExpenseScreen, TipsScreen         │
└───────────────────┬─────────────────────────────────┘
                    │ observes StateFlow
                    ▼
┌─────────────────────────────────────────────────────┐
│                ViewModel Layer                      │
│  - HomeViewModel, AddExpenseViewModel, TipsViewModel│
│  - Manages UI state & business logic               │
└───────────────────┬─────────────────────────────────┘
                    │ calls
                    ▼
┌─────────────────────────────────────────────────────┐
│              Repository Layer                       │
│  - ExpenseRepository                                │
│  - AI Logic for smart tips                          │
│  - Data aggregation & analysis                      │
└───────────────────┬─────────────────────────────────┘
                    │ accesses
                    ▼
┌─────────────────────────────────────────────────────┐
│              Data Layer (Room)                      │
│  - SmartSpendDatabase                               │
│  - ExpenseDao (CRUD operations)                     │
│  - Expense Entity                                   │
└─────────────────────────────────────────────────────┘
```

### Benefits of MVVM:
- ✅ **Separation of Concerns**: UI, logic, and data are independent
- ✅ **Testability**: Each layer can be tested separately
- ✅ **Maintainability**: Easy to modify without breaking other parts
- ✅ **Scalability**: Simple to add new features

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Kotlin** | 1.9.20 | Programming language |
| **Jetpack Compose** | Latest | Modern UI toolkit |
| **Material 3** | Latest | Design system |
| **Room Database** | 2.6.1 | Local data storage |
| **Navigation Compose** | 2.7.6 | Screen navigation |
| **ViewModel** | 2.6.2 | MVVM architecture |
| **Kotlin Coroutines** | Latest | Async operations |
| **StateFlow** | Latest | Reactive state management |

---

## 📥 Installation & Setup

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK** 17 or higher
- **Android SDK** with API 24+ (Android 7.0)
- **Gradle** 8.2+

### Step-by-Step Instructions

#### 1️⃣ Open the Project

1. Launch **Android Studio**
2. Click **File** → **Open**
3. Navigate to `app_mobile` folder
4. Click **OK**

#### 2️⃣ Sync Dependencies

Android Studio will automatically prompt you to sync Gradle. If not:

1. Click **File** → **Sync Project with Gradle Files**
2. Wait for dependencies to download (may take a few minutes)

#### 3️⃣ Configure Android SDK

1. Go to **File** → **Project Structure** → **SDK Location**
2. Ensure Android SDK path is set correctly
3. Install **Android 14 (API 34)** if not already installed

#### 4️⃣ Build the Project

1. Click **Build** → **Make Project** (or press `Ctrl+F9`)
2. Wait for the build to complete successfully
3. Check for any errors in the **Build** tab

#### 5️⃣ Run the App

**Option A: Using Emulator**
1. Click **Device Manager** (phone icon in toolbar)
2. Create a new virtual device or select existing one
3. Recommended: **Pixel 6** with **Android 14**
4. Click **Run** button (green triangle) or press `Shift+F10`

**Option B: Using Physical Device**
1. Enable **Developer Options** on your Android device
2. Enable **USB Debugging**
3. Connect device via USB
4. Select your device from the device dropdown
5. Click **Run**

#### 6️⃣ First Launch

On first launch, the app will:
- Create the Room database
- Show welcome screen with no expenses
- Display a welcome smart tip

---

## 🎮 How to Use the App

### Adding an Expense

1. Tap the **+ (FAB)** button on the home screen
2. Enter the **amount** (e.g., 45.50)
3. Select a **category** from the dropdown
4. Add an optional **description**
5. Tap **Add Expense**

### Viewing Smart Tips

1. Tap **"Smart Tips Available"** card on home screen
2. Or tap the **View Tips →** button in Weekly Overview
3. Browse AI-generated advice
4. See category breakdown with percentages

### Deleting an Expense

1. Find the expense in the **Recent Expenses** list
2. Tap the **🗑️ delete icon**
3. Confirm deletion

### Refreshing Data

- Tap the **refresh icon** (↻) in the top-right corner
- App auto-refreshes when you return to home screen

---

## 🧪 Testing the AI Logic

To see the AI in action:

### Day 1: Add Initial Expenses
```
1. Add $50 - Food & Dining
2. Add $30 - Transportation
3. Check tips → Should show welcome message
```

### Day 2: High Spending
```
1. Add $100 - Shopping (much higher than yesterday)
2. Check tips → Should show ⚠️ Warning about increased spending
```

### Day 3: Better Spending
```
1. Add $20 - Food & Dining (lower than previous days)
2. Check tips → Should show ✅ Success message
```

### Day 4-7: Category Analysis
```
1. Keep adding expenses in same category (e.g., Food)
2. After a few days, check tips
3. Should see 📈 Category alert about Food taking high %
```

---

## 🎨 UI Screenshots Description

### Home Screen
- **Top**: App bar with "SmartSpend" title and refresh button
- **Card 1**: Today's spending in large green text
- **Card 2**: Weekly overview with simple bar chart
- **Card 3**: "Smart Tips Available" - tap to view
- **List**: Recent 5 expenses with delete option
- **FAB**: Green + button to add expense

### Add Expense Screen
- **Form fields**: Amount, Category dropdown, Description
- **Validation**: Shows errors if amount is invalid
- **Button**: Green "Add Expense" button
- **Tip card**: Reminder to track regularly

### Tips Screen
- **Header**: AI robot icon with "AI-Powered Insights"
- **Card 1**: Category breakdown with progress bars
- **Cards**: Multiple smart tip cards with icons
- **Colors**: Warning (red), Success (green), Info (blue)

---

## 📊 Example Smart Tips You'll See

| Icon | Type | Example Message |
|------|------|-----------------|
| ⚠️ | Warning | "You spent 25% more today than yesterday (75.00 vs 60.00). Try to limit unnecessary expenses!" |
| ✅ | Success | "Excellent! You spent 30% less today than yesterday. Keep up the good work!" |
| 💰 | Suggestion | "Your weekly spending (350.00) is above average. Consider setting a weekly budget of 300.00 to stay on track." |
| 📈 | Category Alert | "Food & Dining takes up 45% of your weekly spending. Try finding cheaper alternatives or reducing frequency." |
| 🎯 | Daily Tip | "Today's spending (120.00) is much higher than your daily average (75.00). Tomorrow, try to keep it under control!" |
| 🌟 | Positive | "You're spending below your daily average today! This is great financial discipline. Keep it up!" |

---

## 🔧 Troubleshooting

### Build Errors

**Problem**: "Unresolved reference: Room"
- **Solution**: Click **File** → **Invalidate Caches** → **Invalidate and Restart**

**Problem**: Gradle sync fails
- **Solution**: Update Gradle wrapper: `./gradlew wrapper --gradle-version 8.2`

**Problem**: Kotlin version mismatch
- **Solution**: Check `build.gradle.kts` has Kotlin 1.9.20

### Runtime Errors

**Problem**: App crashes on launch
- **Solution**: Check Logcat for stack trace. Likely Room database issue.
- **Fix**: Uninstall app and reinstall (clears database)

**Problem**: "Cannot access database on main thread"
- **Solution**: Already handled with coroutines. Update code if modified.

**Problem**: Tips not updating
- **Solution**: Tap refresh button or add more expenses

---

## 🚀 Future Enhancements

- 🔐 User authentication with Firebase
- ☁️ Cloud backup and sync
- 📅 Budget planning by month
- 🔔 Spending limit notifications
- 📈 Advanced charts with MPAndroidChart
- 🌍 Multi-currency support
- 🎨 Customizable themes
- 🤖 Integration with actual ML models
- 📱 Widget for quick expense entry
- 📄 Export to CSV/PDF

---

## 📝 University Project Notes

### Why This Project is Great for University

✅ **Demonstrates Modern Android Development**:
- Latest Jetpack Compose (industry standard)
- MVVM architecture (best practice)
- Room Database (professional-grade storage)

✅ **Shows "Intelligent" Behavior**:
- Rule-based AI logic (no complex ML needed)
- Clear decision-making algorithms
- Personalized user experience

✅ **Clean Code & Documentation**:
- Well-structured packages
- Commented code
- Professional README

✅ **Complete & Functional**:
- All features working
- No placeholder code
- Production-ready UI

### Presentation Tips

1. **Start with the problem**: "People struggle to track spending"
2. **Show the solution**: "SmartSpend uses AI to give advice"
3. **Demo the AI**: Add expenses and show tips changing
4. **Explain architecture**: Show MVVM diagram
5. **Highlight code**: Point to `generateSmartTips()` function

---

## 👨‍💻 Developer Information

**Project**: SmartSpend - Intelligent Personal Spending Assistant  
**Type**: Android Mobile Application  
**Language**: Kotlin  
**Framework**: Jetpack Compose  
**Architecture**: MVVM  
**Database**: Room (SQLite)  
**Min SDK**: 24 (Android 7.0)  
**Target SDK**: 34 (Android 14)  

---

## 📄 License

This project is created for educational purposes.

---

## 🙏 Acknowledgments

- **Jetpack Compose** - Google's modern UI toolkit
- **Material Design 3** - Design system
- **Room Database** - SQLite abstraction
- **Kotlin Coroutines** - Async programming

---

## 📞 Support

If you encounter any issues:
1. Check the **Troubleshooting** section
2. Review the **Logcat** in Android Studio
3. Rebuild the project
4. Clean build: **Build** → **Clean Project** → **Rebuild Project**

---

<div align="center">

### 🎉 Good luck with your project! 🎉

**Made with ❤️ using Kotlin & Jetpack Compose**

</div>
