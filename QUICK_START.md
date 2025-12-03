# Quick Start Guide - SmartSpend

## ⚡ Fast Setup (5 Minutes)

### Step 1: Open in Android Studio
1. Launch Android Studio
2. File → Open → Select `app_mobile` folder
3. Wait for Gradle sync (automatic)

### Step 2: Run the App
1. Click green **Run** button (▶️)
2. Select emulator or connected device
3. Wait for build to complete

### Step 3: Test the App
1. App opens to home screen
2. Tap **+** button to add expense
3. Enter amount: `50`, select category: `Food & Dining`
4. Tap **Add Expense**
5. View the expense on home screen
6. Tap **Smart Tips Available** to see AI advice

**Done! 🎉**

---

## 🎯 Common Commands

### Build Project
```
Build → Make Project (Ctrl+F9)
```

### Clean Build
```
Build → Clean Project
Build → Rebuild Project
```

### View Logcat (for debugging)
```
View → Tool Windows → Logcat
```

### Access Device File Explorer (see database)
```
View → Tool Windows → Device File Explorer
Navigate to: data/data/com.smartspend.app/databases/
```

---

## 📱 Emulator Setup

### Create New Emulator
1. Tools → Device Manager
2. Create Device
3. Select: **Pixel 6**
4. System Image: **Android 14 (API 34)**
5. Finish

### Recommended Emulator Settings
- RAM: 2048 MB
- Internal Storage: 2048 MB
- SD Card: 512 MB

---

## 🐛 Quick Fixes

### Gradle Sync Failed
```
File → Invalidate Caches → Invalidate and Restart
```

### Build Error
```
Build → Clean Project
Build → Rebuild Project
```

### App Crash on Launch
```
1. View Logcat
2. Uninstall app from device
3. Rebuild and run again
```

### Database Issues
```
1. Uninstall app
2. Clean project
3. Rebuild and run
```

---

## 📚 Documentation Files

- `README.md` - Full project documentation
- `ARCHITECTURE.md` - Architecture details
- `AI_LOGIC.md` - AI rules explanation
- `QUICK_START.md` - This file

---

## 🎓 For Presentation

### Key Files to Show
1. `ExpenseRepository.kt` - AI Logic (Line 150+)
2. `HomeScreen.kt` - UI Design
3. `Expense.kt` - Data Model
4. `SmartSpendDatabase.kt` - Room Setup

### Demo Flow
1. Show empty home screen
2. Add 2-3 expenses
3. Show smart tips appearing
4. Add high expense → Show warning tip
5. Explain the AI rule that triggered

---

## 💡 Tips

- Use **Ctrl+Click** to navigate to code definitions
- Use **Ctrl+F12** to see class structure
- Use **Alt+7** to open Structure panel
- Use **Shift+Shift** for global search

---

## ✅ Checklist Before Presenting

- [ ] Project builds without errors
- [ ] App runs on emulator
- [ ] Can add expenses
- [ ] Tips screen shows AI advice
- [ ] Understand AI logic (Rule 1-8)
- [ ] Can explain MVVM architecture
- [ ] Know where database is stored
- [ ] Prepared to show code structure

**Good luck! 🚀**
