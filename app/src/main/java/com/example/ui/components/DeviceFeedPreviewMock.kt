package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.SocialPlatform
import com.example.ui.theme.*

@Composable
fun DeviceFeedPreviewMock(
    platform: SocialPlatform,
    authorName: String = "Alex Rivera",
    authorHandle: String = "@alex_creates",
    title: String = "",
    caption: String = "",
    hashtags: List<String> = emptyList(),
    mediaUri: String? = null,
    firstComment: String = "",
    modifier: Modifier = Modifier
) {
    val displayHashtags = if (hashtags.isNotEmpty()) " " + hashtags.joinToString(" ") { "#$it" } else ""
    val fullCaption = (caption + displayHashtags).ifEmpty { "Write your caption to preview live..." }

    SleekCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        backgroundColor = Color(0xFF090C15),
        borderColor = platform.brandColor.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Platform Header Bar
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
                        text = "${platform.displayName} Live Preview",
                        color = platform.brandColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                SleekPillBadge(
                    text = "${(caption + displayHashtags).length}/${platform.maxChars}",
                    accentColor = if ((caption + displayHashtags).length > platform.maxChars) StatusFailed else BrandAccent
                )
            }

            // Feed Content Shell
            when (platform) {
                SocialPlatform.X_TWITTER -> {
                    // X / Twitter Post Mock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("AR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(authorName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(authorHandle, color = TextMuted, fontSize = 12.sp)
                                Text("· Now", color = TextMuted, fontSize = 11.sp)
                            }
                            Text(
                                text = fullCaption,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            if (!mediaUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = mediaUri,
                                    contentDescription = "Post Media",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("💬 12", color = TextMuted, fontSize = 11.sp)
                                Text("🔄 48", color = TextMuted, fontSize = 11.sp)
                                Text("❤️ 340", color = TextMuted, fontSize = 11.sp)
                                Text("📊 8.2k", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }

                SocialPlatform.LINKEDIN -> {
                    // LinkedIn Post Mock
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ColorLinkedIn),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("AR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text(authorName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Creator & Founder • 1st", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                        if (title.isNotBlank()) {
                            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(fullCaption, color = TextPrimary, fontSize = 12.sp, lineHeight = 17.sp)
                        if (!mediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = mediaUri,
                                contentDescription = "LinkedIn Media",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                SocialPlatform.TIKTOK, SocialPlatform.YOUTUBE -> {
                    // Vertical Reel / Short / Video Mock
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black)
                    ) {
                        if (!mediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = mediaUri,
                                contentDescription = "Video Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = null,
                                    tint = platform.brandColor,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        // Video Overlay Info
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = authorHandle,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (title.isNotBlank()) {
                                Text(
                                    text = title,
                                    color = BrandAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = fullCaption.take(120),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }
                    }
                }

                else -> {
                    // Instagram / Facebook Default Feed Mock
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(ColorInstagram),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("AR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(authorHandle, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.MoreVert, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                        }

                        if (!mediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = mediaUri,
                                contentDescription = "Media",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Feed action icons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Icon(Icons.Default.Send, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                        }

                        Text(
                            text = "$authorHandle $fullCaption",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        if (firstComment.isNotBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(authorHandle, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(firstComment, color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
