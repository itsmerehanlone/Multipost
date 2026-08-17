package com.example.ui.screens.notifications

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NotificationEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationCenterScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()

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
                        text = "SYSTEM & BROADCAST ALERTS",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Notifications",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (notifications.isNotEmpty()) {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                        Text("Mark all read", color = BrandAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                SleekEmptyState(
                    title = "All Caught Up!",
                    subtitle = "You have no active alerts or notifications.",
                    icon = Icons.Default.NotificationsNone
                )
            }
        } else {
            items(notifications) { notification ->
                NotificationItem(
                    notification = notification,
                    onMarkRead = { viewModel.markNotificationRead(notification.id) }
                )
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: NotificationEntity,
    onMarkRead: () -> Unit
) {
    val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    val dateStr = sdf.format(Date(notification.timestamp))

    SleekCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        backgroundColor = if (notification.isRead) Color.White.copy(alpha = 0.02f) else Color(0xFF6366F1).copy(alpha = 0.08f),
        borderColor = if (notification.isRead) Color.White.copy(alpha = 0.05f) else Color(0xFF6366F1).copy(alpha = 0.3f),
        onClick = onMarkRead
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when (notification.type) {
                            "PUBLISHED" -> Color(0xFF10B981).copy(alpha = 0.2f)
                            "SCHEDULED" -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                            "FAILED" -> Color(0xFFEF4444).copy(alpha = 0.2f)
                            else -> BrandPrimary.copy(alpha = 0.2f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (notification.type) {
                        "PUBLISHED" -> Icons.Default.RocketLaunch
                        "SCHEDULED" -> Icons.Default.Schedule
                        "FAILED" -> Icons.Default.ErrorOutline
                        else -> Icons.Default.Notifications
                    },
                    contentDescription = null,
                    tint = when (notification.type) {
                        "PUBLISHED" -> Color(0xFF34D399)
                        "SCHEDULED" -> Color(0xFFFBBF24)
                        "FAILED" -> Color(0xFFF87171)
                        else -> BrandAccent
                    },
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(notification.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(dateStr, color = TextMuted, fontSize = 10.sp)
                }
                Text(
                    text = notification.message,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
