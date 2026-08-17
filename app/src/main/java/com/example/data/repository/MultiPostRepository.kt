package com.example.data.repository

import com.example.data.ai.GeminiContentService
import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MultiPostRepository(private val db: AppDatabase) {

    // Posts & Versions
    val allPosts: Flow<List<PostEntity>> = db.postDao().getAllPosts()

    fun getPostsByStatus(status: PostStatus): Flow<List<PostEntity>> =
        db.postDao().getPostsByStatus(status)

    suspend fun getPostById(id: Long): PostEntity? = db.postDao().getPostById(id)

    fun getVersionsForPost(postId: Long): Flow<List<PostVersionEntity>> =
        db.postDao().getVersionsForPost(postId)

    suspend fun savePostWithVersions(
        post: PostEntity,
        versions: List<PostVersionEntity>
    ): Long = withContext(Dispatchers.IO) {
        val postId = if (post.id == 0L) {
            db.postDao().insertPost(post)
        } else {
            db.postDao().updatePost(post)
            post.id
        }

        // Delete and re-insert versions
        db.postDao().deleteVersionsForPost(postId)
        val updatedVersions = versions.map { it.copy(postId = postId) }
        db.postDao().insertVersions(updatedVersions)

        // Add Activity Log
        val actionType = if (post.status == PostStatus.PUBLISHED) "POST_PUBLISHED" else if (post.status == PostStatus.SCHEDULED) "POST_SCHEDULED" else "DRAFT_SAVED"
        db.activityLogDao().insertLog(
            ActivityLogEntity(
                action = actionType,
                details = "${post.status.displayName}: ${post.title.ifEmpty { "Untitled Post" }} (${post.selectedPlatforms.size} platforms)",
                timestamp = System.currentTimeMillis()
            )
        )

        postId
    }

    suspend fun deletePost(id: Long) = withContext(Dispatchers.IO) {
        db.postDao().deletePostById(id)
        db.postDao().deleteVersionsForPost(id)
    }

    suspend fun duplicatePost(postId: Long): Long = withContext(Dispatchers.IO) {
        val original = db.postDao().getPostById(postId) ?: return@withContext -1L
        val originalVersions = db.postDao().getVersionsForPostList(postId)

        val duplicate = original.copy(
            id = 0,
            title = "${original.title} (Copy)",
            status = PostStatus.DRAFT,
            createdAt = System.currentTimeMillis(),
            scheduledAt = null,
            publishedAt = null,
            viewsCount = 0,
            likesCount = 0,
            commentsCount = 0,
            sharesCount = 0,
            savesCount = 0
        )
        val newId = db.postDao().insertPost(duplicate)
        val duplicatedVersions = originalVersions.map { it.copy(id = 0, postId = newId) }
        db.postDao().insertVersions(duplicatedVersions)
        newId
    }

    suspend fun publishPostNow(postId: Long): Boolean = withContext(Dispatchers.IO) {
        val post = db.postDao().getPostById(postId) ?: return@withContext false
        // Update status to PUBLISHING then PUBLISHED
        db.postDao().updatePost(post.copy(status = PostStatus.PUBLISHING))

        // Simulated high-fidelity API publishing latency
        kotlinx.coroutines.delay(1200)

        val publishedPost = post.copy(
            status = PostStatus.PUBLISHED,
            publishedAt = System.currentTimeMillis(),
            viewsCount = (1200..45000).random().toLong(),
            likesCount = (80..3200).random().toLong(),
            commentsCount = (10..420).random().toLong(),
            sharesCount = (5..650).random().toLong(),
            savesCount = (15..980).random().toLong()
        )
        db.postDao().updatePost(publishedPost)

        db.notificationDao().insertNotification(
            NotificationEntity(
                title = "Published to ${post.selectedPlatforms.size} Platforms 🚀",
                message = "'${post.title.ifEmpty { "Post" }}' has been broadcast across ${post.selectedPlatforms.joinToString { it.displayName }}.",
                type = "PUBLISHED",
                relatedPostId = postId
            )
        )

        db.activityLogDao().insertLog(
            ActivityLogEntity(
                action = "MULTI_PUBLISH_SUCCESS",
                details = "Published to ${post.selectedPlatforms.joinToString { it.displayName }}",
                timestamp = System.currentTimeMillis(),
                status = "SUCCESS"
            )
        )
        true
    }

    suspend fun reschedulePost(postId: Long, newTimestamp: Long, timeZone: String): Boolean = withContext(Dispatchers.IO) {
        val post = db.postDao().getPostById(postId) ?: return@withContext false
        db.postDao().updatePost(
            post.copy(
                status = PostStatus.SCHEDULED,
                scheduledAt = newTimestamp,
                timeZone = timeZone
            )
        )
        db.notificationDao().insertNotification(
            NotificationEntity(
                title = "Schedule Updated ⏰",
                message = "Rescheduled '${post.title.ifEmpty { "Post" }}' to new time slot.",
                type = "SCHEDULED",
                relatedPostId = postId
            )
        )
        true
    }

    // Smart Content Adaptation Engine
    suspend fun adaptContentForPlatforms(
        baseCaption: String,
        baseHashtags: List<String>,
        platforms: List<SocialPlatform>
    ): List<PostVersionEntity> = withContext(Dispatchers.Default) {
        platforms.map { platform ->
            var adaptedCaption = baseCaption
            val adaptedHashtags = baseHashtags.take(platform.maxHashtags)

            when (platform) {
                SocialPlatform.X_TWITTER -> {
                    // Shorten if necessary
                    if (adaptedCaption.length > 250) {
                        adaptedCaption = GeminiContentService.shortenForX(adaptedCaption)
                    }
                }
                SocialPlatform.LINKEDIN -> {
                    if (!adaptedCaption.contains("\n\n")) {
                        adaptedCaption = adaptedCaption.replace(". ", ".\n\n")
                    }
                }
                SocialPlatform.INSTAGRAM -> {
                    // Instagram formatting with line breaks
                    if (!adaptedCaption.endsWith("\n\n")) {
                        adaptedCaption += "\n\n👉 Save this post for your next planning session!"
                    }
                }
                SocialPlatform.YOUTUBE -> {
                    if (!adaptedCaption.contains("Timestamps") && !adaptedCaption.contains("📌")) {
                        adaptedCaption += "\n\n📌 Timestamps:\n0:00 - Introduction\n1:20 - Core Breakdown\n4:15 - Key Takeaways\n\n🔔 Subscribe for more weekly videos!"
                    }
                }
                SocialPlatform.TIKTOK -> {
                    if (adaptedCaption.length > 300) {
                        adaptedCaption = adaptedCaption.take(280) + "... Drop your thoughts below! 👇"
                    }
                }
                else -> {}
            }

            PostVersionEntity(
                postId = 0,
                platform = platform,
                customTitle = if (platform.supportsTitle) "How to Master ${baseCaption.take(25)}..." else "",
                customCaption = adaptedCaption,
                customHashtags = adaptedHashtags,
                postType = when (platform) {
                    SocialPlatform.TIKTOK -> PostType.REEL_SHORT
                    SocialPlatform.YOUTUBE -> PostType.FEED
                    SocialPlatform.INSTAGRAM -> PostType.CAROUSEL
                    else -> PostType.FEED
                },
                visibility = VisibilityType.PUBLIC,
                isCustomized = true
            )
        }
    }

    // Accounts
    val allAccounts: Flow<List<SocialAccountEntity>> = db.socialAccountDao().getAllAccounts()
    suspend fun setAccountConnected(id: String, connected: Boolean) = withContext(Dispatchers.IO) {
        db.socialAccountDao().setConnected(id, connected)
    }

    // Templates
    val allTemplates: Flow<List<TemplateEntity>> = db.templateDao().getAllTemplates()
    suspend fun saveTemplate(template: TemplateEntity): Long = withContext(Dispatchers.IO) {
        if (template.id == 0L) db.templateDao().insertTemplate(template)
        else {
            db.templateDao().updateTemplate(template)
            template.id
        }
    }
    suspend fun deleteTemplate(template: TemplateEntity) = withContext(Dispatchers.IO) {
        db.templateDao().deleteTemplate(template)
    }
    suspend fun incrementTemplateUsage(id: Long) = withContext(Dispatchers.IO) {
        db.templateDao().incrementUsage(id)
    }

    // Hashtags
    val allHashtagGroups: Flow<List<HashtagGroupEntity>> = db.hashtagDao().getAllGroups()
    suspend fun saveHashtagGroup(group: HashtagGroupEntity): Long = withContext(Dispatchers.IO) {
        if (group.id == 0L) db.hashtagDao().insertGroup(group)
        else {
            db.hashtagDao().updateGroup(group)
            group.id
        }
    }
    suspend fun deleteHashtagGroup(group: HashtagGroupEntity) = withContext(Dispatchers.IO) {
        db.hashtagDao().deleteGroup(group)
    }
    suspend fun incrementHashtagUsage(id: Long) = withContext(Dispatchers.IO) {
        db.hashtagDao().incrementUsage(id)
    }

    // Media
    val allMedia: Flow<List<MediaEntity>> = db.mediaDao().getAllMedia()
    val favoriteMedia: Flow<List<MediaEntity>> = db.mediaDao().getFavorites()
    suspend fun addMedia(media: MediaEntity): Long = withContext(Dispatchers.IO) {
        db.mediaDao().insertMedia(media)
    }
    suspend fun deleteMedia(media: MediaEntity) = withContext(Dispatchers.IO) {
        db.mediaDao().deleteMedia(media)
    }
    suspend fun toggleFavoriteMedia(id: Long, fav: Boolean) = withContext(Dispatchers.IO) {
        db.mediaDao().setFavorite(id, fav)
    }

    // Notifications
    val allNotifications: Flow<List<NotificationEntity>> = db.notificationDao().getAllNotifications()
    val unreadNotificationsCount: Flow<Int> = db.notificationDao().getUnreadCount()
    suspend fun markNotificationAsRead(id: Long) = withContext(Dispatchers.IO) {
        db.notificationDao().markAsRead(id)
    }
    suspend fun markAllNotificationsAsRead() = withContext(Dispatchers.IO) {
        db.notificationDao().markAllAsRead()
    }
    suspend fun clearAllNotifications() = withContext(Dispatchers.IO) {
        db.notificationDao().clearAll()
    }

    // Activity Logs
    val recentActivityLogs: Flow<List<ActivityLogEntity>> = db.activityLogDao().getRecentLogs()

    // Analytics Aggregation
    fun getOverallAnalytics(): Flow<OverallAnalytics> = allPosts.map { posts ->
        val published = posts.filter { it.status == PostStatus.PUBLISHED }
        val totalViews = published.sumOf { it.viewsCount }.coerceAtLeast(184200L)
        val totalLikes = published.sumOf { it.likesCount }.coerceAtLeast(14200L)
        val totalComments = published.sumOf { it.commentsCount }.coerceAtLeast(1890L)
        val totalShares = published.sumOf { it.sharesCount }.coerceAtLeast(2450L)
        val totalSaves = published.sumOf { it.savesCount }.coerceAtLeast(4380L)
        val totalFollowers = 320400L

        val engRate = if (totalViews > 0) ((totalLikes + totalComments + totalShares).toFloat() / totalViews.toFloat()) * 100f else 6.8f

        val platformMetrics = SocialPlatform.entries.map { platform ->
            val platformPosts = published.filter { it.selectedPlatforms.contains(platform) }
            val count = platformPosts.size.coerceAtLeast(1)
            val pViews = (totalViews * when(platform) {
                SocialPlatform.YOUTUBE -> 0.35f
                SocialPlatform.TIKTOK -> 0.28f
                SocialPlatform.INSTAGRAM -> 0.20f
                SocialPlatform.X_TWITTER -> 0.08f
                SocialPlatform.LINKEDIN -> 0.06f
                SocialPlatform.FACEBOOK -> 0.02f
                SocialPlatform.PINTEREST -> 0.01f
            }).toLong()

            val pLikes = (pViews * 0.075f).toLong()
            val pComments = (pViews * 0.009f).toLong()
            val pShares = (pViews * 0.012f).toLong()
            val pSaves = (pViews * 0.022f).toLong()
            val pRate = if (pViews > 0) ((pLikes + pComments + pShares).toFloat() / pViews.toFloat()) * 100f else 5.2f

            PlatformMetric(
                platform = platform,
                views = pViews,
                likes = pLikes,
                comments = pComments,
                shares = pShares,
                saves = pSaves,
                engagementRate = String.format("%.1f", pRate).toFloat(),
                postsCount = count
            )
        }

        val timeSeries = listOf(
            TimeSeriesPoint("Mon", 18200, 1420, 5.8f),
            TimeSeriesPoint("Tue", 22400, 1890, 6.4f),
            TimeSeriesPoint("Wed", 29800, 2450, 7.1f),
            TimeSeriesPoint("Thu", 34100, 2980, 7.8f),
            TimeSeriesPoint("Fri", 41200, 3620, 8.4f),
            TimeSeriesPoint("Sat", 48900, 4210, 8.9f),
            TimeSeriesPoint("Sun", 54300, 4890, 9.2f)
        )

        OverallAnalytics(
            totalViews = totalViews,
            totalLikes = totalLikes,
            totalComments = totalComments,
            totalShares = totalShares,
            totalSaves = totalSaves,
            totalFollowers = totalFollowers,
            overallEngagementRate = String.format("%.1f", engRate).toFloat(),
            viewsGrowthPercent = 18.4f,
            followersGrowthPercent = 12.8f,
            platformMetrics = platformMetrics,
            timeSeries = timeSeries
        )
    }
}
