package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class SocialPlatform(
    val id: String,
    val displayName: String,
    val brandColor: Color,
    val maxChars: Int,
    val charWarningThreshold: Int,
    val maxHashtags: Int,
    val maxMediaCount: Int,
    val supportsTitle: Boolean,
    val supportsFirstComment: Boolean,
    val supportsCover: Boolean,
    val supportsTags: Boolean,
    val supportsVisibility: Boolean,
    val defaultAspectRatio: String
) {
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram",
        brandColor = ColorInstagram,
        maxChars = 2200,
        charWarningThreshold = 2000,
        maxHashtags = 30,
        maxMediaCount = 10,
        supportsTitle = false,
        supportsFirstComment = true,
        supportsCover = true,
        supportsTags = false,
        supportsVisibility = false,
        defaultAspectRatio = "4:5"
    ),
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube",
        brandColor = ColorYouTube,
        maxChars = 5000,
        charWarningThreshold = 4800,
        maxHashtags = 15,
        maxMediaCount = 1,
        supportsTitle = true,
        supportsFirstComment = false,
        supportsCover = true,
        supportsTags = true,
        supportsVisibility = true,
        defaultAspectRatio = "16:9"
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        brandColor = ColorTikTok,
        maxChars = 2200,
        charWarningThreshold = 2000,
        maxHashtags = 20,
        maxMediaCount = 1,
        supportsTitle = false,
        supportsFirstComment = false,
        supportsCover = true,
        supportsTags = false,
        supportsVisibility = true,
        defaultAspectRatio = "9:16"
    ),
    FACEBOOK(
        id = "facebook",
        displayName = "Facebook",
        brandColor = ColorFacebook,
        maxChars = 63206,
        charWarningThreshold = 10000,
        maxHashtags = 20,
        maxMediaCount = 10,
        supportsTitle = false,
        supportsFirstComment = true,
        supportsCover = false,
        supportsTags = false,
        supportsVisibility = true,
        defaultAspectRatio = "16:9"
    ),
    X_TWITTER(
        id = "x_twitter",
        displayName = "X (Twitter)",
        brandColor = ColorXTwitter,
        maxChars = 280,
        charWarningThreshold = 250,
        maxHashtags = 5,
        maxMediaCount = 4,
        supportsTitle = false,
        supportsFirstComment = false,
        supportsCover = false,
        supportsTags = false,
        supportsVisibility = false,
        defaultAspectRatio = "16:9"
    ),
    LINKEDIN(
        id = "linkedin",
        displayName = "LinkedIn",
        brandColor = ColorLinkedIn,
        maxChars = 3000,
        charWarningThreshold = 2800,
        maxHashtags = 10,
        maxMediaCount = 9,
        supportsTitle = true,
        supportsFirstComment = false,
        supportsCover = false,
        supportsTags = false,
        supportsVisibility = true,
        defaultAspectRatio = "1:1"
    ),
    PINTEREST(
        id = "pinterest",
        displayName = "Pinterest",
        brandColor = ColorPinterest,
        maxChars = 500,
        charWarningThreshold = 450,
        maxHashtags = 10,
        maxMediaCount = 1,
        supportsTitle = true,
        supportsFirstComment = false,
        supportsCover = false,
        supportsTags = false,
        supportsVisibility = false,
        defaultAspectRatio = "2:3"
    );

    companion object {
        fun fromId(id: String): SocialPlatform =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: INSTAGRAM
    }
}
