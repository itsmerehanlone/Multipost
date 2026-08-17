package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatform
import com.example.ui.theme.*

@Composable
fun PlatformBadge(
    platform: SocialPlatform,
    size: Dp = 20.dp,
    showLabel: Boolean = false,
    isSelected: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val shortCode = when (platform) {
        SocialPlatform.INSTAGRAM -> "IG"
        SocialPlatform.YOUTUBE -> "YT"
        SocialPlatform.TIKTOK -> "TT"
        SocialPlatform.FACEBOOK -> "FB"
        SocialPlatform.X_TWITTER -> "X"
        SocialPlatform.LINKEDIN -> "LI"
        SocialPlatform.PINTEREST -> "PIN"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = clickModifier
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (isSelected) platform.brandColor else Color.DarkGray)
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = shortCode,
                color = Color.White,
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (showLabel) {
            Text(
                text = platform.displayName,
                color = if (isSelected) TextPrimary else TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: PostStatus,
    modifier: Modifier = Modifier
) {
    val (bg, textColor, border) = when (status) {
        PostStatus.PUBLISHED -> Triple(Color(0xFF10B981).copy(alpha = 0.15f), Color(0xFF34D399), Color(0xFF10B981).copy(alpha = 0.3f))
        PostStatus.SCHEDULED -> Triple(Color(0xFFF59E0B).copy(alpha = 0.15f), Color(0xFFFBBF24), Color(0xFFF59E0B).copy(alpha = 0.3f))
        PostStatus.PUBLISHING -> Triple(Color(0xFF6366F1).copy(alpha = 0.2f), Color(0xFF818CF8), Color(0xFF6366F1).copy(alpha = 0.4f))
        PostStatus.READY -> Triple(Color(0xFF0284C7).copy(alpha = 0.15f), Color(0xFF38BDF8), Color(0xFF0284C7).copy(alpha = 0.3f))
        PostStatus.FAILED -> Triple(Color(0xFFEF4444).copy(alpha = 0.15f), Color(0xFFF87171), Color(0xFFEF4444).copy(alpha = 0.3f))
        PostStatus.DRAFT -> Triple(Color(0xFF64748B).copy(alpha = 0.15f), Color(0xFF94A3B8), Color(0xFF64748B).copy(alpha = 0.3f))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(100.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.displayName.uppercase(),
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun SleekPillBadge(
    text: String,
    accentColor: Color = BrandPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(accentColor.copy(alpha = 0.15f))
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
    }
}
