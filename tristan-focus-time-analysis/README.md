# Focus Time Analytics

| | |
|---|---|
| **Owner** | Tristan |
| **Module** | `:tristan-focus-time-analysis` |
| **Data source** | Local Room database (read-only) |
| **Entry point** | `FocusTimeAnalysisMain()` in `FocusTimeAnalysisMain.kt` |

**Goal:** Read a local dataset of focus sessions, calculate a 7-day moving average, and determine the user's "Most Productive Time of Day" (e.g. Morning vs. Night).

## Rules

1. Only edit files inside `tristan-focus-time-analysis/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `FocusTimeAnalysisMain.kt` / `FocusTimeAnalysisMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## Structure

```
tristan-focus-time-analysis/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/focustimeanalysis/
        ├── FocusTimeAnalysisMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── FocusTimeAnalysisRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── FocusTimeAnalysisScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── FocusTimeAnalysisUiState.kt
            └── FocusTimeAnalysisViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → FocusTimeAnalysisMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
