package com.example.data.model

enum class MediaType(val displayName: String) {
    IMAGE("Image"),
    VIDEO("Video")
}

enum class PostType(val displayName: String) {
    FEED("Feed Post"),
    REEL_SHORT("Reel / Short"),
    STORY("Story"),
    CAROUSEL("Carousel"),
    THREAD("Thread")
}

enum class VisibilityType(val displayName: String) {
    PUBLIC("Public"),
    UNLISTED("Unlisted"),
    PRIVATE("Private (Only Me)"),
    FRIENDS_ONLY("Friends Only"),
    CONNECTIONS_ONLY("Connections Only")
}

data class TimeZoneOption(
    val id: String,
    val displayName: String,
    val offsetHours: Int
) {
    companion object {
        val ALL_TIMEZONES = listOf(
            TimeZoneOption("UTC", "UTC (Coordinated Universal Time)", 0),
            TimeZoneOption("EST", "EST (New York / Eastern UTC-5)", -5),
            TimeZoneOption("CST", "CST (Chicago / Central UTC-6)", -6),
            TimeZoneOption("PST", "PST (Los Angeles / Pacific UTC-8)", -8),
            TimeZoneOption("GMT", "GMT (London / UTC+0)", 0),
            TimeZoneOption("CET", "CET (Paris, Berlin / UTC+1)", 1),
            TimeZoneOption("IST", "IST (New Delhi, Mumbai / UTC+5:30)", 5),
            TimeZoneOption("JST", "JST (Tokyo / UTC+9)", 9),
            TimeZoneOption("AEST", "AEST (Sydney / UTC+10)", 10)
        )
    }
}
