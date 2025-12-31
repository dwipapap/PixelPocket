# PIXELPOCKET - SCREENS

**Overview:** Feature-specific UI screens organized by domain, containing Composables and Hilt ViewModels.

## STRUCTURE

```
screens/
├── budget/         # BudgetScreen
├── character/      # CharacterScreen, CustomizationScreen
├── dashboard/      # DashboardScreen (Home)
├── finance/        # FinanceScreen (List), AddTransactionScreen
├── habits/         # HabitsScreen, AddHabitScreen
├── settings/       # SettingsScreen
├── statistics/     # StatisticsScreen
└── wishlist/       # WishlistScreen, AddWishlistScreen, WishlistDetailScreen
```

## WHERE TO LOOK

| Feature | Directory/File | Description |
|---------|----------------|-------------|
| **Home/Summary** | `dashboard/DashboardScreen.kt` | Main entry point, summary cards |
| **Transactions** | `finance/` | List view and Add form |
| **Habits** | `habits/` | Habit tracker and creation form |
| **Avatar** | `character/` | Main avatar view and customization |
| **Goals** | `wishlist/` | Savings goals, details, and deposit logic |
| **Analysis** | `statistics/` | Charts and graphs |
| **Config** | `settings/` | App preferences, theme, data management |

## CONVENTIONS

### Screen Pattern
Standard signature decouples UI from Navigation Controller:
```kotlin
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(), // DI Injection
    onNavigateDetail: (Long) -> Unit,              // Navigation Callback
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    // ...
}
```

### Navigation
- **Callbacks Only:** Screens never accept `NavController` directly.
- **Type Safety:** IDs passed as primitive arguments in callbacks.

### Feature Organization
- **Multi-screen:** Complex features (Wishlist, Character) group related screens in one folder.
- **Forms:** `Add*Screen.kt` files are separate from list screens but co-located.

## REFACTORING NEEDED

**Files exceeding 500 lines (Violating SRP):**
1. `SettingsScreen.kt` (719) - Needs splitting into sub-component files.
2. `CustomizationScreen.kt` (539) - Extract tab content.
3. `HabitsScreen.kt` (531) - Extract list items and filters.
4. `CharacterScreen.kt` (525) - Extract status displays.
5. `AddHabitScreen.kt` (493) - Approaching limit; extract form sections.
