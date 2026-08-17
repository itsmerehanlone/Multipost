package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MediaType
import com.example.data.model.SocialPlatform

@Entity(tableName = "social_accounts")
data class SocialAccountEntity(
    @PrimaryKey
    val id: String, // e.g. "instagram_main"
    val platform: SocialPlatform,
    val accountName: String,
    val handle: String,
    val avatarUrl: String = "",
    val isConnected: Boolean = true,
    val permissionsSummary: String = "Read & Write, Media Upload, Insights",
    val connectedAt: Long = System.currentTimeMillis(),
    val followersCount: Long = 0,
    val tokenExpiry: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
)

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String, // "Product Launch", "Tutorial", "Engagement Hook", "Behind the scenes"
    val platforms: List<SocialPlatform>,
    val captionTemplate: String,
    val hashtagsTemplate: List<String>,
    val firstCommentTemplate: String = "",
    val isFavorite: Boolean = false,
    val usageCount: Int = 0
)

@Entity(tableName = "hashtag_groups")
data class HashtagGroupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val tags: List<String>,
    val category: String = "General",
    val usageCount: Int = 0,
    val colorHex: String = "#6366F1"
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // "SCHEDULED", "PUBLISHED", "FAILED", "DRAFT_REMINDER", "SYSTEM", "ACCOUNT"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val relatedPostId: Long? = null
)

@Entity(tableName = "media_library")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uri: String,
    val name: String,
    val type: MediaType = MediaType.IMAGE,
    val sizeBytes: Long = 1024 * 512,
    val aspectRatio: String = "1:1",
    val folder: String = "All Uploads",
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val action: String, // "POST_PUBLISHED", "POST_SCHEDULED", "ACCOUNT_CONNECTED", "AI_ADAPTED"
    val details: String,
    val platform: SocialPlatform? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS" // "SUCCESS", "WARNING", "ERROR"
)
