package com.devstudent.feature.technews.model

data class Article(
    val title: String,
    val description: String,
    val source: String,
    val url: String,
    val imageUrl: String?,
    val publishedAt: String,
)