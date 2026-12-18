# PocketTrack

PocketTrack is a personal expense tracker for university students, built as a native Android app in **Java** for the Mobile Application Development (MAD) course.

**Student:** Muhammad Saad Khan (individual project), Software Engineering, Pak-Austria Fachhochschule (AF-IAST)

## Features

| Feature | Description |
|---|---|
| Local database | All data is stored in SQLite (`SQLiteOpenHelper`). Data stays after the app is closed and reopened. No dummy data. |
| Add expense | Amount, category, date (date picker) and optional note. |
| View | Dashboard (budget, spent, remaining, recent 3), full History list, expense detail screen. |
| Edit | Change any field of an existing expense. |
| Delete | Delete from the detail screen, with a confirmation dialog. |
| Validation | Amount required, must be a whole number from 1 to 10,000,000; date cannot be in the future; note max 100 characters; budget required and 1 to 10,000,000. Clear error messages are shown on the field. |
| Search / filter | History screen: search by note or category, filter by category, filter by date (All time, This month, Last 7 days). List is sorted newest first. |
| Statistics | Total spending and per-category percentage bars, for This month or All time, calculated from the database. |
| Budget | Monthly budget saved in SharedPreferences; progress and remaining amount calculated from real expenses. |
| Integration | **Local notification reminder** (daily at 8 PM). Asks for notification permission on Android 13+. If permission is denied or notifications are blocked, the switch goes back off with a message and the app does not crash. |

## Database schema

Table `expenses`:

| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER | Primary key, auto increment |
| `amount` | INTEGER | NOT NULL, `CHECK (amount > 0)` |
| `category` | TEXT | NOT NULL (Food, Transport, Printing, Study supplies, Other) |
| `note` | TEXT | Optional |
| `date` | TEXT | NOT NULL, stored as `yyyy-MM-dd` so dates sort and compare correctly |

An index on `date` speeds up the month and date filters.

## Project structure

```
app/src/main/java/com/example/pockettrack/
  DatabaseHelper.java    SQLite layer (create table, insert, update, delete, query, totals)
  AppSettings.java       Budget and reminder switch (SharedPreferences)
  Categories.java        Fixed list of categories
  DateUtil.java          Date helpers
  Transaction.java       Expense model
  UiHelper.java          Shared UI helpers (rows, icons, money format)
  MainActivity.java      Bottom navigation host
  DashboardFragment.java, HistoryFragment.java,
  StatisticsFragment.java, BudgetFragment.java      The four tabs
  AddExpenseActivity.java   Add and edit screen, with validation
  DetailActivity.java       Detail screen, edit and delete
  ReminderHelper.java, ReminderReceiver.java        Notification reminder
```

The database code is separate from the UI: screens only call methods of `DatabaseHelper`.

## Setup

1. Install Android Studio.
2. Clone the repository:
   `git clone https://github.com/saadkhan532235/PocketTrack-andriod.git`
3. Open the folder in Android Studio and wait for Gradle sync to finish.
4. Create an emulator (for example Medium Phone, API 37) or connect a phone.
5. Press **Run**.

Minimum requirements are those set in `app/build.gradle` (compileSdk and minSdk are defined there).

## Known limitations

- The daily reminder alarm is not restored after the phone restarts. Turn the switch off and on again to schedule it.
- Alarms are inexact, so the reminder may arrive a little after 8 PM.
- Expenses are sorted newest first; there is no option to change the sort order.
- Navigation approval: the course plan approved Flutter in Assignment 1; the project was built in native Java for Assignment 2 and 3.
