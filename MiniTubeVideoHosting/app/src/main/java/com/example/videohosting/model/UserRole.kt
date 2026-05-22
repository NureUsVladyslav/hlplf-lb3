package com.example.videohosting.model

enum class UserRole {
    VIEWER,
    AUTHOR,
    ADMIN;

    fun canUploadVideo(): Boolean = this == AUTHOR || this == ADMIN
    fun canModerate(): Boolean = this == ADMIN
}
