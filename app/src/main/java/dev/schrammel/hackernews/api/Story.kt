package dev.schrammel.hackernews.api

data class Story(
    val id: String,
    val title: String,
    val url: String?,
    val author: String?,
    val points: Int,
    val comments: Int,
    val createdAt: String?
)