package com.devstudent.feature.technews.model

data class NewsResponse(
    val status: String?,
    val totalResults: Int?,
    val articles: List<ArticleDto>?,
)

data class ArticleDto(
    val source: SourceDto?,
    val title: String?,
    val description: String?,
    val url: String?,
    val urlToImage: String?,
    val publishedAt: String?,
)

data class SourceDto(val name: String?)
