package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuthState
import com.example.ui.screens.ai.AiAssistantScreen
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.calendar.ContentCalendarScreen
import com.example.ui.screens.connections.PlatformConnectionsScreen
import com.example.ui.screens.creator.ContentCreatorScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.hashtags.HashtagWorkspaceScreen
import com.example.ui.screens.history.PostHistoryScreen
import com.example.ui.screens.library.ContentLibraryScreen
import com.example.ui.screens.notifications.NotificationCenterScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.templates.TemplatesScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentRoute by viewModel.currentRoute.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    if (authState is AuthState.Unauthenticated && currentRoute == "auth") {
        AuthScreen(viewModel = viewModel)
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF050505),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.clickable { viewModel.navigateTo("dashboard") }
                    ) {
                        // MultiPost MP Logo badge
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFFA855F7))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "MP",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "MultiPost",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                actions = {
                    // Media Library Quick Button
                    IconButton(onClick = { viewModel.navigateTo("library") }) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Media Library",
                            tint = if (currentRoute == "library") BrandAccent else Color(0xFF94A3B8),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Notification Bell with unread dot
                    IconButton(onClick = { viewModel.navigateTo("notifications") }) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = if (currentRoute == "notifications") BrandAccent else Color(0xFF94A3B8),
                                modifier = Modifier.size(22.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                )
                            }
                        }
                    }

                    // Avatar with Emerald Status Dot
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(38.dp)
                            .clickable { viewModel.navigateTo("settings") },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F172A))
                                .border(1.5.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AR",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // Emerald online status dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                                .border(2.dp, Color(0xFF050505), CircleShape)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF050505),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            SleekBottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { viewModel.navigateTo(it) },
                onCreateClick = {
                    viewModel.resetCreator()
                    viewModel.navigateTo("creator")
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF050505))
        ) {
            when (currentRoute) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "creator" -> ContentCreatorScreen(viewModel = viewModel)
                "calendar" -> ContentCalendarScreen(viewModel = viewModel)
                "library" -> ContentLibraryScreen(viewModel = viewModel)
                "history" -> PostHistoryScreen(viewModel = viewModel)
                "analytics" -> AnalyticsScreen(viewModel = viewModel)
                "ai_lab" -> AiAssistantScreen(viewModel = viewModel)
                "hashtags" -> HashtagWorkspaceScreen(viewModel = viewModel)
                "templates" -> TemplatesScreen(viewModel = viewModel)
                "connections" -> PlatformConnectionsScreen(viewModel = viewModel)
                "notifications" -> NotificationCenterScreen(viewModel = viewModel)
                "settings" -> SettingsScreen(viewModel = viewModel)
                "auth" -> AuthScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SleekBottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0A0A))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home / Dashboard
            NavButton(
                icon = Icons.Default.GridView,
                label = "Home",
                isSelected = currentRoute == "dashboard",
                onClick = { onNavigate("dashboard") }
            )

            // Planner / Calendar
            NavButton(
                icon = Icons.Default.CalendarToday,
                label = "Planner",
                isSelected = currentRoute == "calendar",
                onClick = { onNavigate("calendar") }
            )

            // Center Floating Create Button
            Box(
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFFA855F7))
                        )
                    )
                    .border(3.dp, Color(0xFF050505), CircleShape)
                    .clickable(onClick = onCreateClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddBox,
                    contentDescription = "Create Content",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            // AI Content Lab
            NavButton(
                icon = Icons.Default.AutoAwesome,
                label = "AI Lab",
                isSelected = currentRoute == "ai_lab",
                onClick = { onNavigate("ai_lab") }
            )

            // Config / Settings
            NavButton(
                icon = Icons.Default.Settings,
                label = "Config",
                isSelected = currentRoute == "settings" || currentRoute == "connections",
                onClick = { onNavigate("settings") }
            )
        }
    }
}

@Composable
private fun NavButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFF6366F1) else Color(0xFF64748B),
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label.uppercase(),
            color = if (isSelected) Color(0xFF6366F1) else Color(0xFF64748B),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
