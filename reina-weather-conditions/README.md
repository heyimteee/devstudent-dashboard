# Commute & Rain Advisor

| | |
|---|---|
| **Owner** | Reina |
| **Module** | `:reina-weather-conditions` |
| **Data source** | OpenWeather API |
| **Entry point** | `WeatherConditionsMain()` in `WeatherConditionsMain.kt` |

**Goal:** Fetch current weather for the user's location, extract probability of precipitation and wind speed, and advise whether it is safe to ride a motorcycle or to bring a raincoat.

## Rules

1. Only edit files inside `reina-weather-conditions/`, except `build.gradle.kts`. It is already configured;
   ask Tristan if you need another library.
2. **Never delete or rename `WeatherConditionsMain.kt` / `WeatherConditionsMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## API key

Add this line to `local.properties` in the project root, then sync Gradle:

```properties
OPENWEATHER_API_KEY=your_real_key_here
```

Read it in Kotlin with `BuildConfig.OPENWEATHER_API_KEY` (import `com.devstudent.feature.weatherconditions.BuildConfig`).
If `BuildConfig` is red, run the app once to generate it.

## Structure

```
reina-weather-conditions/
├── build.gradle.kts            # already configured, do not edit
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/weatherconditions/
        ├── WeatherConditionsMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── WeatherConditionsRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── WeatherConditionsScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── WeatherConditionsUiState.kt
            └── WeatherConditionsViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → WeatherConditionsMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
