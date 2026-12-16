# Plan: Surya — Repo Trend Analyzer (`surya-github-trends/`)

**Goal:** Fetch today's trending repositories from the GitHub REST API, group them by programming language, and render a ranked "Top Languages Today" chart, following the repo's MVVM + git workflow rules.

**Scope (hard boundary):** Edit ONLY files inside `surya-github-trends/`. Never touch `app/`, `gradle/`, `settings.gradle.kts`, root `build.gradle.kts`, or the module's own `build.gradle.kts`. Never delete/rename `GithubTrendsMain.kt` or change its signature. Never commit API keys. No new libraries (none configured for this feature; ask Tristan if needed).

## Confirmed design decisions

1. **Endpoint:** `GET /search/repositories?q=created:{today}&sort=stars&order=desc&per_page=30` (repos created today, ranked by stars). GitHub has no official "trending" REST endpoint; search is the standard substitute.
2. **Grouping:** Group results by `language` field, count per language, rank descending → "Top Languages Today". Null language → "Unknown".
3. **Chart:** Hand-drawn horizontal bar chart in Compose (`Canvas`/`Box` bars + ranked list). No chart library added.
4. **Auth:** Unauthenticated requests (~10 search req/hour). Graceful UI for 403/rate-limit/no-internet/empty — show a message, never crash. No `BuildConfig` key (GitHub isn't in the API-keys table).

## Files to create / modify (all in `surya-github-trends/src/main/java/com/devstudent/feature/githubtrends/`)

| File | Action | Contents |
|---|---|---|
| `model/remote/GithubApi.kt` | create | Retrofit interface: `suspend`/`Call` search endpoint with `@Query` for q, sort, order, per_page |
| `model/remote/GithubApiClient.kt` | create | Retrofit + Gson + OkHttp logging interceptor singleton (baseUrl `https://api.github.com/`) |
| `model/dto/SearchResponse.kt` | create | DTO: total_count, items list |
| `model/dto/Repository.kt` | create | DTO: id, name, full_name, html_url, description, language, stargazers_count, created_at |
| `model/dto/LanguageTrend.kt` | create | UI model: language, repoCount |
| `model/GithubTrendsRepository.kt` | edit | Replace TODO: `fetchTodaysTrends()` using `withContext(Dispatchers.IO)`, map DTOs → `List<LanguageTrend>`, throw typed exceptions |
| `viewmodel/GithubTrendsUiState.kt` | edit | Add fields: `isLoading`, `errorMessage`, `languageTrends: List<LanguageTrend>`, `lastUpdated: String?` |
| `viewmodel/GithubTrendsViewModel.kt` | edit | Instantiate repository, `load()` intent in `viewModelScope`, emit `UiState` via `MutableStateFlow`, handle errors |
| `view/GithubTrendsChart.kt` | create | Composable: horizontal bar chart (bar width ∝ count, labels, "No data" state) |
| `view/GithubTrendsScreen.kt` | edit | Replace placeholder: header + refresh button + loading/error/empty/content states, pass `modifier` to outermost layout |

## Implementation order (small, commit-able pieces)

1. `feat(github-trends): add Retrofit client and DTOs` — `GithubApi`, `GithubApiClient`, DTOs; compile check
2. `feat(github-trends): implement repository + language grouping` — `fetchTodaysTrends()` off main thread, group/count by language
3. `feat(github-trends): add ViewModel state and load intent` — `UiState` fields, `load()`, error capture
4. `feat(github-trends): build chart + screen UI` — `GithubTrendsChart`, real `GithubTrendsScreen` with all states
5. `feat(github-trends): polish error/empty handling` — offline, rate-limit, no-repos-today messages

## Process (per CONTRIBUTING.md)

1. One-time setup: open in Android Studio (SDK API 37, bundled Gradle JDK), set `git config user.name` / `user.email` (GitHub noreply).
2. `git switch main && git pull`
3. `git switch -c surya/github-trends`
4. Implement per order above; `git add surya-github-trends/` only (never `git add .`); commit after each working piece.
5. `git pull --no-rebase origin main`; run app in Android Studio; open feature from dashboard; verify.
6. `git push -u origin surya/github-trends`
7. Open PR: title `feat(github-trends): show top languages today`, base `main`, description + how-to-test + screenshot, request Tristan review.
8. Address review comments on the same branch (no new PR).

## Validation checklist

- [ ] Module compiles; `./gradlew assembleDebug` succeeds
- [ ] Dashboard opens, tapping "Repo Trend Analyzer" shows the feature page
- [ ] Content passes `modifier` to outermost layout (not hidden behind top bar)
- [ ] Shows chart/data or a graceful message (never crashes) offline / on rate-limit / on empty today
- [ ] No API keys or secrets in code; only `surya-github-trends/` files changed
- [ ] Can explain all code (incl. any AI-generated parts) for the report

## Risks / edge cases

- **Rate limit (~10/hr unauthenticated):** cache last successful result; show "try again later" on 403 instead of crashing.
- **No repos created today / all languages null:** empty state with "No trending repos today" message; null language → "Unknown".
- **Timezone:** compute "today" in UTC.
- **Network off main thread:** all I/O in repository via `withContext(Dispatchers.IO)`; ViewModel launches in `viewModelScope`.
