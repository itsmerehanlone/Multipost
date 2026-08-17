package com.example.ui.screens.creator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.data.model.VisibilityType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ContentCreatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val title by viewModel.creatorTitle.collectAsState()
    val caption by viewModel.creatorCaption.collectAsState()
    val hashtags by viewModel.creatorHashtags.collectAsState()
    val firstComment by viewModel.creatorFirstComment.collectAsState()
    val location by viewModel.creatorLocation.collectAsState()
    val selectedPlatforms by viewModel.selectedPlatforms.collectAsState()
    val mediaUris by viewModel.attachedMediaUris.collectAsState()
    val mediaType by viewModel.creatorMediaType.collectAsState()
    val platformVersions by viewModel.platformVersions.collectAsState()
    val activePlatform by viewModel.activePreviewPlatform.collectAsState()
    val isAiGenerating by viewModel.isAiGenerating.collectAsState()

    var activeTab by remember { mutableStateOf("BASE") } // "BASE" or SocialPlatform.name
    var showScheduleDialog by remember { mutableStateOf(false) }
    var newTagInput by remember { mutableStateOf("") }
    var showAiIdeaDialog by remember { mutableStateOf(false) }
    var ideaNicheInput by remember { mutableStateOf("Tech & Productivity") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CONTENT STUDIO",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Create Post",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { viewModel.resetCreator() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Target Platforms Selector Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TARGET PLATFORMS (${selectedPlatforms.size} SELECTED)",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(SocialPlatform.entries) { platform ->
                        val isSelected = selectedPlatforms.contains(platform)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    if (isSelected) platform.brandColor.copy(alpha = 0.2f)
                                    else Color.White.copy(alpha = 0.03f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) platform.brandColor else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(100.dp)
                                )
                                .clickable { viewModel.togglePlatformSelection(platform) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            PlatformBadge(
                                platform = platform,
                                size = 18.dp,
                                showLabel = true,
                                isSelected = isSelected
                            )
                        }
                    }
                }
            }
        }

        // Media Upload Tray
        item {
            MediaUploaderView(
                mediaUris = mediaUris,
                mediaType = mediaType,
                onAddMediaClick = {
                    // Attach media asset from local sample gallery
                    val sampleAssets = listOf(
                        "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_creator_workspace",
                        "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_abstract_gradient",
                        "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_neon_vertical"
                    )
                    val nextAsset = sampleAssets[(mediaUris.size) % sampleAssets.size]
                    viewModel.addMediaUri(nextAsset, if (nextAsset.contains("vertical")) "VIDEO" else "IMAGE")
                },
                onRemoveMedia = { index -> viewModel.removeMediaUri(index) }
            )
        }

        // Smart Content Adaptation Bar (AI Assistant Action Strip)
        item {
            SleekCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                backgroundColor = Color(0xFF6366F1).copy(alpha = 0.08f),
                borderColor = Color(0xFF6366F1).copy(alpha = 0.25f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = BrandAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Smart Adaptation Engine",
                                color = Color(0xFFC7D2FE),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isAiGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = BrandAccent,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandPrimary)
                                .clickable(enabled = !isAiGenerating) {
                                    viewModel.runSmartAdaptation()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⚡ Adapt for All",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable(enabled = !isAiGenerating) {
                                    viewModel.runAiSuggestHashtags()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🏷️ Hashtags",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable(enabled = !isAiGenerating) {
                                    showAiIdeaDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "💡 AI Ideas",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Platform Switcher Tabs (Base vs Customised variants)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    TabChip(
                        title = "Base Post (Master)",
                        isSelected = activeTab == "BASE",
                        onClick = { activeTab = "BASE" }
                    )
                }
                items(selectedPlatforms) { platform ->
                    val hasCustom = platformVersions.containsKey(platform)
                    TabChip(
                        title = platform.displayName + if (hasCustom) " ⚡" else "",
                        isSelected = activeTab == platform.name,
                        accentColor = platform.brandColor,
                        onClick = {
                            activeTab = platform.name
                            viewModel.activePreviewPlatform.value = platform
                        }
                    )
                }
            }
        }

        // Post Editor Fields
        item {
            if (activeTab == "BASE") {
                // Master Editor
                SleekCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    borderColor = Color.White.copy(alpha = 0.08f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Title Input
                        OutlinedTextField(
                            value = title,
                            onValueChange = { viewModel.creatorTitle.value = it },
                            label = { Text("Post Title / Topic") },
                            placeholder = { Text("e.g. 10 Productivity Rules for Creators...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Base Caption Area
                        OutlinedTextField(
                            value = caption,
                            onValueChange = { viewModel.creatorCaption.value = it },
                            label = { Text("Master Caption") },
                            placeholder = { Text("Write your core post content here. MultiPost adapts this for every connected channel...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 130.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Hashtag management
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "HASHTAGS (${hashtags.size})",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (hashtags.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(hashtags) { tag ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(BrandPrimary.copy(alpha = 0.15f))
                                                .border(1.dp, BrandPrimary.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
                                                .clickable { viewModel.removeHashtag(tag) }
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text("#$tag", color = BrandAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Quick Add Tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newTagInput,
                                    onValueChange = { newTagInput = it },
                                    placeholder = { Text("Add hashtag...") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandPrimary,
                                        unfocusedBorderColor = DarkBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable {
                                            if (newTagInput.isNotBlank()) {
                                                viewModel.addHashtagsToCreator(listOf(newTagInput))
                                                newTagInput = ""
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                                }
                            }
                        }

                        // First Comment & Location
                        OutlinedTextField(
                            value = firstComment,
                            onValueChange = { viewModel.creatorFirstComment.value = it },
                            label = { Text("First Comment (Optional)") },
                            placeholder = { Text("e.g. Link in bio! Drop a comment 👇") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            } else {
                // Platform-Specific Variant Customizer
                val platform = SocialPlatform.valueOf(activeTab)
                val currentVer = platformVersions[platform]
                var customCaption by remember(activeTab, currentVer) {
                    mutableStateOf(currentVer?.customCaption ?: caption)
                }
                var customTitle by remember(activeTab, currentVer) {
                    mutableStateOf(currentVer?.customTitle ?: title)
                }
                var customFirstComment by remember(activeTab, currentVer) {
                    mutableStateOf(currentVer?.customFirstComment ?: firstComment)
                }

                SleekCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    borderColor = platform.brandColor.copy(alpha = 0.3f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlatformBadge(platform = platform, size = 22.dp)
                                Text(
                                    text = "Customizing for ${platform.displayName}",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${customCaption.length}/${platform.maxChars}",
                                color = if (customCaption.length > platform.maxChars) StatusFailed else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (platform.supportsTitle) {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = {
                                    customTitle = it
                                    viewModel.updatePlatformVersion(
                                        platform = platform,
                                        customTitle = it,
                                        customCaption = customCaption,
                                        customHashtags = hashtags,
                                        customFirstComment = customFirstComment
                                    )
                                },
                                label = { Text("${platform.displayName} Video/Post Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = platform.brandColor,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        OutlinedTextField(
                            value = customCaption,
                            onValueChange = {
                                customCaption = it
                                viewModel.updatePlatformVersion(
                                    platform = platform,
                                    customTitle = customTitle,
                                    customCaption = it,
                                    customHashtags = hashtags,
                                    customFirstComment = customFirstComment
                                )
                            },
                            label = { Text("Tailored Caption for ${platform.displayName}") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = platform.brandColor,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }

        // Live Feed Mockup
        item {
            val previewPlatform = if (activeTab == "BASE") activePlatform else SocialPlatform.valueOf(activeTab)
            val currentVer = platformVersions[previewPlatform]
            DeviceFeedPreviewMock(
                platform = previewPlatform,
                title = currentVer?.customTitle ?: title,
                caption = currentVer?.customCaption ?: caption,
                hashtags = currentVer?.customHashtags ?: hashtags,
                mediaUri = mediaUris.firstOrNull(),
                firstComment = currentVer?.customFirstComment ?: firstComment
            )
        }

        // Bottom Action Bar: Save Draft | Schedule | Publish Now
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Publish Now Big Button
                SleekButton(
                    text = "Broadcast & Publish Now 🚀",
                    onClick = { viewModel.publishNow() }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .clickable { viewModel.saveDraft() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Save Draft 💾",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF6366F1).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .clickable { showScheduleDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Schedule Post ⏰",
                            color = BrandAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Schedule Dialog
    if (showScheduleDialog) {
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = {
                Text("Schedule Cross-Platform Post", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Pick the optimal distribution time slot across all ${selectedPlatforms.size} channels.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    val times = listOf(
                        "Today at 6:00 PM (Peak Reach)" to (System.currentTimeMillis() + (4 * 3600000L)),
                        "Tomorrow at 9:00 AM (Morning Rush)" to (System.currentTimeMillis() + (18 * 3600000L)),
                        "Tomorrow at 1:30 PM (Lunch Break)" to (System.currentTimeMillis() + (24 * 3600000L)),
                        "In 3 Days at 11:00 AM (Weekend Peak)" to (System.currentTimeMillis() + (72 * 3600000L))
                    )

                    times.forEach { (label, timestamp) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .clickable {
                                    viewModel.schedulePost(timestamp, "PST")
                                    showScheduleDialog = false
                                }
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = Color(0xFF0F1420),
            shape = RoundedCornerShape(24.dp)
        )
    }

    // AI Idea Dialog
    if (showAiIdeaDialog) {
        AlertDialog(
            onDismissRequest = { showAiIdeaDialog = false },
            title = {
                Text("AI Content Assistant", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter a topic or niche to generate high-performing hooks and viral post structure.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = ideaNicheInput,
                        onValueChange = { ideaNicheInput = it },
                        label = { Text("Topic / Niche") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.runAiCaptionGeneration(ideaNicheInput, "Engaging & Viral")
                        showAiIdeaDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Generate Post ✨")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiIdeaDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = Color(0xFF0F1420),
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun TabChip(
    title: String,
    isSelected: Boolean,
    accentColor: Color = BrandPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(if (isSelected) accentColor else Color.White.copy(alpha = 0.04f))
            .border(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.08f), RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else TextMuted,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
