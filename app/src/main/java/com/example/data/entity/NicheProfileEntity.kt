package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "niche_profiles")
data class NicheProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nicheName: String, // e.g. "Tech", "Finance"
    val targetRegion: String = "USA", // USA, UK, Global
    val description: String = "",
    // Platform 1: TikTok
    val tiktokHandle: String = "",
    val tiktokEncryptedSession: String = "",
    val tiktokLastLoginTime: Long = 0,
    // Platform 2: Instagram
    val instagramHandle: String = "",
    val instagramEncryptedSession: String = "",
    val instagramLastLoginTime: Long = 0,
    // Platform 3: Facebook
    val facebookHandle: String = "",
    val facebookEncryptedSession: String = "",
    val facebookLastLoginTime: Long = 0,
    // Platform 4: YouTube
    val youtubeHandle: String = "",
    val youtubeEncryptedSession: String = "",
    val youtubeLastLoginTime: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
