# SmartSpend – Personal Finance & Expense Analytics System

SmartSpend is a modern, privacy-first **Android personal finance and expense analytics application** built with **Kotlin, Jetpack Compose, Material Design 3, Room Database, and DataStore Preferences**.

## 1. Project Objectives & Problem Statement

### Problem Statement
Individuals and students often struggle to maintain visibility over their daily cashflow, recurring bills, category-wise budgets, and long-term savings targets across fragmented payment methods (UPI, cards, cash, bank transfers). Manual spreadsheets are tedious and lack automated alerts or visual insights.

### Objectives
- Provide a unified, offline-first personal finance workspace with persistent local storage.
- Automatically calculate total net balance, monthly income, monthly expenses, savings rate, and daily spend averages in real time.
- Visualize financial patterns with interactive charts (monthly spending, income vs. expense, category breakdown, weekly expense trends, and savings curves).
- Enforce spending discipline via overall and category-wise monthly budgets with 80% warnings and 100%+ overspending alerts.
- Enable goal-based savings tracking, full monthly ledger history, and one-tap CSV export.

## 2. Core Features (7 Complete Screens)

1. **Dashboard**: Hero Net Balance card, 4 KPI cards, Smart Spending Insights computed strictly from real data, active budget warning banners, Monthly Expense chart, Income vs Expense graph, Category Breakdown donut chart, Monthly Financial Overview, and Recent Transactions.
2. **Transactions**: Fast Add Income / Add Expense modal with full form validation (title required, amount > 0, valid date, duplicate detection), Edit & Delete, live search, filters (type, category, date range), and sorting (date / amount).
3. **Analytics**: Five interactive custom Compose Canvas charts backed by Room queries—Monthly Spending Bar Chart, Income vs. Expense Comparison, Category-Wise Donut Chart, Weekly Expense Analysis, and Savings Trend Area Chart.
4. **Budget Planner**: Configurable overall monthly budget and category-wise limits with animated progress bars, remaining balance, Near-Limit (≥80%) warnings, and Overspending (≥100%) alerts.
5. **Savings Goals**: Create/edit/delete financial goals with target amount, saved amount, target date, completion %, and quick **Add Money** contributions.
6. **Transaction History**: Chronological transaction ledger grouped by month with monthly Income / Expense / Net summaries, search & filters, and zero-permission **Export CSV** (Storage Access Framework) & **Share CSV**.
7. **Settings**: User profile editor, multi-currency switcher (INR ₹ default, USD, EUR, GBP, JPY), 3 live themes (Deep Navy Fintech, Midnight OLED, Crisp Daylight), Financial Data Overview, and confirmed sample/all data clearing.

## 3. Architecture & Technology Stack

- **UI Framework**: Jetpack Compose + Material Design 3 (Adaptive sidebar drawer + bottom bar)
- **Architecture**: MVVM (`SmartSpendViewModel` + `StateFlow` + Repository Pattern)
- **Local Persistence**: Room SQLite (`TransactionEntity`, `BudgetEntity`, `SavingsGoalEntity`) + Jetpack DataStore Preferences
- **Navigation**: Jetpack Navigation Compose across all 7 destinations
- **Typography**: Space Grotesk, Plus Jakarta Sans, and JetBrains Mono bundled locally

## 4. How to Run

1. Open the project in Android Studio (or run in AI Studio's Streaming Android Emulator).
2. Sync Gradle and run the `:app` configuration on an Android emulator or physical device (API 24+).
3. On first launch, SmartSpend seeds clearly labeled **INR Sample Data** (including Monthly Salary ₹35,000, Freelance ₹5,000, Food ₹2,500, Shopping ₹3,000, Transport ₹1,500, Entertainment ₹1,000, and Bills ₹2,000). You can remove sample records anytime from the Dashboard banner or **Settings → Clear Sample**.

## 5. Recommended Report Screenshots

1. Dashboard hero balance card, KPI cards, and Smart Spending Insights.
2. Add Transaction bottom sheet demonstrating form validation and category chips.
3. Analytics screen showing the 5 interactive Canvas charts.
4. Budget Planner highlighting a Near-Limit / Overspending alert banner and progress bars.
5. Savings Goals screen with progress visualization and Add Money dialog.
6. Transaction History monthly summary view and CSV Export action.
7. Settings screen displaying Currency selection and Theme switching.

## 6. Viva Questions & Answers

1. **Q: How does SmartSpend persist financial data without a backend server?**  
   **A:** It uses Android's Room SQLite database for structured entities (transactions, budgets, savings goals) and Jetpack DataStore for user profile, currency, and theme preferences.
2. **Q: How do Dashboard totals and charts update automatically when a transaction is added or deleted?**  
   **A:** Room DAOs return reactive Kotlin `Flow<List<...>>` streams. `SmartSpendViewModel` combines those streams through `FinanceAnalyticsEngine` into a `StateFlow<SmartSpendUiState>`, causing Compose screens to recompose immediately on any database write.
3. **Q: How are Smart Spending Insights calculated without fabricating data?**  
   **A:** `FinanceAnalyticsEngine` compares real current-month category totals against previous-month category totals (for example, ₹2,500 vs ₹2,000 on Food = +25%), checks budget utilization ratios, and calculates actual savings rate. If fewer than 2 transactions exist, no synthetic insights are shown.
4. **Q: How does CSV export work securely on modern Android without broad storage permissions?**  
   **A:** It uses the Android Storage Access Framework (`ActivityResultContracts.CreateDocument("text/csv")`), letting the user pick the save destination with zero runtime storage permissions.
5. **Q: How does the app validate user inputs?**  
   **A:** Forms validate non-empty titles, numeric amounts strictly greater than zero, valid non-future transaction dates, non-negative initial goal savings, valid email format, and duplicate transaction detection before committing to Room.
