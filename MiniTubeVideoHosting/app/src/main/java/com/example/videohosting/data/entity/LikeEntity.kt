package com.example.videohosting.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "likes",
    indices = [Index(value = ["videoId", "userId"], unique = true)]
)
data class LikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: Long,
    val userId: Long,
    val createdAt: Long
)
