package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "script_projects")
data class ScriptProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val hook: String,
    val body: String,
    val callToAction: String,
    val promptUsed: String = "",
    val aiModelAccountId: Long? = null,
    val aiModelAccountEmail: String = "", // e.g. creator.work1@example.com
    val aiProvider: String = "", // e.g. Claude, ChatGPT
    val nicheId: Long? = null, // Linked Niche Workspace ID (e.g. Tech, Finance)
    val nicheName: String = "", // e.g. "Tech & AI Empire"
    val targetSocialAccountId: Long? = null,
    val targetSocialHandle: String = "", // e.g. @us_viral_clips
    val targetPlatform: String = "TikTok", // TikTok, Instagram, Facebook, YouTube
    val status: String = "SCRIPTED", // IDEA, SCRIPTED, RECORDED, PUBLISHED
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
