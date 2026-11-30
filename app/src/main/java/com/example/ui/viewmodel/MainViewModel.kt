
package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiContentService
import com.example.data.local.AppDatabase
import com.example.data.local.HashtagGroupEntity
import com.example.data.local.MediaEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PostEntity
import com.example.data.local.PostVersionEntity
import com.example.data.local.SocialAccountEntity
import com.example.data.local.TemplateEntity
import com.example.data.model.AuthState
import com.example.data.model.MediaType
import com.example.data.model.OverallAnalytics
import com.example.data.model.PostStatus
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.data.model.VisibilityType
import com.example.data.repository.AuthRepository
import com.example.data.repository.MultiPostRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)

    val repository = MultiPostRepository(db)

    val authRepository = AuthRepository()

    // Navigation & UI State
    private val _currentRoute = MutableStateFlow("auth")
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun navigateTo(route: String) {
        _currentRoute.value = route
    }

    fun showMessage(message: String) {
        _userMessage.value = message
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    // ==========================================
    // AUTHENTICATION
    // ==========================================

    val authState: StateFlow<AuthState> = authRepository.authState

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            val result = authRepository.login(email, password)

            showMessage(result.message)

            if (result.success &&
                authState.value is AuthState.Authenticated
            ) {
                navigateTo("dashboard")
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch {
            val result = authRepository.register(
                name,
                email,
                password
            )

            showMessage(result.message)

            if (result.success &&
                authState.value is AuthState.Authenticated
            ) {
                navigateTo("dashboard")
            }
        }
    }

    fun signOut() {
        authRepository.logout()
        navigateTo("auth")
    }

    // ==========================================
    // CORE DATA FLOWS
    // ==========================================

    val allPosts: StateFlow<List<PostEntity>> =
        repository.allPosts.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allAccounts: StateFlow<List<SocialAccountEntity>> =
        repository.allAccounts.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allTemplates: StateFlow<List<TemplateEntity>> =
        repository.allTemplates.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allHashtagGroups: StateFlow<List<HashtagGroupEntity>> =
        repository.allHashtagGroups.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allMedia: StateFlow<List<MediaEntity>> =
        repository.allMedia.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val notifications: StateFlow<List<NotificationEntity>> =
        repository.allNotifications.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val unreadNotificationsCount: StateFlow<Int> =
        repository.unreadNotificationsCount.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    val activityLogs =
        repository.recentActivityLogs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val analytics: StateFlow<OverallAnalytics?> =
        repository.getOverallAnalytics().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    // ==========================================
    // CONTENT CREATOR STATE
    // ==========================================

    var editingPostId = MutableStateFlow<Long?>(null)
    var creatorTitle = MutableStateFlow("")
    var creatorCaption = MutableStateFlow("")
    var creatorHashtags = MutableStateFlow<List<String>>(emptyList())
    var creatorMentions = MutableStateFlow<List<String>>(emptyList())
    var creatorFirstComment = MutableStateFlow("")
    var creatorLocation = MutableStateFlow("")

    var selectedPlatforms = MutableStateFlow(
        listOf(
            SocialPlatform.INSTAGRAM,
            SocialPlatform.X_TWITTER,
            SocialPlatform.LINKEDIN
        )
    )

    var attachedMediaUris = MutableStateFlow<List<String>>(emptyList())
    var creatorMediaType = MutableStateFlow("IMAGE")

    val platformVersions =
        MutableStateFlow<Map<SocialPlatform, PostVersionEntity>>(emptyMap())

    val activePreviewPlatform =
        MutableStateFlow(SocialPlatform.INSTAGRAM)

    val isAiGenerating = MutableStateFlow(false)

    fun togglePlatformSelection(platform: SocialPlatform) {
        val current = selectedPlatforms.value.toMutableList()

        if (current.contains(platform)) {
            if (current.size > 1) {
                current.remove(platform)
            } else {
                showMessage("Keep at least one platform selected")
            }
        } else {
            current.add(platform)
        }

        selectedPlatforms.value = current

        if (!current.contains(activePreviewPlatform.value) &&
            current.isNotEmpty()
        ) {
            activePreviewPlatform.value = current.first()
        }
    }

    fun addHashtagsToCreator(tags: List<String>) {
        val current = creatorHashtags.value.toMutableList()

        tags.forEach { tag ->
            val clean = tag.replace("#", "").trim()

            if (clean.isNotEmpty() && !current.contains(clean)) {
                current.add(clean)
            }
        }

        creatorHashtags.value = current
    }

    fun removeHashtag(tag: String) {
        creatorHashtags.value =
            creatorHashtags.value.filter { it != tag }
    }

    fun addMediaUri(uri: String, type: String = "IMAGE") {
        val current = attachedMediaUris.value.toMutableList()
        current.add(uri)
        attachedMediaUris.value = current
        creatorMediaType.value = type
    }

    fun removeMediaUri(index: Int) {
        val current = attachedMediaUris.value.toMutableList()

        if (index in current.indices) {
            current.removeAt(index)
            attachedMediaUris.value = current
        }
    }

    fun resetCreator() {
        editingPostId.value = null
        creatorTitle.value = ""
        creatorCaption.value = ""
        creatorHashtags.value = emptyList()
        creatorMentions.value = emptyList()
        creatorFirstComment.value = ""
        creatorLocation.value = ""

        selectedPlatforms.value = listOf(
            SocialPlatform.INSTAGRAM,
            SocialPlatform.X_TWITTER,
            SocialPlatform.LINKEDIN
        )

        attachedMediaUris.value = emptyList()
        creatorMediaType.value = "IMAGE"
        platformVersions.value = emptyMap()
        activePreviewPlatform.value = SocialPlatform.INSTAGRAM
    }

    fun loadPostForEditing(post: PostEntity) {
        viewModelScope.launch {
            editingPostId.value = post.id
            creatorTitle.value = post.title
            creatorCaption.value = post.baseCaption
            creatorHashtags.value = post.baseHashtags
            creatorMentions.value = post.mentions
            creatorFirstComment.value = post.firstComment
            creatorLocation.value = post.location
            selectedPlatforms.value = post.selectedPlatforms
            attachedMediaUris.value = post.mediaUris
            creatorMediaType.value = post.mediaType

            val versions = repository.getVersionsForPost(post.id).first()
            platformVersions.value = versions.associateBy { it.platform }

            if (post.selectedPlatforms.isNotEmpty()) {
                activePreviewPlatform.value = post.selectedPlatforms.first()
            }

            navigateTo("creator")
        }
    }

    fun applyTemplateToCreator(template: TemplateEntity) {
        creatorCaption.value = template.captionTemplate
        creatorHashtags.value = template.hashtagsTemplate
        creatorFirstComment.value = template.firstCommentTemplate
        selectedPlatforms.value = template.platforms

        if (template.platforms.isNotEmpty()) {
            activePreviewPlatform.value = template.platforms.first()
        }

        viewModelScope.launch {
            repository.incrementTemplateUsage(template.id)
        }

        navigateTo("creator")
        showMessage("Applied template: ${template.title}")
    }

    fun updatePlatformVersion(
        platform: SocialPlatform,
        customTitle: String = "",
        customCaption: String = "",
        customHashtags: List<String> = emptyList(),
        postType: PostType = PostType.FEED,
        visibility: VisibilityType = VisibilityType.PUBLIC,
        customFirstComment: String = ""
    ) {
        val currentMap = platformVersions.value.toMutableMap()

        currentMap[platform] = PostVersionEntity(
            postId = editingPostId.value ?: 0L,
            platform = platform,
            customTitle = customTitle,
            customCaption = customCaption,
            customHashtags = customHashtags,
            postType = postType,
            visibility = visibility,
            customFirstComment = customFirstComment,
            isCustomized = true
        )

        platformVersions.value = currentMap
    }

    // ==========================================
    // AI FEATURES
    // ==========================================

    fun runSmartAdaptation() {
        if (creatorCaption.value.isBlank()) {
            showMessage("Please write a base caption first")
            return
        }

        viewModelScope.launch {
            isAiGenerating.value = true

            try {
                val adapted = repository.adaptContentForPlatforms(
                    baseCaption = creatorCaption.value,
                    baseHashtags = creatorHashtags.value,
                    platforms = selectedPlatforms.value
                )

                platformVersions.value =
                    adapted.associateBy { it.platform }

                showMessage(
                    "Smart adapted for ${selectedPlatforms.value.size} platforms! ⚡"
                )
            } finally {
                isAiGenerating.value = false
            }
        }
    }

    fun runAiCaptionGeneration(topic: String, tone: String) {
        if (topic.isBlank()) return

        viewModelScope.launch {
            isAiGenerating.value = true

            try {
                val caption = GeminiContentService.generateCaption(
                    topic,
                    tone,
                    activePreviewPlatform.value
                )

                creatorCaption.value = caption

                val tags = GeminiContentService.generateHashtags(topic)
                creatorHashtags.value = tags

                showMessage("AI generated caption and tags! ✨")
            } finally {
                isAiGenerating.value = false
            }
        }
    }

    fun runAiShortenCaption() {
        if (creatorCaption.value.isBlank()) return

        viewModelScope.launch {
            isAiGenerating.value = true

            try {
                val shortened =
                    GeminiContentService.shortenForX(creatorCaption.value)

                creatorCaption.value = shortened
                showMessage("Shortened for optimal engagement! ✂️")
            } finally {
                isAiGenerating.value = false
            }
        }
    }

    fun runAiSuggestHashtags() {
        val seed =
            (creatorCaption.value + " " + creatorTitle.value).trim()

        if (seed.isBlank()) return

        viewModelScope.launch {
            isAiGenerating.value = true

            try {
                val tags = GeminiContentService.generateHashtags(seed)
                addHashtagsToCreator(tags)
                showMessage("Added ${tags.size} trending hashtags! 🏷️")
            } finally {
                isAiGenerating.value = false
            }
        }
    }

    // ==========================================
    // POST MANAGEMENT
    // ==========================================

    fun saveDraft() {
        viewModelScope.launch {
            val post = PostEntity(
                id = editingPostId.value ?: 0L,
                title = creatorTitle.value.ifEmpty {
                    "Draft: ${creatorCaption.value.take(25)}..."
                },
                baseCaption = creatorCaption.value,
                baseHashtags = creatorHashtags.value,
                mentions = creatorMentions.value,
                firstComment = creatorFirstComment.value,
                location = creatorLocation.value,
                selectedPlatforms = selectedPlatforms.value,
                mediaUris = attachedMediaUris.value,
                mediaType = creatorMediaType.value,
                status = PostStatus.DRAFT
            )

            val versionsList = selectedPlatforms.value.map { platform ->
                platformVersions.value[platform] ?: PostVersionEntity(
                    postId = post.id,
                    platform = platform,
                    customTitle = creatorTitle.value,
                    customCaption = creatorCaption.value,
                    customHashtags = creatorHashtags.value,
                    isCustomized = false
                )
            }

            val id = repository.savePostWithVersions(post, versionsList)
            editingPostId.value = id
            showMessage("Saved as Draft ✅")
        }
    }

    fun schedulePost(timestamp: Long, timeZone: String) {
        viewModelScope.launch {
            val post = PostEntity(
                id = editingPostId.value ?: 0L,
                title = creatorTitle.value.ifEmpty {
                    "Post: ${creatorCaption.value.take(25)}..."
                },
                baseCaption = creatorCaption.value,
                baseHashtags = creatorHashtags.value,
                mentions = creatorMentions.value,
                firstComment = creatorFirstComment.value,
                location = creatorLocation.value,
                selectedPlatforms = selectedPlatforms.value,
                mediaUris = attachedMediaUris.value,
                mediaType = creatorMediaType.value,
                status = PostStatus.SCHEDULED,
                scheduledAt = timestamp,
                timeZone = timeZone
            )

            val versionsList = selectedPlatforms.value.map { platform ->
                platformVersions.value[platform] ?: PostVersionEntity(
                    postId = post.id,
                    platform = platform,
                    customTitle = creatorTitle.value,
                    customCaption = creatorCaption.value,
                    customHashtags = creatorHashtags.value,
                    isCustomized = false
                )
            }

            repository.savePostWithVersions(post, versionsList)
            resetCreator()
            navigateTo("calendar")

            showMessage(
                "Scheduled across ${post.selectedPlatforms.size} platforms! ⏰"
            )
        }
    }

    fun publishNow() {
        if (creatorCaption.value.isBlank()) {
            showMessage("Please write content before publishing")
            return
        }

        viewModelScope.launch {
            val post = PostEntity(
                id = editingPostId.value ?: 0L,
                title = creatorTitle.value.ifEmpty {
                    "Post: ${creatorCaption.value.take(25)}..."
                },
                baseCaption = creatorCaption.value,
                baseHashtags = creatorHashtags.value,
                mentions = creatorMentions.value,
                firstComment = creatorFirstComment.value,
                location = creatorLocation.value,
                selectedPlatforms = selectedPlatforms.value,
                mediaUris = attachedMediaUris.value,
                mediaType = creatorMediaType.value,
                status = PostStatus.READY
            )

            val versionsList = selectedPlatforms.value.map { platform ->
                platformVersions.value[platform] ?: PostVersionEntity(
                    postId = post.id,
                    platform = platform,
                    customTitle = creatorTitle.value,
                    customCaption = creatorCaption.value,
                    customHashtags = creatorHashtags.value,
                    isCustomized = false
                )
            }

            val postId =
                repository.savePostWithVersions(post, versionsList)

            showMessage(
                "Broadcasting to ${selectedPlatforms.value.size} platforms..."
            )

            repository.publishPostNow(postId)
            resetCreator()
            navigateTo("dashboard")
            showMessage("Broadcast complete! 🎉")
        }
    }

    fun duplicatePost(postId: Long) {
        viewModelScope.launch {
            val newId = repository.duplicatePost(postId)
            if (newId > 0) {
                showMessage("Duplicated to drafts! 📋")
            }
        }
    }

    fun deletePost(postId: Long) {
        viewModelScope.launch {
            repository.deletePost(postId)
            showMessage("Post deleted 🗑️")
        }
    }

    fun publishExistingPost(postId: Long) {
        viewModelScope.launch {
            repository.publishPostNow(postId)
            showMessage("Post publishing requested.")
        }
    }

    fun rescheduleExistingPost(
        postId: Long,
        timestamp: Long,
        timeZone: String
    ) {
        viewModelScope.launch {
            repository.reschedulePost(postId, timestamp, timeZone)
            showMessage("Rescheduled post! ⏰")
        }
    }

    // ==========================================
    // PLATFORM CONNECTIONS
    // ==========================================

    fun togglePlatformConnection(
        accountId: String,
        currentConnected: Boolean
    ) {
        viewModelScope.launch {
            repository.setAccountConnected(accountId, !currentConnected)

            showMessage(
                if (!currentConnected)
                    "Platform connected securely! 🔗"
                else
                    "Disconnected"
            )
        }
    }

    // ==========================================
    // NOTIFICATIONS
    // ==========================================

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
            showMessage("All notifications marked as read")
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
            showMessage("Cleared notifications")
        }
    }
}
