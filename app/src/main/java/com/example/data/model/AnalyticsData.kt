package com.example.data.model

data class PlatformMetric(
    val platform: SocialPlatform,
    val views: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val saves: Long,
    val engagementRate: Float,
    val postsCount: Int
)

data class TimeSeriesPoint(
    val label: String,
    val views: Long,
    val likes: Long,
    val engagementRate: Float
)

data class OverallAnalytics(
    val totalViews: Long,
    val totalLikes: Long,
    val totalComments: Long,
    val totalShares: Long,
    val totalSaves: Long,
    val totalFollowers: Long,
    val overallEngagementRate: Float,
    val viewsGrowthPercent: Float,
    val followersGrowthPercent: Float,
    val platformMetrics: List<PlatformMetric>,
    val timeSeries: List<TimeSeriesPoint>
)
