package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ad_poster_configs")
data class AdPosterConfig(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val userPrompt: String = "",
    val productType: String = "",
    val hook1: String = "",
    val hook2: String = "",
    val hook3: String = "",
    val callToAction: String = "",
    val imageUri: String? = null,
    val imageUrl: String? = null,
    val backgroundStyle: String = "",
    val frameStyle: String = "",
    val template: String = "",
    val preset: String = "",
    val brandPrimaryColor: String? = null,
    val brandSecondaryColor: String? = null,
    val selectedFontFamily: String = "SYSTEM",
    val hook1YFraction: Float? = null,
    val hook2YFraction: Float? = null,
    val hook3YFraction: Float? = null,
    val ctaYFraction: Float? = null
)
