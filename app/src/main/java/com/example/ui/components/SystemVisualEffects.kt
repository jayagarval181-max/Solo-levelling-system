package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ActionEffectType {
    PURCHASE,
    SELL,
    MISSION_COMPLETE,
    WORKOUT_CHECK,
    DAILY_WORKOUT_CLEAR,
    HYDRATION_GOAL,
    HABIT_RECORDED,
    PENALTY_RECEIVED,
    PENALTY_CLEARED,
    DAILY_LOGIN_CLAIM,
    ITEM_USED,
    ITEM_EQUIPPED,
    MILESTONE_OTHER
}

data class ActionEffectEvent(
    val id: String = UUID.randomUUID().toString(),
    val type: ActionEffectType,
    val headline: String,
    val subline: String = "",
    val badgeText: String = ""
)

private data class AmbientParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val driftPhase: Float,
    val tintIndex: Int
)

private data class BurstParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val colorIndex: Int,
    val isDiamond: Boolean
)

@Composable
fun AmbientManaParticleLayer(
    rankColor: Color,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    val particles = remember {
        val rng = Random(2026)
        List(34) {
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.75f,
                radiusDp = 1.4f + rng.nextFloat() * 2.8f,
                alpha = 0.14f + rng.nextFloat() * 0.36f,
                driftPhase = rng.nextFloat() * (2f * PI.toFloat()),
                tintIndex = it % 3
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "ambient_mana_particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_flow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Subtle radial mana aura near top-center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.085f),
                    rankColor.copy(alpha = 0.045f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.18f),
                radius = size.width * 0.85f
            ),
            center = Offset(size.width * 0.5f, size.height * 0.18f),
            radius = size.width * 0.85f
        )

        particles.forEach { p ->
            val yProgress = (p.yOffset - phase * p.speed + 2f) % 1f
            val driftX = sin(phase * 2f * PI.toFloat() + p.driftPhase) * 14.dp.toPx()
            val px = (p.xFraction * size.width + driftX).coerceIn(0f, size.width)
            val py = yProgress * size.height
            val color = when (p.tintIndex) {
                0 -> accent
                1 -> rankColor
                else -> ElectricBlue
            }
            val rPx = p.radiusDp.dp.toPx()
            drawCircle(
                color = color.copy(alpha = p.alpha * 0.35f),
                radius = rPx * 2.4f,
                center = Offset(px, py)
            )
            drawCircle(
                color = color.copy(alpha = p.alpha),
                radius = rPx,
                center = Offset(px, py)
            )
        }
    }
}

