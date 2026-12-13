package com.devstudent.feature.technews.model

import com.devstudent.feature.technews.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Thrown when NEWS_API_KEY is not set in local.properties. */
class MissingApiKeyException : Exception("NEWS_API_KEY is missing")

/** Single source of data for the Tech News Keyword Filter feature. */
class TechNewsRepository {

    private fun buildClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
        // Log only in debug builds, and never print the API key header.
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                    redactHeader("X-Api-Key")
                }
            )
        }
        return builder.build()
    }

    private val api: NewsApi = Retrofit.Builder()
        .baseUrl("https://newsapi.org/")
        .client(buildClient())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NewsApi::class.java)

    /** Fetches the top 50 tech headlines, mapped to a clean model. */
    suspend fun fetchTopTechNews(): List<Article> {
        if (BuildConfig.NEWS_API_KEY.isBlank()) throw MissingApiKeyException()

        return withContext(Dispatchers.IO) {
            api.getTopHeadlines(apiKey = BuildConfig.NEWS_API_KEY)
                .articles.orEmpty()
                .mapNotNull { dto ->
                    val title = dto.title?.takeIf { it.isNotBlank() && it != "[Removed]" }
                    val url = dto.url
                    if (title == null || url == null) return@mapNotNull null
                    Article(
                        title = title,
                        description = dto.description.orEmpty(),
                        source = dto.source?.name ?: "Unknown",
                        url = url,
                        imageUrl = dto.urlToImage,
                        publishedAt = dto.publishedAt.orEmpty(),
                    )
                }
                // LazyColumn uses url as key, so duplicate URLs would crash it.
                .distinctBy { it.url }
        }
    }
}