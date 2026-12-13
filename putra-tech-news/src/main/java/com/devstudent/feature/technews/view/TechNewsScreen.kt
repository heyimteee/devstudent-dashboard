package com.devstudent.feature.technews.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devstudent.feature.technews.model.Article
import com.devstudent.feature.technews.viewmodel.TechNewsUiState

/** Main screen of the Tech News Keyword Filter feature; renders [uiState]. */
@Composable
fun TechNewsScreen(
    uiState: TechNewsUiState,
    onRefresh: () -> Unit,
    onToggleKeyword: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasArticles = uiState.allArticles.isNotEmpty()
    val errorMessage = uiState.errorMessage

    Column(modifier = modifier.fillMaxSize()) {
        // Counter + refresh button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (hasArticles) {
                    "${uiState.filteredArticles.size} of ${uiState.allArticles.size} articles"
                } else {
                    ""
                },
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = onRefresh, enabled = !uiState.isLoading) {
                Text("Refresh")
            }
        }

        KeywordChips(
            keywords = uiState.keywords,
            selected = uiState.selectedKeywords,
            onToggle = onToggleKeyword,
        )

        // A thin progress bar while refreshing and the list is already visible
        if (uiState.isLoading && hasArticles) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }

        // Failed refresh but articles exist: show a banner above the list
        if (errorMessage != null && hasArticles) {
            ErrorBanner(message = errorMessage)
        }

        // Content: loading / full-screen error / empty / list
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading && !hasArticles ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                errorMessage != null && !hasArticles -> Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )

                uiState.filteredArticles.isEmpty() -> Text(
                    text = "No articles match the selected keywords.",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )

                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.filteredArticles, key = { it.url }) { article ->
                        ArticleCard(article)
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeywordChips(
    keywords: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(keywords) { keyword ->
            FilterChip(
                selected = keyword in selected,
                onClick = { onToggle(keyword) },
                label = { Text(keyword) },
            )
        }
    }
}

@Composable
private fun ArticleCard(article: Article) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { uriHandler.openUri(article.url) },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (article.description.isNotBlank()) {
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Text(
                text = "${article.source} • ${article.publishedAt.take(10)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TechNewsScreenPreview() {
    val sample = Article(
        title = "Sample: Android gets a new AI feature",
        description = "A short sample description.",
        source = "Sample News",
        url = "https://example.com",
        imageUrl = null,
        publishedAt = "2026-12-13T08:00:00Z",
    )
    MaterialTheme {
        TechNewsScreen(
            uiState = TechNewsUiState(
                allArticles = listOf(sample),
                filteredArticles = listOf(sample),
                errorMessage = "No internet connection. Check your network and try again.",
            ),
            onRefresh = {},
            onToggleKeyword = {},
        )
    }
}