@Composable
fun ActionEffectOverlay(
    effect: ActionEffectEvent?,
    modifier: Modifier = Modifier
) {
    val systemAccent = LocalSystemAccent.current
    val burstProgress = remember(effect?.id) { Animatable(0f) }

    LaunchedEffect(effect?.id) {
        if (effect != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
            )
        }
    }

    val burstParticles = remember(effect?.id) {
        val rng = Random(effect?.id.hashCode())
        List(28) {
            BurstParticle(
                angleRad = rng.nextFloat() * (2f * PI.toFloat()),
                speedFactor = 0.45f + rng.nextFloat() * 0.75f,
                sizeDp = 3f + rng.nextFloat() * 4.5f,
                colorIndex = it % 3,
                isDiamond = it % 2 == 0
            )
        }
    }

    val visual = effect?.let { styleForEffect(it.type, systemAccent) }

    // Full-screen non-touch-blocking kinetic burst canvas
    if (effect != null && visual != null) {
        val p = burstProgress.value
        val fade = (1f - (p - 0.55f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)

        Canvas(modifier = modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.38f)
            val maxRadius = size.minDimension * 0.52f

            // Penalty vignette flash vs luminous burst flash
            if (effect.type == ActionEffectType.PENALTY_RECEIVED) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, PenaltyCrimson.copy(alpha = 0.28f * fade)),
                        center = center,
                        radius = size.maxDimension * 0.75f
                    )
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(visual.primary.copy(alpha = 0.20f * fade), Color.Transparent),
                        center = center,
                        radius = maxRadius * (0.4f + p * 0.8f)
                    ),
                    radius = maxRadius * (0.4f + p * 0.8f),
                    center = center
                )
            }

            // Dual expanding shockwave rings
            val ringRadius1 = maxRadius * (0.18f + p * 0.82f)
            val ringRadius2 = maxRadius * (0.08f + p * 0.60f)
            drawCircle(
                color = visual.primary.copy(alpha = 0.65f * fade),
                radius = ringRadius1,
                center = center,
                style = Stroke(width = (4f * (1f - p * 0.6f)).dp.toPx())
            )
            drawCircle(
                color = visual.secondary.copy(alpha = 0.45f * fade),
                radius = ringRadius2,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Particle explosion
            burstParticles.forEach { bp ->
                val dist = maxRadius * p * bp.speedFactor
                val px = center.x + cos(bp.angleRad) * dist
                val py = center.y + sin(bp.angleRad) * dist - (if (effect.type == ActionEffectType.SELL || effect.type == ActionEffectType.PURCHASE) p * 45.dp.toPx() else 0f)
                val pColor = when (bp.colorIndex) {
                    0 -> visual.primary
                    1 -> visual.secondary
                    else -> Color.White
                }.copy(alpha = 0.90f * fade)
                val rPx = bp.sizeDp.dp.toPx() * (1f - p * 0.35f)
                if (bp.isDiamond) {
                    val diamond = Path().apply {
                        moveTo(px, py - rPx * 1.4f)
                        lineTo(px + rPx, py)
                        lineTo(px, py + rPx * 1.4f)
                        lineTo(px - rPx, py)
                        close()
                    }
                    drawPath(diamond, pColor)
                } else {
                    drawCircle(color = pColor, radius = rPx, center = Offset(px, py))
                }
            }
        }
    }

    // Animated Floating Kinetic Pill Banner at upper-center
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 66.dp, start = 20.dp, end = 20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = effect != null && visual != null,
            enter = slideInVertically(initialOffsetY = { -it / 2 }) + scaleIn(initialScale = 0.86f) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(tween(260))
        ) {
            if (effect != null && visual != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xF2060B17),
                                    visual.primary.copy(alpha = 0.18f),
                                    Color(0xF2060B17)
                                )
                            )
                        )
                        .border(1.4.dp, visual.primary.copy(alpha = 0.88f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(visual.primary.copy(alpha = 0.2f))
                                .border(1.dp, visual.primary, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = visual.icon,
                                contentDescription = effect.headline,
                                tint = visual.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = effect.headline,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = visual.primary
                            )
                            if (effect.subline.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = effect.subline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    if (effect.badgeText.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = effect.badgeText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = visual.secondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(visual.secondary.copy(alpha = 0.16f))
                                .border(1.dp, visual.secondary.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class EffectVisualSpec(
    val primary: Color,
    val secondary: Color,
    val icon: ImageVector
)

private fun styleForEffect(type: ActionEffectType, themeAccent: Color): EffectVisualSpec = when (type) {
    ActionEffectType.PURCHASE -> EffectVisualSpec(GoldCoin, SystemCyan, Icons.Rounded.ShoppingBag)
    ActionEffectType.SELL -> EffectVisualSpec(EmeraldSuccess, GoldCoin, Icons.Rounded.MonetizationOn)
    ActionEffectType.MISSION_COMPLETE -> EffectVisualSpec(SystemCyan, GoldCoin, Icons.Rounded.CheckCircle)
    ActionEffectType.WORKOUT_CHECK -> EffectVisualSpec(themeAccent, EmeraldSuccess, Icons.Rounded.FitnessCenter)
    ActionEffectType.DAILY_WORKOUT_CLEAR -> EffectVisualSpec(EmeraldSuccess, SystemCyan, Icons.Rounded.FitnessCenter)
    ActionEffectType.HYDRATION_GOAL -> EffectVisualSpec(Color(0xFF38BDF8), EmeraldSuccess, Icons.Rounded.WaterDrop)
    ActionEffectType.HABIT_RECORDED -> EffectVisualSpec(RoyalPurple, themeAccent, Icons.Rounded.AutoAwesome)
    ActionEffectType.PENALTY_RECEIVED -> EffectVisualSpec(PenaltyCrimson, Color(0xFFF97316), Icons.Rounded.Warning)
    ActionEffectType.PENALTY_CLEARED -> EffectVisualSpec(EmeraldSuccess, GoldCoin, Icons.Rounded.Shield)
    ActionEffectType.DAILY_LOGIN_CLAIM -> EffectVisualSpec(GoldCoin, themeAccent, Icons.Rounded.CalendarToday)
    ActionEffectType.ITEM_USED -> EffectVisualSpec(RoyalPurple, SystemCyan, Icons.Rounded.Bolt)
    ActionEffectType.ITEM_EQUIPPED -> EffectVisualSpec(themeAccent, GoldCoin, Icons.Rounded.Shield)
    ActionEffectType.MILESTONE_OTHER -> EffectVisualSpec(themeAccent, GoldCoin, Icons.Rounded.AutoAwesome)
}
