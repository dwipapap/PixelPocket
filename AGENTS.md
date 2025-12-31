# PIXELPOCKET - ANDROID KNOWLEDGE BASE

**Generated:** 2025-12-31 18:08 WIB  
**Mode:** Update (existing enhanced with discovery findings)  
**Project:** Gamified personal finance Android app

---

## OVERVIEW

Track expenses/income, build saving habits, customize pixel-art characters, earn XP/coins. Clean architecture with Jetpack Compose Material 3.

**Stack:** Kotlin 2.0, Compose, Hilt DI, Room, Coroutines/Flow, Navigation Compose, YCharts, WorkManager

---

## STRUCTURE

```
PixelPocket/
├── app/src/main/java/com/pixelpocket/app/
│   ├── core/           # Infrastructure (DB, DI, nav, utils, workers, notifications)
│   ├── data/           # *RepositoryImpl (7 files)
│   ├── domain/         # Models (8), Repository interfaces (7), UseCases (5)
│   └── presentation/   # Screens (8 features, 24 files), Components, Theme
├── gradle/             # Wrapper + libs.versions.toml
├── build.gradle.kts    # Root + app module configs
└── gradle.properties   # Kotlin style=official, JVM 17, SDK 35/31
```

**Non-standard:** `core/` consolidates infrastructure (typical Android splits database/di/navigation across layers). NavGraph mixes Scaffold UI with routing logic.

---

## WHERE TO LOOK

| Task | Location | Notes |
|------|----------|-------|
| Add transaction/habit/wishlist | `presentation/screens/{feature}/Add*Screen.kt` | Form screens with ViewModels |
| Modify DB schema | `core/database/entity/*.kt` + bump `DATABASE_VERSION` | Room migrations required |
| Change navigation | `core/navigation/NavGraph.kt` + `Screen.kt` | Type-safe sealed class routes |
| Adjust XP/rewards | `core/util/XpCalculator.kt` + `Constants.kt` | Exponential growth formula |
| Currency formatting | `core/util/CurrencyUtils.kt` | IDR (Rupiah) only |
| Reusable UI components | `presentation/components/common/Pixel*.kt` | Button/Card/TextField/DatePicker |
| Gamification popups | `presentation/components/gamification/*.kt` | Achievement/LevelUp/Reward animations |
| Build/test/deploy | See **COMMANDS** below | No tests exist yet (deps configured) |

---

## CONVENTIONS

### Naming (Enforced)
| Type | Pattern | Example |
|------|---------|---------|
| Repository | `*Repository` / `*RepositoryImpl` | `TransactionRepository` |
| ViewModel | `*ViewModel` | `DashboardViewModel` |
| Screen | `*Screen` | `FinanceScreen` |
| Entity | `*Entity` | `TransactionEntity` |
| DAO | `*Dao` | `TransactionDao` |
| UI State | `*UiState` | `DashboardUiState` |

### Code Style
- **Kotlin:** `official` style (gradle.properties)
- **JVM:** Java 17 (sourceCompatibility, targetSdk)
- **SDK:** compileSdk=35, minSdk=31, targetSdk=35
- **Imports Order:** Android/AndroidX → Third-party → `com.pixelpocket.app.*` → stdlib

### Architecture Patterns
```kotlin
// ViewModel: MutableStateFlow + immutable UiState
data class FeatureUiState(val isLoading: Boolean = true, ...)

@HiltViewModel
class FeatureViewModel @Inject constructor(...) : ViewModel() {
    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()
}

// Screen: hiltViewModel() + navigation callbacks
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(),
    onNavigate: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold { padding -> /* UI */ }
}

// Navigation: Type-safe routes
sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object EditItem : Screen("edit/{id}") {
        fun createRoute(id: Long) = "edit/$id"
    }
}

// Room Entity: Use Constants for strings
@Entity(tableName = "transactions", indices = [Index("date")])
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,  // Constants.TransactionType.INCOME or .EXPENSE
    ...
)

// Repository: Interface in domain/, Impl in data/
interface TransactionRepository {
    fun getAll(): Flow<List<Transaction>>  // Observe
    suspend fun add(t: Transaction): Long   // Mutate
}
```

### Constants Usage
**ALWAYS use `Constants` for DB strings:**
```kotlin
object Constants {
    object TransactionType { const val INCOME = "INCOME"; const val EXPENSE = "EXPENSE" }
    object Difficulty { const val EASY = "EASY"; const val MEDIUM = "MEDIUM"; const val HARD = "HARD" }
    object Priority { const val LOW = "LOW"; const val MEDIUM = "MEDIUM"; const val HIGH = "HIGH" }
}
```

---

## ANTI-PATTERNS (THIS PROJECT)

