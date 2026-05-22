package com.example.videohosting.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "videos",
    indices = [Index(value = ["channelId"]), Index(value = ["authorUserId"])]
)
data class VideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val videoUri: String,
    val channelId: Long,
    val authorUserId: Long,
    val createdAt: Long
)
