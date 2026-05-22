package com.example.videohosting.data.model

data class VideoListItem(
    val id: Long,
    val title: String,
    val description: String,
    val videoUri: String,
    val channelId: Long,
    val authorUserId: Long,
    val createdAt: Long,
    val channelTitle: String,
    val authorName: String,
    val likesCount: Int,
    val commentsCount: Int
)
