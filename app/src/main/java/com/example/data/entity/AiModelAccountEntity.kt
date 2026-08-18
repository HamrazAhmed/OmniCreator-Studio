package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_model_accounts")
data class AiModelAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val provider: String, // ChatGPT, Claude, Gemini, Perplexity, Other
    val accountEmail: String, // e.g. creator.work1@example.com
    val accountLabel: String, // e.g. "Claude 3.5 Sonnet (Work #1)"
    val purposeOrPersona: String, // e.g. "Viral high-hook finance scripts"
    val subscriptionTier: String = "Plus / Pro", // Free, Plus / Pro, Team
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
