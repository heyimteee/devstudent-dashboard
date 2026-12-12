package com.devstudent.feature.technews.model

import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String = "technology",
        @Query("country") country: String = "us",
        @Query("pageSize") pageSize: Int = 50,
        @Query("apiKey") apiKey: String,
    ): NewsResponse
}
