# Repo Trend Analyzer

| | |
|---|---|
| **Owner** | Surya |
| **Module** | `:surya-github-trends` |
| **Data source** | GitHub REST API |
| **Entry point** | `GithubTrendsMain()` in `GithubTrendsMain.kt` |

**Goal:** Fetch today's trending repositories, group them by programming language, count them, and show a ranked "Top Languages Today" chart.

## Rules

1. Only edit files inside `surya-github-trends/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `GithubTrendsMain.kt` / `GithubTrendsMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## Structure

```
surya-github-trends/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/githubtrends/
        ├── GithubTrendsMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── GithubTrendsRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── GithubTrendsScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── GithubTrendsUiState.kt
            └── GithubTrendsViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → GithubTrendsMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
