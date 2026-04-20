package com.saddar.data.model

data class Video(
    val id: String,
    val title: String,
    val description: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val duration: String,
    val quality: String = "HD",
    val genre: String = "General",
    val views: String = ""
)
