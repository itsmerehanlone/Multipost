package com.example.ui.screens.history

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
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun PostHistoryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.allPosts.collectAsState()
    var selectedStatusFilter by remember { mutableStateOf<PostStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPosts = posts.filter {
        (selectedStatusFilter == null || it.status == selectedStatusFilter) &&
                (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.baseCaption.contains(searchQuery, ignoreCase = true))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Column {
                Text(
                    text = "POST LOGS & STATS",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Post History",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Search Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by title, caption, or hashtag...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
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

        // Status Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selectedStatusFilter == null) BrandPrimary else Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                            .clickable { selectedStatusFilter = null }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text("All Posts (${posts.size})", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(PostStatus.entries) { status ->
                    val isSelected = selectedStatusFilter == status
                    val count = posts.count { it.status == status }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (isSelected) BrandPrimary else Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                            .clickable { selectedStatusFilter = if (isSelected) null else status }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text("${status.displayName} ($count)", color = if (isSelected) Color.White else TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Posts List
        if (filteredPosts.isEmpty()) {
            item {
                SleekEmptyState(
                    title = "No Posts in History",
                    subtitle = "All your published broadcasts, drafts, and scheduled queues appear here.",
                    icon = Icons.Default.History,
                    actionText = "Create New Post",
                    onActionClick = { viewModel.navigateTo("creator") }
                )
            }
        } else {
            items(filteredPosts) { post ->
                HistoryPostItem(
                    post = post,
                    onEdit = { viewModel.loadPostForEditing(post) },
                    onDuplicate = { viewModel.duplicatePost(post.id) },
                    onDelete = { viewModel.deletePost(post.id) }
                )
            }
        }
    }
}

@Composable
private fun HistoryPostItem(
    post: PostEntity,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    post.selectedPlatforms.forEach { platform ->
                        PlatformBadge(platform = platform, size = 18.dp)
                    }
                }
                StatusBadge(status = post.status)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = post.title.ifEmpty { "Untitled Post" },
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

            // Stats for Published Posts
            if (post.status == PostStatus.PUBLISHED) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("👀 ${post.viewsCount} views", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("❤️ ${post.likesCount}", color = TextPrimary, fontSize = 11.sp)
                    Text("💬 ${post.commentsCount}", color = TextPrimary, fontSize = 11.sp)
                    Text("🔄 ${post.sharesCount}", color = TextPrimary, fontSize = 11.sp)
                }
            }

            // Action Buttons Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = onDuplicate,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC7D2FE))
                    ) {
                        Text("Duplicate 📋", fontSize = 12.sp)
                    }
                    TextButton(
                        onClick = onEdit,
                        colors = ButtonDefaults.textButtonColors(contentColor = BrandAccent)
                    ) {
                        Text("Edit / Adapt ✏️", fontSize = 12.sp)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = StatusFailed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
