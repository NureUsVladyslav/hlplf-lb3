package com.example.videohosting.data.model

data class CommentListItem(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val username: String,
    val text: String,
    val createdAt: Long
)
