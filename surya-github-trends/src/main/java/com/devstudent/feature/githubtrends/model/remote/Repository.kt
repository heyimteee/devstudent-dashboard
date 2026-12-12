package com.devstudent.feature.githubtrends.model.remote

import com.google.gson.annotations.SerializedName

data class Repository(
    val id: Long,
    val name: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("html_url") val htmlUrl: String,
    val description: String?,
    val language: String?,
    @SerializedName("stargazers_count") val stargazersCount: Int,
    @SerializedName("created_at") val createdAt: String,
)