package com.example.data.local

import androidx.room.*
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatform
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE status = :status ORDER BY createdAt DESC")
    fun getPostsByStatus(status: PostStatus): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getPostById(id: Long): PostEntity?

    @Query("SELECT * FROM posts WHERE id = :id")
    fun getPostByIdFlow(id: Long): Flow<PostEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity): Long

    @Update
    suspend fun updatePost(post: PostEntity)

    @Delete
    suspend fun deletePost(post: PostEntity)

    @Query("DELETE FROM posts WHERE id = :id")
    suspend fun deletePostById(id: Long)

    @Query("SELECT * FROM post_versions WHERE postId = :postId")
    fun getVersionsForPost(postId: Long): Flow<List<PostVersionEntity>>

    @Query("SELECT * FROM post_versions WHERE postId = :postId")
    suspend fun getVersionsForPostList(postId: Long): List<PostVersionEntity>

    @Query("SELECT * FROM post_versions WHERE postId = :postId AND platform = :platform LIMIT 1")
    suspend fun getVersionForPlatform(postId: Long, platform: SocialPlatform): PostVersionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: PostVersionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersions(versions: List<PostVersionEntity>)

    @Query("DELETE FROM post_versions WHERE postId = :postId")
    suspend fun deleteVersionsForPost(postId: Long)

    @Query("SELECT COUNT(*) FROM posts")
    fun getPostsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM posts WHERE status = :status")
    fun getPostsCountByStatus(status: PostStatus): Flow<Int>
}

@Dao
interface SocialAccountDao {
    @Query("SELECT * FROM social_accounts")
    fun getAllAccounts(): Flow<List<SocialAccountEntity>>

    @Query("SELECT * FROM social_accounts WHERE isConnected = 1")
    fun getConnectedAccounts(): Flow<List<SocialAccountEntity>>

    @Query("SELECT * FROM social_accounts WHERE platform = :platform LIMIT 1")
    suspend fun getAccountByPlatform(platform: SocialPlatform): SocialAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: SocialAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<SocialAccountEntity>)

    @Update
    suspend fun updateAccount(account: SocialAccountEntity)

    @Query("UPDATE social_accounts SET isConnected = :connected WHERE id = :id")
    suspend fun setConnected(id: String, connected: Boolean)
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY usageCount DESC, id DESC")
    fun getAllTemplates(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM templates WHERE category = :category")
    fun getTemplatesByCategory(category: String): Flow<List<TemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<TemplateEntity>)

    @Update
    suspend fun updateTemplate(template: TemplateEntity)

    @Delete
    suspend fun deleteTemplate(template: TemplateEntity)

    @Query("UPDATE templates SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementUsage(id: Long)
}

@Dao
interface HashtagDao {
    @Query("SELECT * FROM hashtag_groups ORDER BY usageCount DESC, id DESC")
    fun getAllGroups(): Flow<List<HashtagGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: HashtagGroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<HashtagGroupEntity>)

    @Update
    suspend fun updateGroup(group: HashtagGroupEntity)

    @Delete
    suspend fun deleteGroup(group: HashtagGroupEntity)

    @Query("UPDATE hashtag_groups SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementUsage(id: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_library ORDER BY createdAt DESC")
    fun getAllMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_library WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavorites(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_library WHERE folder = :folder ORDER BY createdAt DESC")
    fun getMediaByFolder(folder: String): Flow<List<MediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaList(mediaList: List<MediaEntity>)

    @Update
    suspend fun updateMedia(media: MediaEntity)

    @Delete
    suspend fun deleteMedia(media: MediaEntity)

    @Query("UPDATE media_library SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Long, fav: Boolean)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 30): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<ActivityLogEntity>)
}
