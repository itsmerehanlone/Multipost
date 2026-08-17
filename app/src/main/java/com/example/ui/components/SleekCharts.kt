package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformMetric
import com.example.data.model.TimeSeriesPoint
import com.example.ui.theme.*

@Composable
fun SleekAreaChart(
    points: List<TimeSeriesPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val maxViews = points.maxOfOrNull { it.views }?.toFloat() ?: 1f

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val width = size.width
            val height = size.height
            val stepX = width / (points.size - 1).coerceAtLeast(1)

            val strokePath = Path()
            val fillPath = Path()

            points.forEachIndexed { index, point ->
                val x = index * stepX
                val normalizedY = (point.views.toFloat() / maxViews).coerceIn(0f, 1f)
                val y = height - (normalizedY * (height * 0.85f))

                if (index == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    val prevX = (index - 1) * stepX
                    val prevNormY = (points[index - 1].views.toFloat() / maxViews).coerceIn(0f, 1f)
                    val prevY = height - (prevNormY * (height * 0.85f))

                    val controlX1 = prevX + (stepX / 2f)
                    val controlY1 = prevY
                    val controlX2 = prevX + (stepX / 2f)
                    val controlY2 = y

                    strokePath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                    fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                }
            }

            fillPath.lineTo(width, height)
            fillPath.close()

            // Draw Area Fill Gradient
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BrandPrimary.copy(alpha = 0.4f),
                        BrandPrimary.copy(alpha = 0.0f)
                    )
                )
            )

            // Draw Smooth Line
            drawPath(
                path = strokePath,
                brush = Brush.horizontalGradient(listOf(BrandPrimary, BrandSecondary, BrandAccent)),
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw points
            points.forEachIndexed { index, point ->
                val x = index * stepX
                val normalizedY = (point.views.toFloat() / maxViews).coerceIn(0f, 1f)
                val y = height - (normalizedY * (height * 0.85f))
                drawCircle(
                    color = DarkBg,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = BrandAccent,
                    radius = 3.5.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        // X Axis Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun SleekPlatformDistribution(
    metrics: List<PlatformMetric>,
    modifier: Modifier = Modifier
) {
    val totalViews = metrics.sumOf { it.views }.coerceAtLeast(1L)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Multi-segment horizontal bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            metrics.forEach { metric ->
                val weight = (metric.views.toFloat() / totalViews.toFloat()).coerceAtLeast(0.02f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(weight)
                        .background(metric.platform.brandColor)
                )
            }
        }

        // Legends
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            metrics.take(4).forEach { metric ->
                val percent = ((metric.views.toFloat() / totalViews.toFloat()) * 100).toInt()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(metric.platform.brandColor)
                    )
                    Text(
                        text = "${metric.platform.displayName.take(4)}: $percent%",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
