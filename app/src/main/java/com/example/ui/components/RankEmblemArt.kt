package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SubtleSilver
import com.example.ui.theme.SystemCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RankVisualTheme(
    val code: String,
    val primary: Color,
    val secondary: Color,
    val emblemTitle: String,
    val bgTint: Color
)

fun rankVisualTheme(rankCode: String): RankVisualTheme = when (rankCode.uppercase()) {
    "E" -> RankVisualTheme("E", SubtleSilver, Color(0xFF64748B), "Steel Spark Crest", Color(0xFF1E293B))
    "D" -> RankVisualTheme("D", Color(0xFF34D399), Color(0xFF059669), "Emerald Bastion Seal", Color(0xFF064E3B))
    "C" -> RankVisualTheme("C", ElectricBlue, Color(0xFF60A5FA), "Cobalt Wing Insignia", Color(0xFF1E3A8A))
    "B" -> RankVisualTheme("B", SystemCyan, Color(0xFF22D3EE), "Phantom Reticle Star", Color(0xFF164E63))
    "A" -> RankVisualTheme("A", RoyalPurple, Color(0xFFC084FC), "Amethyst Sovereign Crest", Color(0xFF4C1D95))
    "S" -> RankVisualTheme("S", MonarchViolet, Color(0xFF38BDF8), "Shadow Monarch Halo", Color(0xFF312E81))
    "K" -> RankVisualTheme("K", Color(0xFFF97316), Color(0xFFFBBF24), "Ashen Flame Crown", Color(0xFF7C2D12))
    "R" -> RankVisualTheme("R", GoldCoin, Color(0xFFFEF08A), "Radiant Solar Aureole", Color(0xFF713F12))
    "W" -> RankVisualTheme("W", Color(0xFFF43F5E), Color(0xFFA855F7), "Worldbreaker Rift Seal", Color(0xFF881337))
    "V" -> RankVisualTheme("V", Color(0xFFE879F9), Color(0xFF00E5FF), "Void Apex Singularity", Color(0xFF3B0764))
    else -> RankVisualTheme("E", SubtleSilver, Color(0xFF64748B), "Hunter Crest", Color(0xFF1E293B))
}

@Composable
fun RankLogoEmblem(
    rankCode: String,
    size: Dp = 44.dp,
    animated: Boolean = true,
    showCodeOverlay: Boolean = true,
    modifier: Modifier = Modifier
) {
    val theme = rankVisualTheme(rankCode)
    val transition = rememberInfiniteTransition(label = "rank_emblem_$rankCode")
    val orbitDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (rankCode in listOf("S", "W", "V")) 8000 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val effOrbit = if (animated) orbitDeg else 0f
    val effPulse = if (animated) pulse else 0.88f

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.primary.copy(alpha = 0.34f * effPulse),
                        theme.secondary.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.05f
                ),
                radius = r * 1.05f,
                center = c
            )

            when (rankCode.uppercase()) {
                "E" -> drawERankCrest(c, r, theme, effPulse)
                "D" -> drawDRankCrest(c, r, theme, effPulse)
                "C" -> drawCRankCrest(c, r, theme, effOrbit)
                "B" -> drawBRankCrest(c, r, theme, effOrbit)
                "A" -> drawARankCrest(c, r, theme, effPulse)
                "S" -> drawSRankCrest(c, r, theme, effOrbit, effPulse)
                "K" -> drawKRankCrest(c, r, theme, effPulse)
                "R" -> drawRRankCrest(c, r, theme, effOrbit, effPulse)
                "W" -> drawWRankCrest(c, r, theme, effOrbit, effPulse)
                "V" -> drawVRankCrest(c, r, theme, effOrbit, effPulse)
                else -> drawERankCrest(c, r, theme, effPulse)
            }
        }

        if (showCodeOverlay) {
            val fontSp = (size.value * 0.36f).coerceIn(10f, 34f).sp
            Text(
                text = rankCode.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = fontSp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White
            )
        }
    }
}

