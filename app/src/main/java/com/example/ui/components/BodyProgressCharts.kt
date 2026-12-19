package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

data class DailyChartPoint(
    val dateKey: String,
    val shortLabel: String,
    val score: Int? // null => no recorded data for this date (shown honestly as gap)
)

@Composable
fun BodyScoreTrendChart(
    points: List<DailyChartPoint>,
    lineColor: Color = LocalSystemAccent.current,
    emptyMessage: String = "Collecting daily history. Complete or submit Daily Missions to populate this chart.",
    modifier: Modifier = Modifier
) {
    val validPoints = points.filter { it.score != null }

    if (validPoints.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianVoid.copy(alpha = 0.85f))
            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val leftPad = 8.dp.toPx()
            val rightPad = 8.dp.toPx()
            val topPad = 10.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Reference guide lines (0, 50, 100)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = topPad + chartH * frac
                drawLine(
                    color = HoloBorderDim.copy(alpha = 0.5f),
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val count = points.size.coerceAtLeast(2)
            val stepX = chartW / (count - 1).coerceAtLeast(1)

            // Connect consecutive valid segments cleanly while leaving gaps for null days
            var segmentPath = Path()
            var hasActiveSegment = false
            val dotOffsets = mutableListOf<Pair<Offset, Boolean>>()

            points.forEachIndexed { idx, pt ->
                val x = if (points.size == 1) leftPad + chartW / 2f else leftPad + idx * stepX
                val s = pt.score
                if (s != null) {
                    val y = topPad + chartH * (1f - (s.coerceIn(0, 100) / 100f))
                    val offset = Offset(x, y)
                    if (!hasActiveSegment) {
                        segmentPath = Path().apply { moveTo(offset.x, offset.y) }
                        hasActiveSegment = true
                    } else {
                        segmentPath.lineTo(offset.x, offset.y)
                    }
                    dotOffsets.add(offset to (idx == points.lastIndex))
                } else {
                    if (hasActiveSegment) {
                        drawPath(
                            path = segmentPath,
                            brush = Brush.horizontalGradient(listOf(lineColor.copy(alpha = 0.7f), lineColor)),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        hasActiveSegment = false
                    }
                    // Subtle baseline marker showing "No data" gap honestly
                    drawCircle(
                        color = TextMuted.copy(alpha = 0.35f),
                        radius = 2.dp.toPx(),
                        center = Offset(x, topPad + chartH)
                    )
                }
            }

            if (hasActiveSegment) {
                drawPath(
                    path = segmentPath,
                    brush = Brush.horizontalGradient(listOf(lineColor.copy(alpha = 0.7f), lineColor)),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            dotOffsets.forEach { (ptOffset, isLatest) ->
                drawCircle(
                    color = ObsidianVoid,
                    radius = if (isLatest) 5.5.dp.toPx() else 3.8.dp.toPx(),
                    center = ptOffset
                )
                drawCircle(
                    color = if (isLatest) Color.White else lineColor,
                    radius = if (isLatest) 4.dp.toPx() else 2.6.dp.toPx(),
                    center = ptOffset
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.firstOrNull()?.shortLabel ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = "Scale: 0–100 (gaps = no recorded data)",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = points.lastOrNull()?.shortLabel ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
