package com.devstudent.feature.githubtrends.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import com.devstudent.feature.githubtrends.model.remote.LanguageTrend

@Composable
fun GithubTrendsChart(
    languageTrends: List<LanguageTrend>,
    modifier: Modifier = Modifier,
) {
    if (languageTrends.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No trending repositories today",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val maxCount = languageTrends.maxByOrNull { it.repoCount }?.repoCount ?: 1
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        Color(0xFF007AFF), // Blue
        Color(0xFF34C759), // Green
        Color(0xFFFF9500), // Orange
        Color(0xFFFF2D55), // Red
        Color(0xFF5856D6), // Purple
        Color(0xFF00C7BE), // Teal
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Top Languages Today",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        languageTrends.forEachIndexed { index, trend ->
            val percentage = trend.repoCount.toFloat() / maxCount
            val barColor = colors[index % colors.size]

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank number
                Text(
                    text = "#${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .width(32.dp)
                        .padding(end = 8.dp),
                )

                // Language name
                Text(
                    text = trend.language,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .width(100.dp)
                        .padding(end = 8.dp),
                )

                // Bar chart
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percentage)
                            .height(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(barColor),
                    )
                }

                // Repo count
                Text(
                    text = "${trend.repoCount} ${if (trend.repoCount == 1) "repo" else "repos"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .width(80.dp)
                        .padding(start = 8.dp),
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "With Data")
@Composable
private fun GithubTrendsChartWithDataPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsChart(
                languageTrends = listOf(
                    LanguageTrend("Kotlin", 12),
                    LanguageTrend("TypeScript", 9),
                    LanguageTrend("Python", 8),
                ),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Empty")
@Composable
private fun GithubTrendsChartEmptyPreview() {
    MaterialTheme {
        Surface {
            GithubTrendsChart(
                languageTrends = emptyList(),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}