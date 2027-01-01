# PocketTrack

PocketTrack is a personal expense tracker for university students, built as a native Android app in **Java** for the Mobile Application Development (MAD) course.

**Student:** Muhammad Saad Khan (individual project), Software Engineering, Pak-Austria Fachhochschule (AF-IAST)

## Download

Installable APK (debug build, Android 7.0 or newer): [PocketTrack v1.0 release](https://github.com/saadkhan532235/PocketTrack-andriod/releases/tag/v1.0)

## Final feature list

| Feature | Description |
|---|---|
| Local database | All data is stored in SQLite (`SQLiteOpenHelper`). Data stays after the app is closed and reopened. No dummy data. |
| Add expense | Amount, category, date (date picker) and optional note. |
| View | Dashboard (budget, spent, remaining, recent 3), full History list, expense detail screen. |
| Edit | Change any field of an existing expense. |
| Delete | Delete from the detail screen, with a confirmation dialog. |
| Validation | Amount required, whole number from 1 to 10,000,000; date cannot be in the future; note max 100 characters; budget required and 1 to 10,000,000. Errors are shown under the field. |
| Search / filter | History: search by note or category, filter by category, filter by date (All time, This month, Last 7 days). Newest first. |
| Statistics | Total spending and per-category percentage bars, for This month or All time. |
| Budget | Monthly budget with progress and remaining amount, calculated from real expenses. |
| Daily reminder | Local notification every day at 8 PM. Asks for notification permission on Android 13+. If permission is denied or notifications are blocked, the switch goes back OFF with a message and the app does not crash. The reminder is scheduled again after the phone restarts. |
| Empty states | Clear messages on Dashboard, History and Statistics when there is no data. |

## Testing

- **Unit tests** (JUnit, run on the computer, no emulator needed) in `app/src/test`: validation rules (`ExpenseValidatorTest`), date helpers (`DateUtilTest`) and categories (`CategoriesTest`). Run in Android Studio: right-click the test folder, then **Run Tests**, or in a terminal: `./gradlew testDebugUnitTest`.
- **Manual tests** on the Android Emulator (add, edit, delete, validation, search, restart, denied notification permission). Results are in the PDF report.

## Database schema

Table `expenses`:

| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER | Primary key, auto increment |
| `amount` | INTEGER | NOT NULL, `CHECK (amount > 0)` |
| `category` | TEXT | NOT NULL (Food, Transport, Printing, Study supplies, Other) |
| `note` | TEXT | Optional |
| `date` | TEXT | NOT NULL, stored as `yyyy-MM-dd` so dates sort and compare correctly |

An index on `date` speeds up the month and date filters. Budget and the reminder switch are stored in SharedPreferences.

## Project structure

```
app/src/main/java/com/example/pockettrack/
  DatabaseHelper.java       SQLite layer (create table, insert, update, delete, query, totals)
  ExpenseValidator.java     Validation rules (plain Java, unit-tested)
  AppSettings.java          Budget and reminder switch (SharedPreferences)
  Categories.java, DateUtil.java, Transaction.java, UiHelper.java
  MainActivity.java         Bottom navigation host
  DashboardFragment, HistoryFragment, StatisticsFragment, BudgetFragment   The four tabs
  AddExpenseActivity.java   Add and edit screen
  DetailActivity.java       Detail screen, edit and delete
  ReminderHelper, ReminderReceiver, BootReceiver   Notification reminder
app/src/test/java/com/example/pockettrack/   Unit tests
```

The database code is separate from the UI: screens only call methods of `DatabaseHelper`.

## Setup (run from source)

1. Install Android Studio.
2. Clone: `git clone https://github.com/saadkhan532235/PocketTrack-andriod.git`
3. Open the folder in Android Studio and wait for Gradle sync to finish.
4. Create an emulator (for example Medium Phone, API 37) or connect a phone with USB debugging.
5. Press **Run**.

Minimum Android version is 7.0 (API 24). To build an APK yourself: **Build, Generate App Bundles or APKs, Generate APKs**. The file is created in `app/build/outputs/apk/debug/`.

## Known limitations

- The reminder time is fixed at 8 PM and alarms are inexact, so it may arrive a little later.
- The currency is always PKR; there is no currency choice.
- Expenses are sorted newest first; the sort order cannot be changed.
- The APK is a debug build, not signed for the Play Store.
- Performance was not tested with 1,000 or more records.
- Instructor approval for changing from Flutter (Assignment 1) to native Java was not received in writing.