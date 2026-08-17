package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class PostStatus(
    val displayName: String,
    val color: Color
) {
    DRAFT("Draft", StatusDraft),
    READY("Ready", StatusReady),
    SCHEDULED("Scheduled", StatusScheduled),
    PUBLISHING("Publishing...", StatusPublishing),
    PUBLISHED("Published", StatusPublished),
    FAILED("Failed", StatusFailed);

    companion object {
        fun fromString(value: String): PostStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: DRAFT
    }
}
