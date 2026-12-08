# Tech News Keyword Filter

| | |
|---|---|
| **Owner** | Putra |
| **Module** | `:putra-tech-news` |
| **Data source** | NewsAPI (Tech) |
| **Entry point** | `TechNewsMain()` in `TechNewsMain.kt` |

**Goal:** Fetch the top 50 tech news articles and use string manipulation to keep only articles containing specific tech keywords (e.g. "AI", "Android", "Go").

## Rules

1. Only edit files inside `putra-tech-news/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `TechNewsMain.kt` / `TechNewsMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## API key

Add this line to `local.properties` in the project root, then sync Gradle:

```properties
NEWS_API_KEY=your_real_key_here
```

Read it in Kotlin with `BuildConfig.NEWS_API_KEY` (import `com.devstudent.feature.technews.BuildConfig`).
If `BuildConfig` is red, run the app once to generate it.

## Structure

```
putra-tech-news/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/technews/
        ├── TechNewsMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── TechNewsRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── TechNewsScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── TechNewsUiState.kt
            └── TechNewsViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → TechNewsMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
