# PocketTrack

A personal expense tracker for university students (Mobile Application Development, Assignment 2: User Interface and Navigation).

**Student:** Muhammad Saad Khan (B24F1482SE054)
**University:** Pak-Austria Fachhochschule (pAF-IAST), Software Engineering

## Description
PocketTrack lets a student record daily expenses, review history and see spending by category. This assignment covers the user interface and navigation only. All data is hard-coded dummy data; nothing is stored yet (database work belongs to Assignment 3).

## Tech stack
Java, Android Studio, XML layouts, Material Components, Fragments and Activities.

## Screens built
1. Dashboard (summary, quick add button, recent transactions)
2. Add Expense (form with validation; also used as Edit Expense)
3. Transaction History (list, search, category filter, empty state)
4. Transaction Detail (full record, Edit, Delete with confirmation)
5. Statistics (monthly total and category breakdown)
6. Budget Settings (budget input, budget status, reminder toggle, currency)

Navigation: bottom navigation bar (Dashboard, History, Statistics, Budget). Add Expense and Detail open as separate screens with a back button.

## Reusable components
- `item_transaction.xml` and `UiHelper.createTransactionRow` (transaction card)
- `view_app_bar.xml` and `UiHelper.setupAppBar` (title bar with back button)
- `item_category_bar.xml` (category bar row)
- Styles `PTButton`, `PTButtonDanger`, `PTInput` in `themes.xml`

Colors, dimensions and text styles are defined centrally in `colors.xml`, `dimens.xml` and `themes.xml`.

## How to run
1. Install Android Studio and open this folder as a project.
2. Let Gradle sync finish.
3. Create or select an emulator (for example Medium Phone) or connect an Android phone.
4. Press Run.

## Limitations
Dummy data only. Saving, editing and deleting show a message but do not store anything. The Date filter and period selector are visual only and will be completed in Assignment 3.