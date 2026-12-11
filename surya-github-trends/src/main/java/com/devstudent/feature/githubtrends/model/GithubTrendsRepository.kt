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

    suspend fun fetchTodaysTrends(): Result<List<LanguageTrend>> = withContext(Dispatchers.IO) {
        val today = LocalDate.now(java.time.ZoneOffset.UTC)
        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val query = "created:${today.format(dateFormatter)}"

        try {
            val response = api.searchRepositories(query = query).execute()

            when {
                response.isSuccessful -> {
                    val searchResponse = response.body()
                    val languageTrends = groupByLanguage(searchResponse?.items ?: emptyList())
                    Result.Success(languageTrends)
                }
                response.code() == 403 -> {
                    Result.Error("GitHub API rate limit exceeded. Try again later.", null)
                }
                else -> {
                    Result.Error("Failed to fetch trends: HTTP ${response.code()}", null)
                }
            }
        } catch (e: java.util.concurrent.CancellationException) {
            throw e
        } catch (e: java.net.UnknownHostException) {
            Result.Error("No internet connection", e)
        } catch (e: java.io.IOException) {
            Result.Error("Network error: ${e.message}", e)
        } catch (e: Exception) {
            Result.Error("Unexpected error: ${e.message}", e)
        }
    }

    private fun groupByLanguage(repositories: List<Repository>): List<LanguageTrend> {
        val grouped = repositories
            .filter { it.language != null && it.language.isNotBlank() }
            .groupBy { it.language!! }

        return grouped.entries
            .map { (language, repos) -> LanguageTrend(language, repos.size) }
            .sortedByDescending { it.repoCount }
    }
}