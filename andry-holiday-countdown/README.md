# Holiday Countdown Engine

| | |
|---|---|
| **Owner** | Andry |
| **Module** | `:andry-holiday-countdown` |
| **Data source** | Public Holidays API |
| **Entry point** | `HolidayCountdownMain()` in `HolidayCountdownMain.kt` |

**Goal:** Fetch all national public holidays for the year, filter out past ones, find the closest upcoming holiday, and calculate the exact days remaining.

## Rules

1. Only edit files inside `andry-holiday-countdown/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `HolidayCountdownMain.kt` / `HolidayCountdownMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## Structure

```
andry-holiday-countdown/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/holidaycountdown/
        ├── HolidayCountdownMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── HolidayCountdownRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── HolidayCountdownScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── HolidayCountdownUiState.kt
            └── HolidayCountdownViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → HolidayCountdownMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
