package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.AuthState
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val authState by viewModel.authState.collectAsState()
    val userProfile = (authState as? AuthState.Authenticated)?.user

    var autoHashtag by remember { mutableStateOf(true) }
    var smartShorten by remember { mutableStateOf(true) }
    var notifyOnPublish by remember { mutableStateOf(true) }
    var selectedTimeZone by remember { mutableStateOf("Pacific Time (PST, UTC-8)") }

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
                    text = "PREFERENCES & PROFILE",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Profile Card
        item {
            SleekCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                backgroundColor = Color.White.copy(alpha = 0.03f),
                borderColor = Color.White.copy(alpha = 0.06f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary)
                            .border(2.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (userProfile?.name?.take(2) ?: "AR").uppercase(),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(userProfile?.name ?: "Alex Rivera", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            SleekPillBadge(text = userProfile?.planName ?: "PRO PLAN")
                        }
                        Text(userProfile?.email ?: "alex@multipost.app", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        // Section: AI & Automation
        item {
            Text("AI & Publishing Defaults", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        item {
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SettingToggleRow(
                        title = "Smart Content Adaptation",
                        subtitle = "Automatically optimize captions and formatting for each channel",
                        checked = smartShorten,
                        onCheckedChange = { smartShorten = it }
                    )
                    SettingToggleRow(
                        title = "Auto Hashtag Injection",
                        subtitle = "Apply recommended tags within platform limit ceilings",
                        checked = autoHashtag,
                        onCheckedChange = { autoHashtag = it }
                    )
                    SettingToggleRow(
                        title = "Publish Broadcast Notifications",
                        subtitle = "Receive push alerts when scheduled queues go live",
                        checked = notifyOnPublish,
                        onCheckedChange = { notifyOnPublish = it }
                    )
                }
            }
        }

        // Section: System & Data
        item {
            Text("Data & Privacy", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        item {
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
                    SettingActionRow(
                        icon = Icons.Default.Download,
                        title = "Export Local Database",
                        subtitle = "Download all posts, analytics, and templates as JSON",
                        onClick = { viewModel.showMessage("Data exported successfully to downloads! 📦") }
                    )
                    SettingActionRow(
                        icon = Icons.Default.Link,
                        title = "Manage Platform OAuth",
                        subtitle = "View access tokens & permissions for connected networks",
                        onClick = { viewModel.navigateTo("connections") }
                    )
                }
            }
        }

        // Sign Out Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(StatusFailed.copy(alpha = 0.1f))
                    .border(1.dp, StatusFailed.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .clickable {
                        viewModel.authRepository.logout()
                        viewModel.navigateTo("auth")
                        viewModel.showMessage("Logged out successfully")
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Sign Out of MultiPost", color = StatusFailed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandPrimary,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
    }
}
