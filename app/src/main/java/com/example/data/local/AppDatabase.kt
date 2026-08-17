package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.MediaType
import com.example.data.model.PostStatus
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.data.model.VisibilityType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PostEntity::class,
        PostVersionEntity::class,
        SocialAccountEntity::class,
        TemplateEntity::class,
        HashtagGroupEntity::class,
        NotificationEntity::class,
        MediaEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun socialAccountDao(): SocialAccountDao
    abstract fun templateDao(): TemplateDao
    abstract fun hashtagDao(): HashtagDao
    abstract fun notificationDao(): NotificationDao
    abstract fun mediaDao(): MediaDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "multipost_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getDatabase(context)
                seedDatabase(database)
            }
        }

        private suspend fun seedDatabase(db: AppDatabase) {
            // 1. Seed Social Accounts
            val accounts = listOf(
                SocialAccountEntity(
                    id = "instagram_creator",
                    platform = SocialPlatform.INSTAGRAM,
                    accountName = "Alex Rivera",
                    handle = "@alex_creates",
                    isConnected = true,
                    followersCount = 48200
                ),
                SocialAccountEntity(
                    id = "youtube_main",
                    platform = SocialPlatform.YOUTUBE,
                    accountName = "Alex Rivera Tech",
                    handle = "@AlexRiveraTech",
                    isConnected = true,
                    followersCount = 125000
                ),
                SocialAccountEntity(
                    id = "tiktok_viral",
                    platform = SocialPlatform.TIKTOK,
                    accountName = "alex_rivera",
                    handle = "@alex_rivera",
                    isConnected = true,
                    followersCount = 89400
                ),
                SocialAccountEntity(
                    id = "x_twitter_feed",
                    platform = SocialPlatform.X_TWITTER,
                    accountName = "Alex Rivera",
                    handle = "@alexrivera_dev",
                    isConnected = true,
                    followersCount = 31200
                ),
                SocialAccountEntity(
                    id = "linkedin_pro",
                    platform = SocialPlatform.LINKEDIN,
                    accountName = "Alex Rivera",
                    handle = "alex-rivera-creator",
                    isConnected = true,
                    followersCount = 18600
                ),
                SocialAccountEntity(
                    id = "facebook_page",
                    platform = SocialPlatform.FACEBOOK,
                    accountName = "Alex Rivera Official",
                    handle = "@alexriveraofficial",
                    isConnected = false,
                    followersCount = 12400
                ),
                SocialAccountEntity(
                    id = "pinterest_pins",
                    platform = SocialPlatform.PINTEREST,
                    accountName = "Alex Rivera Studios",
                    handle = "@alexcreatespins",
                    isConnected = true,
                    followersCount = 7800
                )
            )
            db.socialAccountDao().insertAccounts(accounts)

            // 2. Seed Media Library
            val mediaItems = listOf(
                MediaEntity(
                    uri = "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_creator_workspace",
                    name = "Creator Workspace Setup 4K",
                    type = MediaType.IMAGE,
                    sizeBytes = 2450000,
                    aspectRatio = "16:9",
                    folder = "Setups",
                    tags = listOf("desk", "lighting", "productivity"),
                    isFavorite = true
                ),
                MediaEntity(
                    uri = "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_abstract_gradient",
                    name = "Cyberpunk Sphere Design",
                    type = MediaType.IMAGE,
                    sizeBytes = 1890000,
                    aspectRatio = "1:1",
                    folder = "Graphics",
                    tags = listOf("3d", "render", "gradient"),
                    isFavorite = true
                ),
                MediaEntity(
                    uri = "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_neon_vertical",
                    name = "Vertical Neon City Reel Cut",
                    type = MediaType.VIDEO,
                    sizeBytes = 8540000,
                    aspectRatio = "9:16",
                    folder = "Reels",
                    tags = listOf("city", "cyberpunk", "reels", "short"),
                    isFavorite = true
                )
            )
            db.mediaDao().insertMediaList(mediaItems)

            // 3. Seed Posts & Versions
            val now = System.currentTimeMillis()
            val hour = 3600000L
            val day = 86400000L

            // Post 1: Published High Performer
            val post1Id = db.postDao().insertPost(
                PostEntity(
                    title = "10 Productivity Rules That 10x'd My Creator Workflow",
                    baseCaption = "Most creators burn out trying to post manually everywhere every day. Here is the exact system and batching workflow that saved me 25 hours every single week.",
                    baseHashtags = listOf("productivity", "creatorlife", "solopreneur", "contentcreator", "automation"),
                    mentions = listOf("@techdigest"),
                    firstComment = "Drop your biggest creator bottleneck in the comments and I'll send my free Notion template! 👇",
                    location = "San Francisco, CA",
                    selectedPlatforms = listOf(SocialPlatform.INSTAGRAM, SocialPlatform.X_TWITTER, SocialPlatform.LINKEDIN, SocialPlatform.YOUTUBE),
                    mediaUris = listOf("android.resource://com.aistudio.multipost.kxmpzq/drawable/media_creator_workspace"),
                    mediaType = "IMAGE",
                    status = PostStatus.PUBLISHED,
                    createdAt = now - (3 * day),
                    publishedAt = now - (3 * day) + 2000,
                    viewsCount = 42800,
                    likesCount = 3840,
                    commentsCount = 412,
                    sharesCount = 680,
                    savesCount = 1290
                )
            )
            db.postDao().insertVersions(
                listOf(
                    PostVersionEntity(
                        postId = post1Id,
                        platform = SocialPlatform.INSTAGRAM,
                        customCaption = "Most creators burn out trying to post manually everywhere every day.\n\nHere is the exact batching system that saved me 25 hours each week. Swipe through the breakdown! 👉\n\nSave this for your next planning session. ✨",
                        customHashtags = listOf("creatorlife", "contentstrategy", "productivityhacks", "instagramgrowth", "creativebusiness"),
                        postType = PostType.CAROUSEL,
                        customFirstComment = "Get the Notion template linked in bio! 🚀",
                        isCustomized = true
                    ),
                    PostVersionEntity(
                        postId = post1Id,
                        platform = SocialPlatform.X_TWITTER,
                        customCaption = "How I stopped burning out and saved 25 hrs/week producing multi-platform content 🧵👇\n\n1/ Batch everything in single sessions\n2/ Adapt 1 core idea per platform\n3/ Schedule in advance",
                        customHashtags = listOf("buildinpublic", "creator"),
                        isCustomized = true
                    ),
                    PostVersionEntity(
                        postId = post1Id,
                        platform = SocialPlatform.LINKEDIN,
                        customTitle = "The Systems Mindset Behind Scalable Content Creation",
                        customCaption = "As creative entrepreneurs, our greatest asset is leverage.\n\nToo many founders treat social media distribution as an afterthought rather than a repeatable engineering pipeline.\n\nHere are the 3 structural shifts that transformed my creative output:",
                        customHashtags = listOf("leadership", "productivity", "contentstrategy", "entrepreneurship"),
                        visibility = VisibilityType.PUBLIC,
                        isCustomized = true
                    ),
                    PostVersionEntity(
                        postId = post1Id,
                        platform = SocialPlatform.YOUTUBE,
                        customTitle = "How I Save 25 Hours A Week Making Content (Full System)",
                        customCaption = "In this breakdown, Alex Rivera walks through the exact automated multi-posting workflow used to publish consistently across 6 networks without burning out.",
                        customTags = listOf("productivity", "creator business", "content creator workflow", "how to scale content"),
                        visibility = VisibilityType.PUBLIC,
                        isCustomized = true
                    )
                )
            )

            // Post 2: Scheduled Post
            val post2Id = db.postDao().insertPost(
                PostEntity(
                    title = "Building in Public: MultiPost v2.0 Architecture Sneak Peek",
                    baseCaption = "Behind the scenes of our upcoming AI adaptation engine. Real-time token optimization + adaptive aspect ratio previews for 7 networks at once.",
                    baseHashtags = listOf("buildinpublic", "saas", "tech", "indiehackers", "mobiledev"),
                    selectedPlatforms = listOf(SocialPlatform.X_TWITTER, SocialPlatform.LINKEDIN, SocialPlatform.TIKTOK),
                    mediaUris = listOf("android.resource://com.aistudio.multipost.kxmpzq/drawable/media_abstract_gradient"),
                    mediaType = "IMAGE",
                    status = PostStatus.SCHEDULED,
                    createdAt = now - (2 * hour),
                    scheduledAt = now + (18 * hour),
                    timeZone = "PST"
                )
            )
            db.postDao().insertVersions(
                listOf(
                    PostVersionEntity(
                        postId = post2Id,
                        platform = SocialPlatform.X_TWITTER,
                        customCaption = "Sneak peek of our real-time multi-platform adaptation engine in MultiPost v2.0 ⚡\n\nOne click turns a long breakdown into an X thread, IG carousel, and YouTube script.\n\nDropping tomorrow! 🚀",
                        customHashtags = listOf("buildinpublic", "saas", "indiehackers"),
                        isCustomized = true
                    ),
                    PostVersionEntity(
                        postId = post2Id,
                        platform = SocialPlatform.LINKEDIN,
                        customTitle = "Engineering a Zero-Latency Content Adaptation Pipeline",
                        customCaption = "Why do most social media management tools feel clunky?\n\nWe spent the last 6 months redesigning the multi-platform publishing experience from first principles. Here is an architectural deep dive into MultiPost:",
                        customHashtags = listOf("softwareengineering", "tech", "saas", "productdesign"),
                        visibility = VisibilityType.PUBLIC,
                        isCustomized = true
                    ),
                    PostVersionEntity(
                        postId = post2Id,
                        platform = SocialPlatform.TIKTOK,
                        customCaption = "Showcasing the new UI we spent 6 months building 🚀 What feature should we add next?",
                        customHashtags = listOf("tech", "coder", "startup", "appdev", "viral"),
                        postType = PostType.REEL_SHORT,
                        visibility = VisibilityType.PUBLIC,
                        isCustomized = true
                    )
                )
            )

            // Post 3: Ready to Schedule
            val post3Id = db.postDao().insertPost(
                PostEntity(
                    title = "5 Mistakes Every New Video Creator Makes",
                    baseCaption = "Audio quality > Video quality. Hook in 2 seconds. Don't ramble. Master one platform first. Consistency beats intensity.",
                    baseHashtags = listOf("videotips", "youtubecreators", "tiktoktips", "reelsgrowth"),
                    selectedPlatforms = listOf(SocialPlatform.YOUTUBE, SocialPlatform.TIKTOK, SocialPlatform.INSTAGRAM),
                    mediaUris = listOf("android.resource://com.aistudio.multipost.kxmpzq/drawable/media_neon_vertical"),
                    mediaType = "VIDEO",
                    status = PostStatus.READY,
                    createdAt = now - (5 * hour),
                    scheduledAt = now + (36 * hour)
                )
            )

            // Post 4: Draft Post
            val post4Id = db.postDao().insertPost(
                PostEntity(
                    title = "Monthly Studio Tour & Gear List (Draft)",
                    baseCaption = "Drafting our updated studio gear breakdown: cameras, lighting grids, audio interfaces, and cable management hacks.",
                    baseHashtags = listOf("studiotour", "creatorgear", "techsetup"),
                    selectedPlatforms = listOf(SocialPlatform.YOUTUBE, SocialPlatform.INSTAGRAM),
                    mediaUris = emptyList(),
                    status = PostStatus.DRAFT,
                    createdAt = now - (1 * day)
                )
            )

            // 4. Seed Hashtag Groups
            val hashtagGroups = listOf(
                HashtagGroupEntity(
                    name = "Tech & SaaS",
                    tags = listOf("tech", "saas", "software", "innovation", "startup", "buildinpublic", "ai", "coding"),
                    category = "Tech",
                    usageCount = 42,
                    colorHex = "#6366F1"
                ),
                HashtagGroupEntity(
                    name = "Creator Growth",
                    tags = listOf("creatorlife", "contentcreator", "growthstrategy", "socialmediamarketing", "reelsgrowth", "youtubetips"),
                    category = "Marketing",
                    usageCount = 38,
                    colorHex = "#A855F7"
                ),
                HashtagGroupEntity(
                    name = "Productivity & Focus",
                    tags = listOf("productivity", "deepwork", "workflow", "timeblocking", "habits", "mindset", "solopreneur"),
                    category = "Lifestyle",
                    usageCount = 29,
                    colorHex = "#00E5FF"
                ),
                HashtagGroupEntity(
                    name = "Viral Hooks & Reels",
                    tags = listOf("viral", "trending", "explorepage", "fyp", "reels", "shortvideo", "contentstrategy"),
                    category = "Viral",
                    usageCount = 51,
                    colorHex = "#FF3366"
                )
            )
            db.hashtagDao().insertGroups(hashtagGroups)

            // 5. Seed Templates
            val templates = listOf(
                TemplateEntity(
                    title = "High-Converting Carousel Breakdown",
                    category = "Education",
                    platforms = listOf(SocialPlatform.INSTAGRAM, SocialPlatform.LINKEDIN),
                    captionTemplate = "📌 [NUMBER] things I wish I knew before [GOAL]:\n\n1. [KEY POINT 1]\n2. [KEY POINT 2]\n3. [KEY POINT 3]\n\n👉 Swipe for the actionable step-by-step framework.\n\nSave this for later! ✨",
                    hashtagsTemplate = listOf("education", "tips", "growth", "framework", "actionable"),
                    firstCommentTemplate = "Which point resonates most with you? Let me know below! 👇",
                    usageCount = 34
                ),
                TemplateEntity(
                    title = "Viral X/Twitter Thread Starter",
                    category = "Threads",
                    platforms = listOf(SocialPlatform.X_TWITTER, SocialPlatform.LINKEDIN),
                    captionTemplate = "Most people think [COMMON MISCONCEPTION].\n\nThey're wrong.\n\nHere is how [SUBJECT] actually works (and what to do instead) 🧵👇",
                    hashtagsTemplate = listOf("thread", "insights", "breakdown"),
                    usageCount = 28
                ),
                TemplateEntity(
                    title = "YouTube Video / Short Announcement",
                    category = "Video",
                    platforms = listOf(SocialPlatform.YOUTUBE, SocialPlatform.TIKTOK, SocialPlatform.INSTAGRAM),
                    captionTemplate = "🚨 NEW VIDEO: [CATCHY TITLE]!\n\nIn this episode we uncover [HOOK/BENEFIT]. Link in bio or description to watch the full breakdown.\n\nLet me know what you think in the comments! 👇",
                    hashtagsTemplate = listOf("newvideo", "creator", "youtube", "premiere"),
                    usageCount = 19
                ),
                TemplateEntity(
                    title = "Product Launch & Milestone Announcement",
                    category = "Launch",
                    platforms = listOf(SocialPlatform.INSTAGRAM, SocialPlatform.X_TWITTER, SocialPlatform.LINKEDIN, SocialPlatform.FACEBOOK),
                    captionTemplate = "🚀 We're thrilled to officially launch [PRODUCT/FEATURE NAME]!\n\nAfter [TIMEFRAME] of development and feedback from our community, it's finally here.\n\nHere is everything new:\n• [FEATURE 1]\n• [FEATURE 2]\n• [FEATURE 3]\n\nTry it now: [LINK]",
                    hashtagsTemplate = listOf("launch", "milestone", "startup", "producthunt", "tech"),
                    usageCount = 15
                )
            )
            db.templateDao().insertTemplates(templates)

            // 6. Seed Notifications
            val notifications = listOf(
                NotificationEntity(
                    title = "Post Published Successfully 🚀",
                    message = "'10 Productivity Rules That 10x'd My Creator Workflow' is now live on Instagram, X, LinkedIn, and YouTube.",
                    type = "PUBLISHED",
                    timestamp = now - (3 * day) + 2000,
                    isRead = true,
                    relatedPostId = post1Id
                ),
                NotificationEntity(
                    title = "Scheduled Queue Reminder ⏰",
                    message = "'Building in Public: MultiPost v2.0 Architecture' is scheduled to publish in 18 hours.",
                    type = "SCHEDULED",
                    timestamp = now - (1 * hour),
                    isRead = false,
                    relatedPostId = post2Id
                ),
                NotificationEntity(
                    title = "Weekly Performance Spike 📈",
                    message = "Your total views crossed 120k this week! Engagement rate is up +18.4% across connected channels.",
                    type = "SYSTEM",
                    timestamp = now - (6 * hour),
                    isRead = false
                ),
                NotificationEntity(
                    title = "TikTok Token Refreshed ✅",
                    message = "TikTok OAuth authentication token has been renewed for 30 days.",
                    type = "ACCOUNT",
                    timestamp = now - (1 * day),
                    isRead = true
                )
            )
            db.notificationDao().insertNotifications(notifications)

            // 7. Seed Activity Logs
            val activityLogs = listOf(
                ActivityLogEntity(
                    action = "MULTI_PUBLISH_SUCCESS",
                    details = "Published to 4 platforms simultaneously (IG, X, LinkedIn, YT)",
                    platform = SocialPlatform.INSTAGRAM,
                    timestamp = now - (3 * day) + 2000,
                    status = "SUCCESS"
                ),
                ActivityLogEntity(
                    action = "AI_SMART_ADAPTATION",
                    details = "Adapted base post into 4 tailored platform variants with character optimizations",
                    platform = SocialPlatform.X_TWITTER,
                    timestamp = now - (2 * hour),
                    status = "SUCCESS"
                ),
                ActivityLogEntity(
                    action = "SCHEDULE_POST",
                    details = "Scheduled MultiPost v2.0 sneak peek for tomorrow 09:00 AM PST",
                    platform = null,
                    timestamp = now - (2 * hour),
                    status = "SUCCESS"
                ),
                ActivityLogEntity(
                    action = "MEDIA_UPLOADED",
                    details = "Uploaded 'Creator Workspace Setup 4K' (2.45 MB)",
                    platform = null,
                    timestamp = now - (4 * day),
                    status = "SUCCESS"
                )
            )
            db.activityLogDao().insertLogs(activityLogs)
        }
    }
}
