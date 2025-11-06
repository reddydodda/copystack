# Budget Tracker App 💰

An Android application for tracking your daily budget with intelligent voice-based expense logging and automated budget monitoring.

## Features

### 🎤 Voice-Based Expense Logging
Simply tap the microphone button and speak naturally:
- "Coffee 5 dollars"
- "Lunch 20 bucks at restaurant"
- "Taxi ride 15"
- "Spent 30 on groceries"

The app automatically extracts:
- **Amount**: Detects numbers with decimal points
- **Category**: Intelligently categorizes based on keywords (Food, Transport, Shopping, etc.)
- **Description**: Creates a meaningful description from your speech

### 📊 Real-Time Budget Tracking
- **Daily Budget**: Track your spending against daily limits
- **Weekly Budget**: Monitor weekly spending patterns
- **Monthly Budget**: Keep an eye on monthly expenses
- Visual progress bars show spending percentage
- Color-coded indicators warn when approaching limits

### 🔔 Automated Notifications
- Automatic budget checks every 6 hours
- Notifications when you reach 80% of your budget
- Alerts when budget limits are exceeded
- Smart battery management

### 📱 Modern UI/UX
- Material Design 3 components
- Clean, intuitive interface
- Real-time updates
- Responsive layouts

## Technical Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **Async Operations**: Kotlin Coroutines
- **Background Tasks**: WorkManager
- **UI Components**: Material Design Components
- **Voice Recognition**: Android Speech Recognizer

## Project Structure

```
BudgetTrackerApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/budgettracker/
│   │   │   ├── data/              # Data models and database
│   │   │   │   ├── Expense.kt
│   │   │   │   ├── Budget.kt
│   │   │   │   ├── ExpenseDao.kt
│   │   │   │   ├── BudgetDao.kt
│   │   │   │   └── BudgetDatabase.kt
│   │   │   ├── repository/        # Repository layer
│   │   │   │   └── BudgetRepository.kt
│   │   │   ├── viewmodel/         # ViewModels
│   │   │   │   └── BudgetViewModel.kt
│   │   │   ├── adapter/           # RecyclerView adapters
│   │   │   │   └── ExpenseAdapter.kt
│   │   │   ├── worker/            # Background workers
│   │   │   │   └── BudgetCheckWorker.kt
│   │   │   ├── utils/             # Utility classes
│   │   │   │   └── VoiceInputParser.kt
│   │   │   ├── MainActivity.kt
│   │   │   └── BudgetTrackerApplication.kt
│   │   ├── res/
│   │   │   ├── layout/            # UI layouts
│   │   │   ├── values/            # Resources
│   │   │   └── menu/              # Menu resources
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Installation

### Prerequisites
- Android Studio (latest version recommended)
- Android SDK (API 24 or higher)
- JDK 17

### Steps
1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd copystack/BudgetTrackerApp
   ```

2. Open the project in Android Studio

3. Sync Gradle files:
   - Click "File" → "Sync Project with Gradle Files"

4. Build and run:
   - Connect an Android device or start an emulator
   - Click the "Run" button or press Shift+F10

## Usage

### Setting Your Budget
1. Tap the settings icon in the toolbar
2. Enter your daily, weekly, and monthly budget limits
3. Tap "Save"

### Adding Expenses via Voice
1. Tap the microphone floating action button
2. Grant microphone permission when prompted
3. Speak your expense naturally:
   - Include the amount
   - Optionally mention the category
   - Add a description
4. The app will automatically parse and save the expense

### Voice Input Examples
- ✅ "Coffee 5 dollars" → $5.00 in Coffee category
- ✅ "Lunch twenty bucks food" → $20.00 in Food category
- ✅ "Taxi 15" → $15.00 in Transport category
- ✅ "Spent 50 on shopping" → $50.00 in Shopping category
- ✅ "Groceries thirty dollars" → $30.00 in Groceries category

### Supported Categories
The app automatically categorizes expenses based on keywords:
- **Food**: food, lunch, dinner, breakfast, meal, restaurant
- **Transport**: transport, taxi, uber, bus, train, gas, fuel
- **Shopping**: shopping, clothes, shop, store
- **Entertainment**: entertainment, movie, game, cinema
- **Groceries**: grocery, groceries, supermarket
- **Utilities**: utility, utilities, bill, electric, water, internet
- **Health**: health, doctor, medicine, pharmacy, medical
- **Coffee**: coffee, cafe, starbucks
- **Other**: Default category if no keywords match

### Viewing Expenses
- All expenses are displayed in chronological order
- Each expense shows:
  - Description
  - Category
  - Date and time (formatted as "Today", "Yesterday", or date)
  - Amount

### Budget Monitoring
The app automatically:
- Calculates daily, weekly, and monthly spending
- Updates progress bars in real-time
- Sends notifications at 80% and 100% of budget limits
- Runs background checks every 6 hours

## Permissions

The app requires the following permissions:
- **RECORD_AUDIO**: For voice input functionality
- **POST_NOTIFICATIONS**: For budget alerts (Android 13+)
- **SCHEDULE_EXACT_ALARM**: For precise budget monitoring

## Database Schema

### Expenses Table
- `id`: Primary key (auto-generated)
- `amount`: Expense amount (Double)
- `category`: Category name (String)
- `description`: Expense description (String)
- `date`: Timestamp (Long)
- `isRecurring`: Whether expense recurs (Boolean)
- `recurringType`: Type of recurrence (Enum)

### Budget Table
- `id`: Primary key (always 1)
- `dailyLimit`: Daily spending limit
- `weeklyLimit`: Weekly spending limit
- `monthlyLimit`: Monthly spending limit
- `currency`: Currency code (default: USD)
- `notificationsEnabled`: Enable/disable notifications
- `warningThreshold`: Percentage for warnings (default: 0.8)

## Future Enhancements

Potential features for future versions:
- [ ] Export expenses to CSV/PDF
- [ ] Expense charts and analytics
- [ ] Multiple currency support
- [ ] Recurring expense automation
- [ ] Category customization
- [ ] Cloud backup and sync
- [ ] Expense editing and deletion
- [ ] Dark mode support
- [ ] Widget for home screen
- [ ] Biometric authentication

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues.

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Support

For issues, questions, or suggestions, please open an issue on the GitHub repository.

---

Built with ❤️ using Kotlin and Android Jetpack
