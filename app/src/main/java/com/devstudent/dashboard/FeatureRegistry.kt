package com.devstudent.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.devstudent.feature.focustimeanalysis.FocusTimeAnalysisMain
import com.devstudent.feature.exchangerate.ExchangeRateMain
import com.devstudent.feature.githubtrends.GithubTrendsMain
import com.devstudent.feature.holidaycountdown.HolidayCountdownMain
import com.devstudent.feature.passwordanalyzer.PasswordAnalyzerMain
import com.devstudent.feature.technews.TechNewsMain
import com.devstudent.feature.weatherconditions.WeatherConditionsMain

// ============================================================================
//  FEATURE REGISTRY - the single place where features are linked to the app.
//  Maintained by the integrator. Feature owners: you do NOT need to edit this;
//  your <Feature>Main() is already wired below.
// ============================================================================

/**
 * One dashboard entry.
 *
 * @property route Navigation route (unique).
 * @property title Button / top bar title.
 * @property owner Team member responsible for the feature.
 * @property content The feature's entry composable (`<Feature>Main`).
 */
data class Feature(
    val route: String,
    val title: String,
    val owner: String,
    val content: @Composable (Modifier) -> Unit,
)

/** All features shown on the dashboard, in button order. */
val features: List<Feature> = listOf(
    Feature("github-trends", "Repo Trend Analyzer", "Surya") { GithubTrendsMain(it) },
    Feature("weather-conditions", "Commute & Rain Advisor", "Reina") { WeatherConditionsMain(it) },
    Feature("tech-news", "Tech News Keyword Filter", "Putra") { TechNewsMain(it) },
    Feature("password-analyzer", "Password Entropy Analyzer", "Candra") { PasswordAnalyzerMain(it) },
    Feature("holiday-countdown", "Holiday Countdown Engine", "Andry") { HolidayCountdownMain(it) },
    Feature("focus-time-analysis", "Focus Time Analytics", "Tristan") { FocusTimeAnalysisMain(it) },
    Feature("exchange-rate", "Tech Subscriptions Converter", "Salma") { ExchangeRateMain(it) },
)
