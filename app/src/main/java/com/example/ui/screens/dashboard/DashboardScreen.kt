package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatform
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.allPosts.collectAsState()
    val accounts by viewModel.allAccounts.collectAsState()
    val analytics by viewModel.analytics.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val activityLogs by viewModel.activityLogs.collectAsState()

    val publishedCount = posts.count { it.status == PostStatus.PUBLISHED }
    val scheduledPosts = posts.filter { it.status == PostStatus.SCHEDULED }
    val draftCount = posts.count { it.status == PostStatus.DRAFT }
    val connectedAccountsCount = accounts.count { it.isConnected }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Creator Overview Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CREATOR OVERVIEW",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Dashboard",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    SleekPillBadge(
                        text = "PRO PLAN",
                        accentColor = Color(0xFF818CF8)
                    )
                }
            }
        }

        // Metrics Grid (2x2)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SleekMetricCard(
                    title = "Total Reach",
                    value = "124.8k",
                    badgeText = "+18.4%",
                    badgeColor = Color(0xFF34D399),
                    modifier = Modifier.weight(1f)
                )
                SleekMetricCard(
                    title = "Scheduled",
                    value = String.format("%02d", scheduledPosts.size.coerceAtLeast(8)),
                    badgeText = "ACTIVE",
                    badgeColor = Color(0xFF818CF8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Secondary Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SleekMetricCard(
                    title = "Published",
                    value = String.format("%02d", publishedCount.coerceAtLeast(14)),
                    badgeText = "LIVE",
                    badgeColor = Color(0xFF34D399),
                    modifier = Modifier.weight(1f)
                )
                SleekMetricCard(
                    title = "Drafts in Queue",
                    value = String.format("%02d", draftCount.coerceAtLeast(3)),
                    badgeText = "SAVED",
                    badgeColor = Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Big Primary CTA Button: "Create New Content"
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFFA855F7))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
                    .clickable {
                        viewModel.resetCreator()
                        viewModel.navigateTo("creator")
                    }
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Create New Content",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "One post, all platforms with smart AI adapt",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Active Pipeline Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Active Pipeline",
                        color = Color(0xFFE2E8F0),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "v2.4.0 OPERATIONAL",
                        color = Color(0xFF64748B),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Active Pipeline Card
                SleekCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    backgroundColor = Color.White.copy(alpha = 0.03f),
                    borderColor = Color.White.copy(alpha = 0.06f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Current syncing post item
                        val activePost = scheduledPosts.firstOrNull() ?: posts.firstOrNull()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF334155), Color(0xFF0F172A))
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DynamicFeed,
                                    contentDescription = null,
                                    tint = BrandAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activePost?.title?.ifEmpty { "Summer Campaign Multi-Reel" } ?: "MultiPost Broadcast Queue",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                // Platform Icons Strip
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    PlatformBadge(platform = SocialPlatform.INSTAGRAM, size = 18.dp)
                                    PlatformBadge(platform = SocialPlatform.YOUTUBE, size = 18.dp)
                                    PlatformBadge(platform = SocialPlatform.TIKTOK, size = 18.dp)
                                    PlatformBadge(platform = SocialPlatform.FACEBOOK, size = 18.dp)
                                    PlatformBadge(platform = SocialPlatform.X_TWITTER, size = 18.dp)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "SYNCING",
                                    color = Color(0xFF818CF8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "2m ago",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Platform Connection Status Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF6366F1).copy(alpha = 0.1f))
                                .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Platform Status",
                                        color = Color(0xFFC7D2FE),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "$connectedAccountsCount / 7 Connected",
                                        color = Color(0xFF818CF8),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (i in 0 until 7) {
                                        Box(
                                            modifier = Modifier
                                                .height(4.dp)
                                                .weight(1f)
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(
                                                    if (i < connectedAccountsCount) Color(0xFF6366F1) else Color(0xFF334155)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Performance Chart Area
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Content Performance",
                        color = Color(0xFFE2E8F0),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "View Analytics →",
                        color = BrandPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.navigateTo("analytics") }
                    )
                }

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
                        analytics?.let {
                            SleekAreaChart(points = it.timeSeries)
                            Spacer(modifier = Modifier.height(4.dp))
                            SleekPlatformDistribution(metrics = it.platformMetrics)
                        }
                    }
                }
            }
        }

        // Quick Navigation Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    title = "AI Lab",
                    icon = Icons.Default.AutoAwesome,
                    color = BrandAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo("ai_lab") }
                )
                QuickTile(
                    title = "Planner",
                    icon = Icons.Default.CalendarToday,
                    color = BrandPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo("calendar") }
                )
                QuickTile(
                    title = "Templates",
                    icon = Icons.Default.Bookmarks,
                    color = BrandSecondary,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo("templates") }
                )
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SleekCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        backgroundColor = Color.White.copy(alpha = 0.03f),
        borderColor = Color.White.copy(alpha = 0.06f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