private fun DrawScope.polygonPath(center: Offset, radius: Float, sides: Int, rotationDeg: Float = -90f): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angle = ((rotationDeg + i * (360f / sides)) * PI / 180.0).toFloat()
        val x = center.x + radius * cos(angle)
        val y = center.y + radius * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.starPath(center: Offset, outerR: Float, innerR: Float, points: Int, rotationDeg: Float = -90f): Path {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val radius = if (i % 2 == 0) outerR else innerR
        val angle = ((rotationDeg + i * (360f / total)) * PI / 180.0).toFloat()
        val x = center.x + radius * cos(angle)
        val y = center.y + radius * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawERankCrest(c: Offset, r: Float, theme: RankVisualTheme, pulse: Float) {
    val oct = polygonPath(c, r * 0.80f, 8, -67.5f)
    drawPath(oct, ObsidianVoid.copy(alpha = 0.92f))
    drawPath(oct, theme.primary.copy(alpha = 0.85f), style = Stroke(r * 0.08f, join = StrokeJoin.Round))
    // Twin chevrons
    val chevron = Path().apply {
        moveTo(c.x - r * 0.34f, c.y + r * 0.25f)
        lineTo(c.x, c.y - r * 0.32f)
        lineTo(c.x + r * 0.34f, c.y + r * 0.25f)
    }
    drawPath(chevron, theme.secondary.copy(alpha = 0.5f * pulse), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
}

private fun DrawScope.drawDRankCrest(c: Offset, r: Float, theme: RankVisualTheme, pulse: Float) {
    val shield = Path().apply {
        moveTo(c.x, c.y - r * 0.86f)
        lineTo(c.x + r * 0.72f, c.y - r * 0.38f)
        lineTo(c.x + r * 0.52f, c.y + r * 0.48f)
        lineTo(c.x, c.y + r * 0.88f)
        lineTo(c.x - r * 0.52f, c.y + r * 0.48f)
        lineTo(c.x - r * 0.72f, c.y - r * 0.38f)
        close()
    }
    drawPath(shield, Brush.verticalGradient(listOf(theme.bgTint, ObsidianVoid)))
    drawPath(shield, theme.primary, style = Stroke(r * 0.09f, join = StrokeJoin.Miter))
    val inner = polygonPath(c, r * 0.50f, 4, -90f)
    drawPath(inner, theme.secondary.copy(alpha = 0.35f * pulse))
    drawPath(inner, theme.primary.copy(alpha = 0.7f), style = Stroke(r * 0.04f))
}

private fun DrawScope.drawCRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float) {
    // Winged cobalt diamond
    val wings = Path().apply {
        moveTo(c.x - r * 0.90f, c.y - r * 0.25f)
        lineTo(c.x - r * 0.38f, c.y - r * 0.12f)
        lineTo(c.x, c.y - r * 0.88f)
        lineTo(c.x + r * 0.38f, c.y - r * 0.12f)
        lineTo(c.x + r * 0.90f, c.y - r * 0.25f)
        lineTo(c.x + r * 0.56f, c.y + r * 0.42f)
        lineTo(c.x, c.y + r * 0.86f)
        lineTo(c.x - r * 0.56f, c.y + r * 0.42f)
        close()
    }
    drawPath(wings, Brush.radialGradient(listOf(theme.bgTint, ObsidianVoid), c, r))
    drawPath(wings, Brush.linearGradient(listOf(theme.secondary, theme.primary)), style = Stroke(r * 0.08f, join = StrokeJoin.Round))
    rotate(orbit, c) {
        drawArc(
            color = theme.secondary.copy(alpha = 0.75f),
            startAngle = 0f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.62f),
            size = androidx.compose.ui.geometry.Size(r * 1.24f, r * 1.24f),
            style = Stroke(r * 0.05f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float) {
    // Dual counter-rotating phantom triangles
    rotate(orbit * 0.5f, c) {
        val tri1 = polygonPath(c, r * 0.86f, 3, -90f)
        drawPath(tri1, theme.primary.copy(alpha = 0.20f))
        drawPath(tri1, theme.primary, style = Stroke(r * 0.07f, join = StrokeJoin.Round))
    }
    rotate(-orbit * 0.5f, c) {
        val tri2 = polygonPath(c, r * 0.86f, 3, 90f)
        drawPath(tri2, theme.secondary.copy(alpha = 0.85f), style = Stroke(r * 0.06f, join = StrokeJoin.Round))
    }
    drawCircle(ObsidianVoid.copy(alpha = 0.88f), radius = r * 0.46f, center = c)
    drawCircle(theme.primary, radius = r * 0.46f, center = c, style = Stroke(r * 0.06f))
}

private fun DrawScope.drawARankCrest(c: Offset, r: Float, theme: RankVisualTheme, pulse: Float) {
    // Crowned Royal Amethyst Hexagon
    val hex = polygonPath(c, r * 0.80f, 6, -90f)
    drawPath(hex, Brush.radialGradient(listOf(theme.bgTint, ObsidianVoid), c, r * 0.8f))
    drawPath(hex, theme.primary, style = Stroke(r * 0.09f, join = StrokeJoin.Round))
    // Crown spikes at top
    val crown = Path().apply {
        moveTo(c.x - r * 0.42f, c.y - r * 0.52f)
        lineTo(c.x - r * 0.30f, c.y - r * 0.90f)
        lineTo(c.x, c.y - r * 0.72f)
        lineTo(c.x + r * 0.30f, c.y - r * 0.90f)
        lineTo(c.x + r * 0.42f, c.y - r * 0.52f)
    }
    drawPath(crown, theme.secondary.copy(alpha = pulse), style = Stroke(r * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Crossed subtle diagonal lances
    drawLine(theme.secondary.copy(alpha = 0.45f), Offset(c.x - r * 0.58f, c.y + r * 0.58f), Offset(c.x + r * 0.58f, c.y - r * 0.58f), r * 0.05f)
    drawLine(theme.secondary.copy(alpha = 0.45f), Offset(c.x + r * 0.58f, c.y + r * 0.58f), Offset(c.x - r * 0.58f, c.y - r * 0.58f), r * 0.05f)
}

private fun DrawScope.drawSRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float, pulse: Float) {
    // Shadow Monarch 6-point rotating astral seal
    rotate(orbit * 0.4f, c) {
        val star = starPath(c, r * 0.92f, r * 0.46f, 6)
        drawPath(star, Brush.radialGradient(listOf(theme.primary.copy(alpha = 0.45f * pulse), ObsidianVoid), c, r))
        drawPath(star, Brush.linearGradient(listOf(theme.primary, theme.secondary)), style = Stroke(r * 0.075f, join = StrokeJoin.Round))
    }
    drawCircle(ObsidianVoid.copy(alpha = 0.9f), radius = r * 0.48f, center = c)
    drawCircle(theme.secondary, radius = r * 0.48f, center = c, style = Stroke(r * 0.07f))
    drawCircle(theme.primary.copy(alpha = 0.6f * pulse), radius = r * 0.62f, center = c, style = Stroke(r * 0.03f))
}

private fun DrawScope.drawKRankCrest(c: Offset, r: Float, theme: RankVisualTheme, pulse: Float) {
    // Jagged Ember Flame Crest
    val flame = starPath(c, r * 0.92f, r * 0.55f, 7, -90f)
    drawPath(flame, Brush.verticalGradient(listOf(theme.secondary.copy(alpha = 0.35f * pulse), theme.bgTint, ObsidianVoid)))
    drawPath(flame, Brush.verticalGradient(listOf(theme.secondary, theme.primary)), style = Stroke(r * 0.08f, join = StrokeJoin.Round))
    val innerHex = polygonPath(c, r * 0.48f, 6, 0f)
    drawPath(innerHex, ObsidianVoid.copy(alpha = 0.9f))
    drawPath(innerHex, theme.secondary, style = Stroke(r * 0.05f))
}

private fun DrawScope.drawRRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float, pulse: Float) {
    // Radiant 8-Ray Golden Sunburst + Imperial Diamond
    rotate(orbit * 0.3f, c) {
        val sun = starPath(c, r * 0.94f, r * 0.58f, 8)
        drawPath(sun, Brush.radialGradient(listOf(theme.secondary.copy(alpha = 0.4f * pulse), theme.primary.copy(alpha = 0.15f), Color.Transparent), c, r))
        drawPath(sun, Brush.linearGradient(listOf(theme.secondary, theme.primary)), style = Stroke(r * 0.07f, join = StrokeJoin.Round))
    }
    val diamond = polygonPath(c, r * 0.55f, 4, -90f)
    drawPath(diamond, ObsidianVoid.copy(alpha = 0.92f))
    drawPath(diamond, theme.secondary, style = Stroke(r * 0.07f))
}

private fun DrawScope.drawWRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float, pulse: Float) {
    // Worldbreaker Dimensional Rift Emblem
    val outer = polygonPath(c, r * 0.88f, 6, -90f)
    drawPath(outer, Brush.radialGradient(listOf(theme.bgTint, ObsidianVoid), c, r))
    drawPath(outer, Brush.linearGradient(listOf(theme.primary, theme.secondary)), style = Stroke(r * 0.085f))
    rotate(-orbit * 0.6f, c) {
        val rift = starPath(c, r * 0.84f, r * 0.34f, 4, 45f)
        drawPath(rift, theme.primary.copy(alpha = 0.35f * pulse))
        drawPath(rift, theme.secondary, style = Stroke(r * 0.055f))
    }
    drawCircle(ObsidianVoid.copy(alpha = 0.9f), radius = r * 0.42f, center = c)
    drawCircle(theme.primary, radius = r * 0.42f, center = c, style = Stroke(r * 0.06f))
}

private fun DrawScope.drawVRankCrest(c: Offset, r: Float, theme: RankVisualTheme, orbit: Float, pulse: Float) {
    // Void Apex Celestial Singularity (twin tilted ellipses + 10-point apex crown)
    val apexStar = starPath(c, r * 0.95f, r * 0.56f, 10, -90f)
    drawPath(apexStar, Brush.radialGradient(listOf(theme.primary.copy(alpha = 0.45f * pulse), theme.secondary.copy(alpha = 0.18f), ObsidianVoid), c, r))
    drawPath(apexStar, Brush.sweepGradient(listOf(theme.primary, theme.secondary, GoldCoin, theme.primary), c), style = Stroke(r * 0.07f))

    rotate(orbit, c) {
        drawArc(
            brush = Brush.linearGradient(listOf(theme.secondary, theme.primary)),
            startAngle = 0f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
            size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.44f),
            style = Stroke(r * 0.06f, cap = StrokeCap.Round)
        )
        drawArc(
            brush = Brush.linearGradient(listOf(GoldCoin, theme.secondary)),
            startAngle = 180f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
            size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.44f),
            style = Stroke(r * 0.06f, cap = StrokeCap.Round)
        )
    }
    drawCircle(ObsidianVoid.copy(alpha = 0.94f), radius = r * 0.46f, center = c)
    drawCircle(Brush.linearGradient(listOf(theme.secondary, theme.primary)), radius = r * 0.46f, center = c, style = Stroke(r * 0.07f))
}
