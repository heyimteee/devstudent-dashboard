package com.devstudent.feature.technews.view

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
    Column(modifier = modifier.fillMaxSize()) {
        // Baris judul + tombol muat ulang
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${uiState.filteredArticles.size} dari ${uiState.allArticles.size} artikel",
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = onRefresh, enabled = !uiState.isLoading) {
                Text("Muat ulang")
            }
        }

        KeywordChips(
            keywords = uiState.keywords,
            selected = uiState.selectedKeywords,
            onToggle = onToggleKeyword,
        )

        // Isi: loading / error / kosong / daftar artikel
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                uiState.errorMessage != null -> Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )

                uiState.filteredArticles.isEmpty() -> Text(
                    text = "Tidak ada artikel yang cocok dengan keyword terpilih.",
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
    MaterialTheme {
        TechNewsScreen(
            uiState = TechNewsUiState(
                filteredArticles = listOf(
                    Article(
                        title = "Contoh: Android gets a new AI feature",
                        description = "Deskripsi singkat artikel contoh.",
                        source = "Contoh News",
                        url = "https://example.com",
                        imageUrl = null,
                        publishedAt = "2026-12-13T08:00:00Z",
                    )
                ),
            ),
            onRefresh = {},
            onToggleKeyword = {},
        )
    }
}