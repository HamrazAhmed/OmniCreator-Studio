package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "social_accounts")
data class SocialAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val platform: String, // TikTok, Instagram, Facebook, YouTube
    val handle: String, // e.g. @us_viral_clips
    val displayName: String,
    val targetRegion: String, // USA, UK, Global
    val niche: String, // AI Tools, Tech, Storytelling, Finance
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
