# DevStudent Dashboard

A Jetpack Compose utility app for CS/IT students. It has 7 features, each built by one team member as its own **Gradle module**, and a **dashboard** that opens each one.

The project has no CRUD and no authentication. Each feature fetches external or local data and runs its own logic and formatting on it.

---

## Table of Contents

1. [Features and owners](#1-features-and-owners)
2. [Set up in Android Studio (step by step)](#2-set-up-in-android-studio-step-by-step)
3. [Team rules](#3-team-rules)
4. [Project structure](#4-project-structure)
5. [How a feature is linked to the dashboard](#5-how-a-feature-is-linked-to-the-dashboard)
6. [MVVM inside your module](#6-mvvm-inside-your-module)
7. [Libraries (already set up)](#7-libraries-already-set-up)
8. [API keys (never commit them)](#8-api-keys-never-commit-them)
9. [Git workflow](#9-git-workflow)
10. [Troubleshooting](#10-troubleshooting)
11. [Continuous integration](#11-continuous-integration)

---

## 1. Features and owners

| # | Feature | Owner | Your folder (module) | Data source |
|---|---------|-------|----------------------|-------------|
| 1 | Repo Trend Analyzer | Surya | [`surya-github-trends/`](surya-github-trends) | GitHub REST API |
| 2 | Commute & Rain Advisor | Reina | [`reina-weather-conditions/`](reina-weather-conditions) | OpenWeather API |
| 3 | Tech News Keyword Filter | Putra | [`putra-tech-news/`](putra-tech-news) | NewsAPI (Tech) |
| 4 | Password Entropy Analyzer | Candra | [`candra-password-analyzer/`](candra-password-analyzer) | Local, in-memory |
| 5 | Holiday Countdown Engine | Andry | [`andry-holiday-countdown/`](andry-holiday-countdown) | Public Holidays API |
| 6 | Focus Time Analytics | Tristan | [`tristan-focus-time-analysis/`](tristan-focus-time-analysis) | Local Room DB (read-only) |
| 7 | Tech Subscriptions Converter | Salma | [`salma-exchange-rate/`](salma-exchange-rate) | Exchange Rate API |

Each folder also has its own `README.md` with that feature's goal and file map.

---

## 2. Set up in Android Studio (step by step)

### Requirements

| Tool | Version |
|------|---------|
| Android Studio | Latest **stable** release (it ships the JDK, so you don't need to install Java yourself) |
| Android SDK Platform | API **37** (compileSdk / targetSdk) |
| Gradle | 9.5.0 (downloaded automatically by the Gradle wrapper) |
| Min. device | Android 7.0 (API 24) |
| Git | Any recent version |

### Step 1: Install Android Studio

1. Download it from <https://developer.android.com/studio> and install it.
2. On first launch, pick the **Standard** setup. The wizard downloads the Android SDK, platform tools and an emulator image.

### Step 2: Install the Android SDK Platform 37

1. Open **Settings** (Windows/Linux: `File → Settings`, macOS: `Android Studio → Settings`).
2. Go to **Languages & Frameworks → Android SDK → SDK Platforms**.
3. Tick the platform with **API Level 37** and click **Apply**.

> If you skip this, Android Studio shows an *"Install missing SDK platform"* link during sync. Clicking that link does the same thing.

### Step 3: Clone the project

**Option A: from Android Studio**

1. On the Welcome screen, click **Clone Repository** (or use `File → New → Project from Version Control…`).
2. URL: `https://github.com/heyimteee/devstudent-dashboard.git`
3. Choose a folder and click **Clone**. Click **Trust Project** when asked.

**Option B: from a terminal**

```bash
git clone https://github.com/heyimteee/devstudent-dashboard.git
```

Then in Android Studio use `File → Open…` and select the cloned `devstudent-dashboard` folder (the one that contains `settings.gradle.kts`).

### Step 4: Check the Gradle JDK

1. Open **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
2. Set **Gradle JDK** to the bundled one (shown as `jbr-…` / *JetBrains Runtime*), then click **OK**.

### Step 5: Sync Gradle

Android Studio syncs automatically after opening. If it doesn't, click the elephant icon **Sync Project with Gradle Files** in the toolbar, or use `File → Sync Project with Gradle Files`.

The first sync downloads Gradle and every library, which can take several minutes. Wait until the bottom status bar is idle and the **Build** tab shows no errors. Android Studio also creates `local.properties` (pointing to your SDK) on its own. That file is git-ignored and must never be committed.

### Step 6: Create a device

**Emulator**

1. Open **Device Manager** in the right sidebar, or use `View → Tool Windows → Device Manager`.
2. Click **+ → Create Virtual Device**, pick a phone (e.g. *Pixel 8*), and click **Next**.
3. Pick a system image (download one if needed, API 34+ recommended), then click **Next → Finish**.

**Physical phone**

1. On the phone, go to *Settings → About phone* and tap **Build number** 7 times to enable Developer options.
2. In *Settings → Developer options*, turn on **USB debugging**.
3. Plug the phone in via USB and accept the "Allow USB debugging" prompt. It then appears in the device dropdown.

### Step 7: Run the app

1. In the toolbar, select the **`app`** run configuration and your device.
2. Click **Run ▶** (`Shift+F10` on Windows/Linux, `Ctrl+R` on macOS).
3. The **DevStudent Dashboard** opens with 7 buttons, one per feature. Tap yours to open your page.

### Optional: build from the command line

```bash
# macOS / Linux
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The command line uses your `JAVA_HOME`, so point it to a JDK 17+ (Android Studio's bundled JBR works).

---

## 3. Team rules

1. **Only edit files inside your own folder** (see the table above). Everything else (`app/`, `gradle/`, `settings.gradle.kts`, every `build.gradle.kts` including the one in your folder, this README) is shared and maintained by the integrator (Tristan). If you need a change there, ask.
2. **Never delete, rename, or move your `<Feature>Main.kt` file or its `<Feature>Main()` function.** This is your feature's "main" file. The dashboard calls it to show your page, and it is **already linked** to the app, so you don't have to register anything.
3. Use `<Feature>Main()` as the root UI of your feature. Build your screens from there.
4. **Keep the MVVM structure** (`model/`, `view/`, `viewmodel/`). Inside it you can add as many files and sub-packages as you want.
5. **No hardcoded API keys.** See [section 8](#8-api-keys-never-commit-them).
6. Work on your own branch and open a Pull Request. See [section 9](#9-git-workflow).

---

## 4. Project structure

```
devstudent-dashboard/
├── app/                             # Dashboard (integration point), not yours to edit
│   └── src/main/java/com/devstudent/dashboard/
│       ├── MainActivity.kt          # Dashboard screen + navigation
│       └── FeatureRegistry.kt       # Links all 7 <Feature>Main() functions
│
├── surya-github-trends/             # ┐
├── reina-weather-conditions/        # │
├── putra-tech-news/                 # │ One module per feature,
├── candra-password-analyzer/        # │ named <owner>-<feature>.
├── andry-holiday-countdown/         # │ Each owner works ONLY in their folder.
├── tristan-focus-time-analysis/     # │
├── salma-exchange-rate/             # ┘
│
├── gradle/libs.versions.toml        # Shared library versions
├── settings.gradle.kts              # Registers all modules
└── build.gradle.kts                 # Root build config
```

Every feature module has the same skeleton. The example below is Surya's:

```
surya-github-trends/
├── build.gradle.kts                 # Already configured, do not edit
├── README.md                        # Your feature brief
└── src/main/
    ├── AndroidManifest.xml          # Extra permissions (if any)
    └── java/com/devstudent/feature/githubtrends/
        ├── GithubTrendsMain.kt      # ENTRY POINT: do not delete/rename
        ├── model/
        │   └── GithubTrendsRepository.kt
        ├── view/
        │   └── GithubTrendsScreen.kt
        └── viewmodel/
            ├── GithubTrendsUiState.kt
            └── GithubTrendsViewModel.kt
```

---

## 5. How a feature is linked to the dashboard

```
MainActivity (NavHost)
 ├── "dashboard" → DashboardScreen: 7 buttons, built from FeatureRegistry
 └── "<route>"   → FeaturePage: top bar (title + back) + <Feature>Main(modifier)
                                                         └── your module
```

`app/build.gradle.kts` depends on all 7 modules, and `FeatureRegistry.kt` lists them, e.g.:

```kotlin
Feature("github-trends", "Repo Trend Analyzer", "Surya") { GithubTrendsMain(it) }
```

The dashboard already draws the top bar with your feature title and a back button. Your `<Feature>Main(modifier)` should fill the rest of the screen, and it must pass `modifier` to its outermost layout so your content isn't hidden behind the top bar.

---

## 6. MVVM inside your module

| Layer | Folder | Responsibility |
|-------|--------|----------------|
| **Model** | `model/` | Data access: Retrofit API interfaces, DTOs, Room entities/DAOs, and the repository. Fetches raw data and shapes it, off the main thread (`withContext(Dispatchers.IO)`). |
| **ViewModel** | `viewmodel/` | Holds `UiState` in a `StateFlow`, receives user intents (functions), runs the feature logic in `viewModelScope`, and emits new state. |
| **View** | `view/` | Composables only. They draw `UiState` and send user actions up as lambdas. No business logic. |

Data flow:

```
Repository ──data──▶ ViewModel ──StateFlow<UiState>──▶ <Feature>Main ──▶ Screen
                         ▲                                                  │
                         └──────────────── user actions (lambdas) ──────────┘
```

Each file in the skeleton has comments that explain what goes in it. Replace the `TODO(<owner>)` placeholders with your implementation.

This structure also follows the **Report Structuring Guide** (UI layer, ViewModel, Coroutines and Dispatchers, data layer), so each report can describe your own module layer by layer.

---

## 7. Libraries (already set up)

**You don't need to edit any `build.gradle.kts`, including the one in your folder.** Everything is switched on, so you can import and use it right away:

| Who | Ready to use |
|-----|--------------|
| Everyone | Compose, Material 3, core Material icons, ViewModel, coroutines, `java.time`, JUnit |
| Surya, Reina, Putra, Andry, Salma | Retrofit, Gson converter, OkHttp logging |
| Tristan | Room |

Need another library? Ask Tristan to add it.

**Permissions:** `INTERNET` is already granted by the app. Add any other permission (e.g. location) to **your** module's `src/main/AndroidManifest.xml`. It is merged into the app automatically.

---

## 8. API keys (never commit them)

Three features have an API key set up:

| Feature | Name in `local.properties` |
|---------|----------------------------|
| Reina: Commute & Rain Advisor | `OPENWEATHER_API_KEY` |
| Putra: Tech News Keyword Filter | `NEWS_API_KEY` |
| Salma: Tech Subscriptions Converter | `EXCHANGE_RATE_API_KEY` |

1. Open `local.properties` in the project root and add your key on a new line, without quotes. This file is git-ignored, so the key stays on your machine.

   ```properties
   NEWS_API_KEY=your_real_key_here
   ```

2. Click **Sync Project with Gradle Files**, then run the app once.
3. Use the key in your code:

   ```kotlin
   import com.devstudent.feature.technews.BuildConfig   // your module's package

   val key = BuildConfig.NEWS_API_KEY
   ```

Anyone who runs your feature needs a key in their own `local.properties`. Without one, the key is an empty string, so handle that case in your UI (e.g. show "API key missing").

If your feature isn't in the table but the API you chose needs a key, ask Tristan to set it up.

---

## 9. Git workflow

Every change starts as an atomic issue. Pick one, make a branch, work in your folder, commit, push, and open a Pull Request that says `Closes #<issue>`. Tristan, as code owner, reviews and approves it. After that approval, you may merge your own PR, and the merge closes the issue. Any new push after approval dismisses that approval, so an updated PR needs a fresh approval before merging.

**Read [CONTRIBUTING.md](CONTRIBUTING.md) before your first commit.** It has the exact commands, naming rules, PR checklist, and fixes for common Git mistakes.

---

## 10. Troubleshooting

| Problem | Fix |
|---------|-----|
| `SDK location not found` | Open the project in Android Studio once (it creates `local.properties`), or create it with `sdk.dir=/path/to/Android/sdk`. |
| `Failed to find target with hash string 'android-37'` | Install **SDK Platform API 37** (step 2). |
| Gradle sync fails with a JDK / Java version error | Set **Gradle JDK** to the bundled JBR (step 4). |
| `Unresolved reference: BuildConfig` | Run the app once to generate it, and check that you imported your own module's `BuildConfig`. |
| Your feature page is blank / content sits under the top bar | Make sure your outermost layout uses the `modifier` passed to `<Feature>Main`. |
| Something else is broken after `git pull` | `File → Sync Project with Gradle Files`, then `Build → Clean Project` and run again. |

---

## 11. Continuous integration

Every pull request and every push to `main` runs the `CI` workflow in [`.github/workflows/ci.yml`](.github/workflows/ci.yml) (job `build`) on GitHub Actions. It uses JDK 21 and the Android SDK platform 37, then runs `./gradlew assembleDebug lintDebug testDebugUnitTest` for the whole project (app plus all 7 feature modules). No secrets are needed: API keys default to empty strings when `local.properties` is absent.

To see the results, open the **Checks** tab on the pull request (or the **Actions** tab in the repository) and select the `build` job. If the job fails, the lint and unit test reports are uploaded as the `build-reports` artifact on that run page.

A red `build` check means the project does not assemble, lint, or pass its unit tests. Fix it and push again before asking for review, so `main` always builds.
