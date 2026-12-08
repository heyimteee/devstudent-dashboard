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
7. [Adding libraries](#7-adding-libraries)
8. [API keys (never commit them)](#8-api-keys-never-commit-them)
9. [Git workflow](#9-git-workflow)
10. [Troubleshooting](#10-troubleshooting)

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

1. **Only edit files inside your own folder** (see the table above). Everything else (`app/`, `gradle/`, `settings.gradle.kts`, root `build.gradle.kts`, this README) is shared and maintained by the integrator (Tristan). If you need a change there, ask.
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
├── build.gradle.kts                 # Your dependencies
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

## 7. Adding libraries

Common libraries are already declared in `gradle/libs.versions.toml`. Enable the ones you need in **your module's** `build.gradle.kts`, where they are already written out as comments:

```kotlin
// Network (Retrofit + Gson)
implementation(libs.retrofit)
implementation(libs.retrofit.converter.gson)
implementation(libs.okhttp.logging.interceptor)

// Room: also uncomment `alias(libs.plugins.ksp)` in the plugins block
implementation(libs.androidx.room.runtime)
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
```

Click **Sync Now** after editing. Need a library that isn't in the catalog? Ask the integrator to add it, so the shared file doesn't get merge conflicts.

**Permissions:** `INTERNET` is already granted by the app. Add any other permission (e.g. location) to **your** module's `src/main/AndroidManifest.xml`. It is merged into the app automatically.

---

## 8. API keys (never commit them)

Put your key in `local.properties` at the project root. This file is git-ignored, so the key stays on your machine:

```properties
NEWS_API_KEY=your_real_key_here
```

Expose it to your code through `BuildConfig` in **your module's** `build.gradle.kts`:

```kotlin
import java.util.Properties   // first line of the file

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    defaultConfig {
        // ...
        buildConfigField("String", "NEWS_API_KEY", "\"${localProps.getProperty("NEWS_API_KEY", "")}\"")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
```

Use it in code:

```kotlin
import com.devstudent.feature.technews.BuildConfig   // your module's package

val key = BuildConfig.NEWS_API_KEY
```

Each teammate who runs your feature needs to put their own key in their own `local.properties`. Without one, the key is an empty string, so handle that case in your UI (e.g. show "API key missing").

---

## 9. Git workflow

```bash
# 1. Start from the latest main
git checkout main
git pull

# 2. Create your branch (once): feature/<your-folder-name>
git checkout -b feature/surya-github-trends

# 3. Work, then commit only your folder
git add surya-github-trends/
git commit -m "feat(github-trends): fetch trending repos"
git push -u origin feature/surya-github-trends

# 4. Open a Pull Request into main on GitHub
```

Before opening a PR:

- `git status` should show changes **only** inside your folder.
- The app builds and runs (`Run ▶`), and the other 6 buttons still work.
- Pull `main` regularly (`git pull origin main`) to keep your branch up to date.

Android Studio has all of this in its UI too: the **Git** menu, the **Commit** tool window (`Ctrl/Cmd+K`), and **Push** (`Ctrl/Cmd+Shift+K`).

---

## 10. Troubleshooting

| Problem | Fix |
|---------|-----|
| `SDK location not found` | Open the project in Android Studio once (it creates `local.properties`), or create it with `sdk.dir=/path/to/Android/sdk`. |
| `Failed to find target with hash string 'android-37'` | Install **SDK Platform API 37** (step 2). |
| Gradle sync fails with a JDK / Java version error | Set **Gradle JDK** to the bundled JBR (step 4). |
| `Unresolved reference: libs.xxx` | Check the name in `gradle/libs.versions.toml`. Dashes become dots (`retrofit-converter-gson` → `libs.retrofit.converter.gson`). Then sync again. |
| Your feature page is blank / content sits under the top bar | Make sure your outermost layout uses the `modifier` passed to `<Feature>Main`. |
| Something else is broken after `git pull` | `File → Sync Project with Gradle Files`, then `Build → Clean Project` and run again. |
