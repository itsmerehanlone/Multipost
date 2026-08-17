package com.example.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PostEntity
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatform
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ContentCalendarScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.allPosts.collectAsState()
    var selectedCalendarView by remember { mutableStateOf("WEEK") } // "WEEK" or "MONTH"
    var selectedPlatformFilter by remember { mutableStateOf<SocialPlatform?>(null) }
    var selectedDayIndex by remember { mutableStateOf(2) } // Current selected day in week

    val scheduledAndReadyPosts = posts.filter {
        (it.status == PostStatus.SCHEDULED || it.status == PostStatus.READY || it.status == PostStatus.PUBLISHED) &&
                (selectedPlatformFilter == null || it.selectedPlatforms.contains(selectedPlatformFilter))
    }

    val daysOfWeek = listOf(
        "Mon 17" to "3 Posts",
        "Tue 18" to "2 Posts",
        "Wed 19" to "4 Posts",
        "Thu 20" to "1 Post",
        "Fri 21" to "3 Posts",
        "Sat 22" to "2 Posts",
        "Sun 23" to "0 Posts"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Calendar Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DISTRIBUTION PLANNER",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Content Calendar",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // View Mode Switcher
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(100.dp))
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selectedCalendarView == "WEEK") BrandPrimary else Color.Transparent)
                            .clickable { selectedCalendarView = "WEEK" }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("Week", color = if (selectedCalendarView == "WEEK") Color.White else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selectedCalendarView == "MONTH") BrandPrimary else Color.Transparent)
                            .clickable { selectedCalendarView = "MONTH" }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("Month", color = if (selectedCalendarView == "MONTH") Color.White else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Platform Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selectedPlatformFilter == null) BrandPrimary else Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                            .clickable { selectedPlatformFilter = null }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("All Channels", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(SocialPlatform.entries) { platform ->
                    val isSelected = selectedPlatformFilter == platform
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (isSelected) platform.brandColor else Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                            .clickable { selectedPlatformFilter = if (isSelected) null else platform }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        PlatformBadge(platform = platform, size = 16.dp, showLabel = true, isSelected = isSelected)
                    }
                }
            }
        }

        // Week Horizontal Selector
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(daysOfWeek.indices.toList()) { index ->
                    val (day, count) = daysOfWeek[index]
                    val isSelected = selectedDayIndex == index
                    SleekCard(
                        modifier = Modifier.width(84.dp),
                        cornerRadius = 20.dp,
                        backgroundColor = if (isSelected) BrandPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.03f),
                        borderColor = if (isSelected) BrandPrimary else Color.White.copy(alpha = 0.06f),
                        onClick = { selectedDayIndex = index }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = day.split(" ")[0].uppercase(),
                                color = if (isSelected) Color(0xFFC7D2FE) else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = day.split(" ")[1],
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = count,
                                color = if (isSelected) BrandAccent else Color(0xFF64748B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Scheduled Timeline Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Distribution Queue",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                SleekPillBadge(text = "${scheduledAndReadyPosts.size} posts queued")
            }
        }

        if (scheduledAndReadyPosts.isEmpty()) {
            item {
                SleekEmptyState(
                    title = "No Posts Scheduled",
                    subtitle = "Create your next multi-platform post and set a broadcast time slot.",
                    icon = Icons.Default.EventNote,
                    actionText = "Create New Post",
                    onActionClick = { viewModel.navigateTo("creator") }
                )
            }
        } else {
            items(scheduledAndReadyPosts) { post ->
                ScheduledPostCard(
                    post = post,
                    onEdit = { viewModel.loadPostForEditing(post) },
                    onPublishNow = { viewModel.publishExistingPost(post.id) },
                    onDelete = { viewModel.deletePost(post.id) }
                )
            }
        }
    }
}

@Composable
private fun ScheduledPostCard(
    post: PostEntity,
    onEdit: () -> Unit,
    onPublishNow: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = if (post.scheduledAt != null) {
        val sdf = SimpleDateFormat("EEE, MMM d 'at' h:mm a", Locale.getDefault())
        sdf.format(Date(post.scheduledAt))
    } else "Queued for distribution"

    SleekCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        backgroundColor = Color.White.copy(alpha = 0.03f),
        borderColor = Color.White.copy(alpha = 0.06f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row: Schedule Time & Status Pill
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
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = BrandAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dateStr,
                        color = Color(0xFFC7D2FE),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                StatusBadge(status = post.status)
            }

            // Post Title & Caption Snippet
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = post.title.ifEmpty { "Untitled Multi-Platform Post" },
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = post.baseCaption,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    lineHeight = 16.sp
                )
            }

            // Platform Targets & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    post.selectedPlatforms.forEach { platform ->
                        PlatformBadge(platform = platform, size = 20.dp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextPrimary, modifier = Modifier.size(16.dp))
                    }

                    if (post.status != PostStatus.PUBLISHED) {
                        IconButton(
                            onClick = onPublishNow,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Publish Now", tint = BrandAccent, modifier = Modifier.size(16.dp))
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = StatusFailed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