**Forbidden:**
- ❌ Hardcoding strings for DB enums (use `Constants`)
- ❌ Type suppression (`as any`, `@Suppress("UNCHECKED_CAST")` without justification)
- ❌ Directly coupling screens to NavController (use callbacks)
- ❌ Modifying DB schema without migration strategy
- ❌ Files >500 lines (see **REFACTORING NEEDED** below)

**Current Tech Debt:**
- `NavGraph.kt` mixes Scaffold UI + routing (violates separation of concerns)
- Theme hardcoded to dark mode (`darkColorScheme` only in `Theme.kt`)
- No tests exist (JUnit/Espresso configured but unused)

---

## UNIQUE STYLES

### Theme
- **Colors:** `MaterialTheme.colorScheme.*` or custom in `theme/Color.kt`
- **Typography:** `MaterialTheme.typography.*`
- **Shapes:** `MaterialTheme.shapes.*` (extraSmall=8dp, small=12dp, medium=16dp, large=24dp)
- **Pixel Components:** Retro-styled `Pixel*` composables with custom borders/shadows

### Gamification Integration
- XP earned from habits/transactions, exponential leveling (see `XpCalculator.kt`)
- Streak multipliers (consecutive days boost rewards)
- Achievements unlock at milestones
- Character customization unlocked with coins

### Currency
- **Hardcoded to IDR (Indonesian Rupiah)** in `CurrencyUtils.kt`
- Formats: `formatFull()`, `formatShort()`, `formatCompact()`

---

## REFACTORING NEEDED

**Large files violating SRP (>500 lines):**
1. `SettingsScreen.kt` (719) → Extract sections + dialogs
2. `CustomizationScreen.kt` (539) → Extract tabs + ItemGrid
3. `HabitsScreen.kt` (531) → Extract SwipeableHabitCard + filters
4. `CharacterCanvas.kt` (525) → Split rendering logic by character type
5. `CharacterScreen.kt` (525) → Extract stat sections
6. `AddHabitScreen.kt` (493) → Extract form selectors (icon/color/frequency)

**Recommendation:** Split into files <400 lines. See detailed analysis in exploration logs.

---

## COMMANDS

### Development
```bash
./gradlew assembleDebug       # Build debug APK
./gradlew installDebug        # Install on device/emulator
./gradlew clean assembleDebug # Clean rebuild
./gradlew lint                # Code quality checks
```

### Testing (No tests implemented yet)
```bash
./gradlew test                                  # Unit tests
./gradlew test --tests "com.pixelpocket.app.*"  # Specific test class
./gradlew connectedAndroidTest                  # Instrumented tests (requires device)
```

### Release
```bash
./gradlew assembleRelease  # Signed APK (requires pixelpocket-release.keystore)
```

**ProGuard:** Enabled for release builds. Rules preserve Room entities, Hilt, Kotlin Serialization.

---

## DEPENDENCIES

| Library | Purpose | Notes |
|---------|---------|-------|
| hilt-android | Dependency injection | `@HiltViewModel`, `@AndroidEntryPoint` |
| room-* | SQLite ORM | 10 entities, 8 DAOs, type converters |
| navigation-compose | Navigation | Type-safe sealed class routes |
| kotlinx-datetime | Date/time | Used in `DateUtils.kt` |
| coil-compose | Image loading | Async image composables |
| ycharts | Charts/graphs | Statistics screen |
| datastore-preferences | Key-value storage | User preferences |
| work-runtime-ktx | Background jobs | `HabitReminderWorker.kt` |

---

## GOTCHAS

1. **Database Migrations:** When modifying entities, bump `DATABASE_VERSION` in `PixelPocketDatabase.kt` and provide migration strategy. Missing migrations = app crash on upgrade.

2. **Constants String Values:** Room uses string columns for enums. ALWAYS reference `Constants` objects to avoid typos (`"INCOME"` vs `"Income"`).

3. **Navigation State Loss:** Scaffold in `NavGraph.kt` causes recreation on navigation. Extract to `MainActivity` for stable state.

4. **Currency Localization:** Hardcoded to IDR. Internationalization requires refactoring `CurrencyUtils.kt`.

5. **XP Calculation:** `XpCalculator.kt` uses exponential formula. Changing base/exponent affects ALL users' levels retroactively.

6. **Theme Switching:** Currently dark-only. Light theme requires `lightColorScheme` definition + DataStore toggle.

7. **Large Files:** Screens >500 lines are hard to maintain. Refactor before adding features.

8. **No Tests:** Test infrastructure exists but unused. Write tests before major refactors.

---

## NOTES

- **Not in Git:** Project lacks version control. Initialize git before production work.
- **Signing:** Release keystore (`pixelpocket-release.keystore`) required for Play Store uploads.
- **WorkManager:** `HabitReminderWorker.kt` configured but reminders may need verification.
- **Edge-to-Edge:** `MainActivity.kt` enables edge-to-edge display (handle insets properly).
