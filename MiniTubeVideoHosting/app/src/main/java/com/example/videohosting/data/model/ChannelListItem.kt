package com.example.videohosting.data.model

data class ChannelListItem(
    val id: Long,
    val title: String,
    val description: String,
    val ownerUserId: Long,
    val ownerName: String,
    val videosCount: Int,
    val subscribersCount: Int,
    val isSubscribed: Boolean
)
