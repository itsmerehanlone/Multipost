package com.example.ui.screens.hashtags

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.local.HashtagGroupEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun HashtagWorkspaceScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val groups by viewModel.allHashtagGroups.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }
    var newGroupTags by remember { mutableStateOf("") }
    var newGroupCategory by remember { mutableStateOf("General") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TAG REPOSITORY",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Hashtag Tool",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(BrandPrimary)
                        .clickable { showCreateDialog = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("New Set", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (groups.isEmpty()) {
            item {
                SleekEmptyState(
                    title = "No Hashtag Groups",
                    subtitle = "Create curated collections of hashtags to 1-tap insert into your post workflows.",
                    icon = Icons.Default.Tag,
                    actionText = "Create First Group",
                    onActionClick = { showCreateDialog = true }
                )
            }
        } else {
            items(groups) { group ->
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
                            Column {
                                Text(group.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("${group.tags.size} tags • Used ${group.usageCount} times", color = TextMuted, fontSize = 11.sp)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(BrandPrimary.copy(alpha = 0.15f))
                                        .border(1.dp, BrandPrimary.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
                                        .clickable {
                                            viewModel.addHashtagsToCreator(group.tags)
                                            coroutineScope.launch {
                                                viewModel.repository.incrementHashtagUsage(group.id)
                                            }
                                            viewModel.navigateTo("creator")
                                            viewModel.showMessage("Added ${group.tags.size} hashtags to Creator! 🏷️")
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text("Apply to Post ⚡", color = BrandAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            viewModel.repository.deleteHashtagGroup(group)
                                            viewModel.showMessage("Deleted hashtag set")
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // Tags list
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(group.tags) { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("#$tag", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Hashtag Group", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newGroupName,
                        onValueChange = { newGroupName = it },
                        label = { Text("Group Name") },
                        placeholder = { Text("e.g. B2B Growth, Viral Hooks") },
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

                    OutlinedTextField(
                        value = newGroupTags,
                        onValueChange = { newGroupTags = it },
                        label = { Text("Hashtags (space or comma separated)") },
                        placeholder = { Text("tech coding saas buildinpublic") },
                        modifier = Modifier.fillMaxWidth(),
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
                        if (newGroupName.isNotBlank() && newGroupTags.isNotBlank()) {
                            val tagsList = newGroupTags.split(",", " ", "\n")
                                .map { it.trim().replace("#", "") }
                                .filter { it.isNotEmpty() }

                            coroutineScope.launch {
                                viewModel.repository.saveHashtagGroup(
                                    HashtagGroupEntity(
                                        name = newGroupName,
                                        tags = tagsList,
                                        category = newGroupCategory
                                    )
                                )
                                showCreateDialog = false
                                newGroupName = ""
                                newGroupTags = ""
                                viewModel.showMessage("Saved hashtag set! 🏷️")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Set")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = TextMuted) }
            },
            containerColor = Color(0xFF0F1420),
            shape = RoundedCornerShape(24.dp)
        )
    }
}
