package com.devstudent.feature.technews.model

import com.devstudent.feature.technews.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Single source of data for the Tech News Keyword Filter feature. */
class TechNewsRepository {

    private val api: NewsApi = Retrofit.Builder()
        .baseUrl("https://newsapi.org/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    }
                )
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NewsApi::class.java)

    /** Mengambil 50 berita teknologi teratas, dipetakan ke model bersih. */
    suspend fun fetchTopTechNews(): List<Article> = withContext(Dispatchers.IO) {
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
    }
}