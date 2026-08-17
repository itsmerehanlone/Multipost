package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.PostStatus
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.data.model.VisibilityType

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val baseCaption: String = "",
    val baseHashtags: List<String> = emptyList(),
    val mentions: List<String> = emptyList(),
    val firstComment: String = "",
    val location: String = "",
    val selectedPlatforms: List<SocialPlatform> = listOf(SocialPlatform.INSTAGRAM, SocialPlatform.X_TWITTER),
    val mediaUris: List<String> = emptyList(),
    val mediaType: String = "IMAGE", // IMAGE or VIDEO
    val status: PostStatus = PostStatus.DRAFT,
    val createdAt: Long = System.currentTimeMillis(),
    val scheduledAt: Long? = null,
    val publishedAt: Long? = null,
    val failureReason: String? = null,
    val timeZone: String = "UTC",
    // Performance analytics (for published posts)
    val viewsCount: Long = 0,
    val likesCount: Long = 0,
    val commentsCount: Long = 0,
    val sharesCount: Long = 0,
    val savesCount: Long = 0
)

@Entity(
    tableName = "post_versions",
    foreignKeys = [
        ForeignKey(
            entity = PostEntity::class,
            parentColumns = ["id"],
            childColumns = ["postId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("postId")]
)
data class PostVersionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val postId: Long,
    val platform: SocialPlatform,
    val customTitle: String = "",
    val customCaption: String = "",
    val customHashtags: List<String> = emptyList(),
    val postType: PostType = PostType.FEED,
    val visibility: VisibilityType = VisibilityType.PUBLIC,
    val coverUri: String? = null,
    val customTags: List<String> = emptyList(),
    val customFirstComment: String = "",
    val isCustomized: Boolean = false
)
