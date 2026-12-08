# Tech Subscriptions Converter

| | |
|---|---|
| **Owner** | Salma |
| **Module** | `:salma-exchange-rate` |
| **Data source** | Exchange Rate API |
| **Entry point** | `ExchangeRateMain()` in `ExchangeRateMain.kt` |

**Goal:** Fetch live USD to IDR rates, convert a predefined list of developer subscriptions (e.g. GitHub Copilot, ChatGPT Plus) to Rupiah, and visualize the monthly "burn rate".

## Rules

1. Only edit files inside `salma-exchange-rate/`.
2. **Never delete or rename `ExchangeRateMain.kt` / `ExchangeRateMain()`.** The dashboard
   calls it to open your feature. It is already linked, so you don't need to touch `:app`.
3. Keep the MVVM split (described below). You may add as many files and sub-packages
   inside these folders as you like.

## Structure

```
salma-exchange-rate/
├── build.gradle.kts            # your dependencies (add libs here)
└── src/main/
    ├── AndroidManifest.xml     # extra permissions for your feature, if any
    └── java/com/devstudent/feature/exchangerate/
        ├── ExchangeRateMain.kt     # ENTRY POINT, do not delete/rename
        ├── model/              # M: API/DB access, DTOs, repository
        │   └── ExchangeRateRepository.kt
        ├── view/               # V: composables (UI only)
        │   └── ExchangeRateScreen.kt
        └── viewmodel/          # VM: state + logic
            ├── ExchangeRateUiState.kt
            └── ExchangeRateViewModel.kt
```

Data flow: `Repository → ViewModel (StateFlow<UiState>) → ExchangeRateMain → Screen`.
User actions go the other way as lambdas → ViewModel functions.
