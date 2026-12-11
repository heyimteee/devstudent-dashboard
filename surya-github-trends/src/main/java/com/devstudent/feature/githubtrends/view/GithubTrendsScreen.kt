package com.devstudent.feature.githubtrends.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devstudent.feature.githubtrends.model.remote.LanguageTrend
import com.devstudent.feature.githubtrends.viewmodel.GithubTrendsUiState

@Composable
fun GithubTrendsScreen(
    uiState: GithubTrendsUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarShown = remember { mutableStateOf(false) }
    val bannerShown = remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (uiState.isLoading) 360f else 0f,
        animationSpec = tween(1000, delayMillis = 0, easing = androidx.compose.animation.core.LinearEasing)
    )

    LaunchedEffect(uiState.showSuccessMessage) {
        if (uiState.showSuccessMessage && !snackbarShown.value) {
            snackbarShown.value = true
            snackbarHostState.showSnackbar(
                message = "Reloaded successfully",
                actionLabel = "Dismiss",
                duration = SnackbarDuration.Short,
                withDismissAction = true,
            )
            snackbarShown.value = false
        }
    }

    LaunchedEffect(uiState.isUsingCachedData && uiState.offlineMessage != null) {
        if (uiState.isUsingCachedData && uiState.offlineMessage != null && !bannerShown.value) {
            bannerShown.value = true
            val result = snackbarHostState.showSnackbar(
                message = uiState.offlineMessage!!,
                actionLabel = "Retry",
                duration = SnackbarDuration.Long,
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRefresh()
            }
            bannerShown.value = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
    ) {
        SnackbarHost(snackbarHostState)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header with refresh button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Repo Trend Analyzer",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(
                    onClick = onRefresh,
                    enabled = !uiState.isLoading,
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = if (uiState.isLoading) "Loading..." else "Refresh",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .graphicsLayer {
                                rotationZ = rotationAngle
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.padding(16.dp))

            // Last updated timestamp
            uiState.lastUpdated?.let { updated ->
                Text(
                    text = "Updated: $updated",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    textAlign = TextAlign.End,
                )
            }

            // Loading progress indicator (shows during any refresh)
            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                )
            }

            // Offline/Cached banner (persistent at top)
            if (uiState.isUsingCachedData && uiState.offlineMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "📴",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        Text(
                            text = "Using cached data",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = uiState.lastUpdated?.let { "from $it" } ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            // Loading state
            if (uiState.isLoading && uiState.languageTrends.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.padding(16.dp))
                        Text(
                            text = "Fetching today's trends...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            // Error state - show message but keep chart visible
            else if (uiState.errorMessage != null) {
                ErrorState(
                    message = uiState.errorMessage!!,
                    onRetry = onRefresh,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.padding(16.dp))
                GithubTrendsChart(
                    languageTrends = uiState.languageTrends,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            // Content state (chart or empty)
            else {
                GithubTrendsChart(
                    languageTrends = uiState.languageTrends,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Error",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(modifier = Modifier.padding(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Button(onClick = onRetry) {
                Text("Try Again")
            }
        }
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
fun GithubTrendsScreenLoadingPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsScreen(
                uiState = GithubTrendsUiState(isLoading = true),
                onRefresh = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
fun GithubTrendsScreenErrorPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsScreen(
                uiState = GithubTrendsUiState(
                    errorMessage = "GitHub API rate limit exceeded. Try again later.",
                    languageTrends = listOf(
                        LanguageTrend("Kotlin", 12),
                        LanguageTrend("TypeScript", 9),
                    ),
                ),
                onRefresh = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Content")
@Composable
fun GithubTrendsScreenContentPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsScreen(
                uiState = GithubTrendsUiState(
                    languageTrends = listOf(
                        LanguageTrend("Kotlin", 12),
                        LanguageTrend("TypeScript", 9),
                        LanguageTrend("Python", 8),
                    ),
                    lastUpdated = "Dec 11, 2026 14:30:45",
                ),
                onRefresh = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Content with Cached")
@Composable
fun GithubTrendsScreenCachedPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsScreen(
                uiState = GithubTrendsUiState(
                    languageTrends = listOf(
                        LanguageTrend("Kotlin", 12),
                        LanguageTrend("TypeScript", 9),
                    ),
                    lastUpdated = "Dec 11, 2026 14:30:45",
                    isUsingCachedData = true,
                    offlineMessage = "You are offline. Showing cached data from Dec 11, 2026 14:30:45",
                ),
                onRefresh = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Empty")
@Composable
fun GithubTrendsScreenEmptyPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsScreen(
                uiState = GithubTrendsUiState(
                    languageTrends = emptyList(),
                    lastUpdated = "Dec 11, 2026 14:30:45",
                ),
                onRefresh = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}