package com.example.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MediaEntity
import com.example.data.model.MediaType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun ContentLibraryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allMedia by viewModel.allMedia.collectAsState()
    var selectedFolder by remember { mutableStateOf("All Uploads") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMediaPreview by remember { mutableStateOf<MediaEntity?>(null) }

    val folders = listOf("All Uploads", "Setups", "Graphics", "Reels", "Thumbnails")

    val filteredMedia = allMedia.filter {
        (selectedFolder == "All Uploads" || it.folder == selectedFolder) &&
                (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ASSET STORAGE",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Media Library",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(BrandPrimary)
                    .clickable {
                        val sampleAssets = listOf(
                            "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_creator_workspace" to "Creator Studio Setup 4K",
                            "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_abstract_gradient" to "Neon 3D Gradient Sphere",
                            "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_neon_vertical" to "Cyberpunk Reel Clip"
                        )
                        val sample = sampleAssets.random()
                        coroutineScope.launch {
                            viewModel.repository.addMedia(
                                MediaEntity(
                                    uri = sample.first,
                                    name = "${sample.second} (${System.currentTimeMillis() % 1000})",
                                    type = if (sample.first.contains("vertical")) MediaType.VIDEO else MediaType.IMAGE,
                                    aspectRatio = if (sample.first.contains("vertical")) "9:16" else "16:9"
                                )
                            )
                            viewModel.showMessage("Asset uploaded to library! 📁")
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Upload", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search media by name or tags...") },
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

        // Folders Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(folders) { folder ->
                val isSelected = selectedFolder == folder
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isSelected) BrandPrimary else Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(100.dp))
                        .clickable { selectedFolder = folder }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = folder,
                        color = if (isSelected) Color.White else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Media Grid
        if (filteredMedia.isEmpty()) {
            SleekEmptyState(
                title = "No Assets Found",
                subtitle = "Upload images and videos to organize and attach to your multi-platform posts.",
                icon = Icons.Default.PhotoLibrary,
                actionText = "Upload Sample Asset",
                onActionClick = {
                    coroutineScope.launch {
                        viewModel.repository.addMedia(
                            MediaEntity(
                                uri = "android.resource://com.aistudio.multipost.kxmpzq/drawable/media_creator_workspace",
                                name = "Studio Setup Pro 4K",
                                type = MediaType.IMAGE
                            )
                        )
                    }
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(filteredMedia) { media ->
                    SleekCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        backgroundColor = Color.White.copy(alpha = 0.03f),
                        borderColor = Color.White.copy(alpha = 0.06f),
                        onClick = { selectedMediaPreview = media }
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(115.dp)
                            ) {
                                AsyncImage(
                                    model = media.uri,
                                    contentDescription = media.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = media.aspectRatio,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = media.name,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = media.type.name,
                                        color = BrandAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${media.sizeBytes / 1024} KB",
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Media Preview Dialog
    selectedMediaPreview?.let { media ->
        AlertDialog(
            onDismissRequest = { selectedMediaPreview = null },
            title = {
                Text(media.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = media.uri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text("Folder: ${media.folder}", color = TextSecondary, fontSize = 12.sp)
                    Text("Aspect Ratio: ${media.aspectRatio}", color = TextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addMediaUri(media.uri, media.type.name)
                        selectedMediaPreview = null
                        viewModel.navigateTo("creator")
                        viewModel.showMessage("Attached asset to current post! 🖼️")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Use in Post ⚡")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMediaPreview = null }) {
                    Text("Close", color = TextMuted)
                }
            },
            containerColor = Color(0xFF0F1420),
            shape = RoundedCornerShape(24.dp)
        )
    }
}
