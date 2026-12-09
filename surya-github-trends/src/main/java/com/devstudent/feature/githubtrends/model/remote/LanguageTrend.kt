package com.devstudent.feature.githubtrends.model.remote

/** UI model representing a language trend with its repository count. */
data class LanguageTrend(
    val language: String,
    val repoCount: Int,
)