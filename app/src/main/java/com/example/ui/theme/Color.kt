package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand Core Colors
val BrandPrimary = Color(0xFF6366F1) // Indigo Neon
val BrandSecondary = Color(0xFFA855F7) // Violet Neon
val BrandAccent = Color(0xFF00E5FF) // Cyan Glow
val BrandPink = Color(0xFFFF3366) // Coral Pink

// Dark SaaS Backgrounds
val DarkBg = Color(0xFF090C15)
val DarkSurface = Color(0xFF101524)
val DarkCard = Color(0xFF161D30)
val DarkCardElevated = Color(0xFF1D263E)
val DarkBorder = Color(0xFF26334F)
val DarkBorderSubtle = Color(0xFF1F293D)

// Text Hierarchy
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Status Colors
val StatusDraft = Color(0xFF94A3B8)
val StatusReady = Color(0xFF38BDF8)
val StatusScheduled = Color(0xFFF59E0B)
val StatusPublishing = Color(0xFFA855F7)
val StatusPublished = Color(0xFF10B981)
val StatusFailed = Color(0xFFEF4444)

// Social Platform Brand Colors
val ColorInstagram = Color(0xFFE1306C)
val ColorYouTube = Color(0xFFFF0000)
val ColorTikTok = Color(0xFFFE2C55)
val ColorFacebook = Color(0xFF1877F2)
val ColorXTwitter = Color(0xFF38BDF8)
val ColorLinkedIn = Color(0xFF0A66C2)
val ColorPinterest = Color(0xFFE60023)

// Gradients
val PrimaryGradient = Brush.linearGradient(
    colors = listOf(BrandPrimary, BrandSecondary)
)

val GlowGradient = Brush.linearGradient(
    colors = listOf(BrandAccent, BrandPrimary, BrandSecondary)
)

val CardGlowGradient = Brush.radialGradient(
    colors = listOf(Color(0x226366F1), Color.Transparent)
)

val DarkGlassBackground = Color(0xDD121828)
