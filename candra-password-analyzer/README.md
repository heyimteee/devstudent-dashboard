# Password Entropy Analyzer

| | |
|---|---|
| **Owner** | Candra |
| **Module** | `:candra-password-analyzer` |
| **Data source** | Local, in-memory processing (the password is NEVER saved) |
| **Entry point** | `PasswordAnalyzerMain()` in `PasswordAnalyzerMain.kt` |

**Goal:** Calculate the password's entropy bits, check character variety, estimate time-to-crack, and output a security score from 1 to 100.

## Rules

1. Only edit files inside `candra-password-analyzer/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `PasswordAnalyzerMain.kt` / `PasswordAnalyzerMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## Structure

```
candra-password-analyzer/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/passwordanalyzer/
        ├── PasswordAnalyzerMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── PasswordAnalyzerRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── PasswordAnalyzerScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── PasswordAnalyzerUiState.kt
            └── PasswordAnalyzerViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → PasswordAnalyzerMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
