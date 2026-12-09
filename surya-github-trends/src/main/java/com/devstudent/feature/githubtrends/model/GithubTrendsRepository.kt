package com.devstudent.feature.githubtrends.model

import com.devstudent.feature.githubtrends.model.remote.GithubApiClient
import com.devstudent.feature.githubtrends.model.remote.LanguageTrend
import com.devstudent.feature.githubtrends.model.remote.Repository
import com.devstudent.feature.githubtrends.model.remote.SearchResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GithubTrendsRepository {

    private val api = GithubApiClient.api

    sealed class Result<out T> {
        data class Success<out T>(val data: T) : Result<T>()
        data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
    }

    sealed class RepositoryError(message: String, cause: Throwable? = null) : Exception(message, cause) {
        class NetworkError(message: String, cause: Throwable? = null) : RepositoryError(message, cause)
        class RateLimitError(message: String, cause: Throwable? = null) : RepositoryError(message, cause)
        class EmptyResultError(message: String) : RepositoryError(message)
        class UnknownError(message: String, cause: Throwable? = null) : RepositoryError(message, cause)
    }

    suspend fun fetchTodaysTrends(): Result<List<LanguageTrend>> = withContext(Dispatchers.IO) {
        val today = LocalDate.now(java.time.ZoneOffset.UTC)
        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val query = "created:${today.format(dateFormatter)}"

        try {
            val response = api.searchRepositories(query = query).execute()

            when {
                response.isSuccessful -> {
                    val searchResponse = response.body()
                    if (searchResponse == null || searchResponse.items.isEmpty()) {
                        Result.Error("No trending repositories found for today", null)
                    } else {
                        val languageTrends = groupByLanguage(searchResponse.items)
                        Result.Success(languageTrends)
                    }
                }
                response.code() == 403 -> {
                    Result.Error("GitHub API rate limit exceeded. Try again later.", null)
                }
                else -> {
                    Result.Error("Failed to fetch trends: HTTP ${response.code()}", null)
                }
            }
        } catch (e: java.net.UnknownHostException) {
            Result.Error("No internet connection", e)
        } catch (e: java.io.IOException) {
            Result.Error("Network error: ${e.message}", e)
        } catch (e: Exception) {
            Result.Error("Unexpected error: ${e.message}", e)
        }
    }

    private fun groupByLanguage(repositories: List<Repository>): List<LanguageTrend> {
        val grouped = repositories.groupBy { repo ->
            repo.language?.ifBlank { "Unknown" } ?: "Unknown"
        }

        return grouped.entries
            .map { (language, repos) -> LanguageTrend(language, repos.size) }
            .sortedByDescending { it.repoCount }
    }
}