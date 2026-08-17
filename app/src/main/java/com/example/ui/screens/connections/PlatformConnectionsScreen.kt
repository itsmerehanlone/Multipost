package com.example.ui.screens.connections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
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
import com.example.data.local.SocialAccountEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun PlatformConnectionsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.allAccounts.collectAsState()
    val connectedCount = accounts.count { it.isConnected }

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
                    text = "INTEGRATIONS & OAUTH",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Platform Connections",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Security Notice Card
        item {
            SleekCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                backgroundColor = Color(0xFF6366F1).copy(alpha = 0.08f),
                borderColor = Color(0xFF6366F1).copy(alpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BrandAccent, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Encrypted OAuth2 Tokens", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("MultiPost uses official developer APIs with scoped permissions. Your credentials are never stored locally.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Connected Channels", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                SleekPillBadge(text = "$connectedCount / 7 Active")
            }
        }

        items(accounts) { account ->
            AccountCard(
                account = account,
                onToggleConnect = { viewModel.togglePlatformConnection(account.id, account.isConnected) }
            )
        }
    }
}

@Composable
private fun AccountCard(
    account: SocialAccountEntity,
    onToggleConnect: () -> Unit
) {
    SleekCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        backgroundColor = Color.White.copy(alpha = 0.03f),
        borderColor = if (account.isConnected) account.platform.brandColor.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.06f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlatformBadge(platform = account.platform, size = 38.dp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(account.platform.displayName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(account.handle, color = TextMuted, fontSize = 12.sp)
                    if (account.isConnected) {
                        Text(
                            text = "${account.followersCount / 1000}k followers • Active",
                            color = Color(0xFF34D399),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (account.isConnected) Color.White.copy(alpha = 0.06f) else BrandPrimary)
                    .border(1.dp, if (account.isConnected) Color.White.copy(alpha = 0.1f) else BrandPrimary, RoundedCornerShape(100.dp))
                    .clickable(onClick = onToggleConnect)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (account.isConnected) "Disconnect" else "Connect 🔗",
                    color = if (account.isConnected) TextSecondary else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
