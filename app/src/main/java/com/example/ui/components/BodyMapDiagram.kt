package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BodyPartStateEntity
import com.example.domain.BodyRegion
import com.example.domain.BodyViewSide
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class HitRectZone(
    val region: BodyRegion,
    val rectsNormalized: List<Rect>
)

private val frontHitZones = listOf(
    HitRectZone(BodyRegion.SHOULDERS, listOf(Rect(0.24f, 0.16f, 0.41f, 0.25f), Rect(0.59f, 0.16f, 0.76f, 0.25f))),
    HitRectZone(BodyRegion.CHEST, listOf(Rect(0.36f, 0.21f, 0.64f, 0.34f))),
    HitRectZone(BodyRegion.BICEPS, listOf(Rect(0.20f, 0.25f, 0.34f, 0.39f), Rect(0.66f, 0.25f, 0.80f, 0.39f))),
    HitRectZone(BodyRegion.FOREARMS, listOf(Rect(0.16f, 0.39f, 0.32f, 0.54f), Rect(0.68f, 0.39f, 0.84f, 0.54f))),
    HitRectZone(BodyRegion.CORE_ABS, listOf(Rect(0.37f, 0.34f, 0.63f, 0.52f))),
    HitRectZone(BodyRegion.LEGS, listOf(Rect(0.34f, 0.53f, 0.66f, 0.74f))),
    HitRectZone(BodyRegion.CALVES, listOf(Rect(0.34f, 0.74f, 0.66f, 0.92f)))
)

private val backHitZones = listOf(
    HitRectZone(BodyRegion.SHOULDERS, listOf(Rect(0.24f, 0.16f, 0.41f, 0.25f), Rect(0.59f, 0.16f, 0.76f, 0.25f))),
    HitRectZone(BodyRegion.BACK, listOf(Rect(0.36f, 0.21f, 0.64f, 0.48f))),
    HitRectZone(BodyRegion.BICEPS, listOf(Rect(0.20f, 0.25f, 0.34f, 0.39f), Rect(0.66f, 0.25f, 0.80f, 0.39f))),
    HitRectZone(BodyRegion.FOREARMS, listOf(Rect(0.16f, 0.39f, 0.32f, 0.54f), Rect(0.68f, 0.39f, 0.84f, 0.54f))),
    HitRectZone(BodyRegion.LEGS, listOf(Rect(0.34f, 0.50f, 0.66f, 0.74f))),
    HitRectZone(BodyRegion.CALVES, listOf(Rect(0.34f, 0.74f, 0.66f, 0.92f)))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveBodyMapPanel(
    viewSide: BodyViewSide,
    selectedRegion: BodyRegion,
    statesByRegion: Map<String, BodyPartStateEntity>,
    onToggleViewSide: (BodyViewSide) -> Unit,
    onSelectRegion: (BodyRegion) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    val selectedState = statesByRegion[selectedRegion.code]
    val selectedScore = selectedState?.currentScore ?: 0

    HoloPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.65f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "INTERACTIVE BODY MAP",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Text(
                        text = "Game activity diagram • Tracks configured workouts",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // Front / Back View Toggle
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ViewSideButton(
                    label = "FRONT",
                    icon = Icons.Rounded.FlipToFront,
                    selected = viewSide == BodyViewSide.FRONT,
                    accent = accent,
                    onClick = { onToggleViewSide(BodyViewSide.FRONT) },
                    testTag = "body_view_front"
                )
                ViewSideButton(
                    label = "BACK",
                    icon = Icons.Rounded.FlipToBack,
                    selected = viewSide == BodyViewSide.BACK,
                    accent = accent,
                    onClick = { onToggleViewSide(BodyViewSide.BACK) },
                    testTag = "body_view_back"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Selected Part Highlight Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SELECTED: ${selectedRegion.displayName.uppercase()} (${viewSide.label})",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$selectedScore / 100",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Neutral Stylized Game Silhouette Canvas with Hit-Tested Zones
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        listOf(PanelNavyElevated.copy(alpha = 0.9f), ObsidianVoid)
                    )
                )
                .border(1.dp, HoloBorderDim, RoundedCornerShape(12.dp))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = viewSide,
                animationSpec = tween(260),
                label = "body_view_crossfade"
            ) { side ->
                SilhouetteCanvasInteractive(
                    viewSide = side,
                    selectedRegion = selectedRegion,
                    statesByRegion = statesByRegion,
                    accent = accent,
                    onSelectRegion = onSelectRegion
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "QUICK-TAP BODY REGIONS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BodyRegion.ordered.forEach { region ->
                val isSelected = region == selectedRegion
                val score = statesByRegion[region.code]?.currentScore ?: 0
                RegionChipButton(
                    region = region,
                    score = score,
                    selected = isSelected,
                    accent = accent,
                    onClick = { onSelectRegion(region) }
                )
            }
        }
    }
}

@Composable
private fun ViewSideButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else PanelNavyElevated)
            .border(1.dp, if (selected) accent else HoloBorderDim, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else TextSecondary
        )
    }
}

@Composable
private fun RegionChipButton(
    region: BodyRegion,
    score: Int,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val border = if (selected) accent else HoloBorderDim
    val bg = if (selected) accent.copy(alpha = 0.2f) else PanelNavyElevated
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.2.dp, border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = "Select ${region.displayName}, score $score of 100"
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("region_chip_${region.code}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = region.displayName,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TextPrimary else TextSecondary
        )
        Text(
            text = "$score",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) accent else if (score > 0) EmeraldSuccess else TextMuted
        )
    }
}

@Composable
private fun SilhouetteCanvasInteractive(
    viewSide: BodyViewSide,
    selectedRegion: BodyRegion,
    statesByRegion: Map<String, BodyPartStateEntity>,
    accent: Color,
    onSelectRegion: (BodyRegion) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "silhouette_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zone_pulse"
    )
    val zones = if (viewSide == BodyViewSide.FRONT) frontHitZones else backHitZones

    Canvas(
        modifier = Modifier
            .fillMaxWidth(0.72f)
            .aspectRatio(0.76f)
            .semantics {
                contentDescription = "Interactive ${viewSide.label} Hunter silhouette diagram. Selected region: ${selectedRegion.displayName}"
            }
            .pointerInput(viewSide) {
                detectTapGestures { offset ->
                    val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val tapped = zones.firstOrNull { zone ->
                        zone.rectsNormalized.any { rect ->
                            nx >= rect.left && nx <= rect.right && ny >= rect.top && ny <= rect.bottom
                        }
                    }
                    if (tapped != null) {
                        onSelectRegion(tapped.region)
                    }
                }
            }
            .testTag("body_silhouette_canvas")
    ) {
        val w = size.width
        val h = size.height

        // Subtle coordinate grid behind silhouette
        val gridColor = accent.copy(alpha = 0.06f)
        for (i in 1..4) {
            val y = h * (i / 5f)
            drawLine(gridColor, Offset(w * 0.1f, y), Offset(w * 0.9f, y), 1.dp.toPx())
        }
        drawLine(accent.copy(alpha = 0.10f), Offset(w * 0.5f, h * 0.04f), Offset(w * 0.5f, h * 0.96f), 1.dp.toPx())

        // Stylized Neutral Head & Neck (Non-selectable frame)
        drawCircle(
            color = PanelNavy,
            radius = w * 0.072f,
            center = Offset(w * 0.5f, h * 0.095f)
        )
        drawCircle(
            color = accent.copy(alpha = 0.45f),
            radius = w * 0.072f,
            center = Offset(w * 0.5f, h * 0.095f),
            style = Stroke(1.6.dp.toPx())
        )
        // Neck connector
        drawRoundRect(
            color = PanelNavy,
            topLeft = Offset(w * 0.46f, h * 0.145f),
            size = Size(w * 0.08f, h * 0.045f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        fun regionColors(region: BodyRegion): Pair<Color, Color> {
            val isSel = region == selectedRegion
            val score = statesByRegion[region.code]?.currentScore ?: 0
            val fill = when {
                isSel -> accent.copy(alpha = 0.34f * pulse + 0.16f)
                score > 0 -> accent.copy(alpha = (0.08f + (score / 100f) * 0.18f))
                else -> Color(0xFF121E34)
            }
            val stroke = when {
                isSel -> accent
                score > 0 -> accent.copy(alpha = 0.65f)
                else -> accent.copy(alpha = 0.28f)
            }
            return fill to stroke
        }

        fun drawSymmetricCapsule(
            region: BodyRegion,
            left: Float,
            top: Float,
            width: Float,
            height: Float,
            radiusDp: Float = 8f
        ) {
            val (fill, stroke) = regionColors(region)
            val strokeW = if (region == selectedRegion) 2.2.dp.toPx() else 1.2.dp.toPx()
            // Left side (viewer's left)
            drawRoundRect(
                color = fill,
                topLeft = Offset(w * left, h * top),
                size = Size(w * width, h * height),
                cornerRadius = CornerRadius(radiusDp.dp.toPx())
            )
            drawRoundRect(
                color = stroke,
                topLeft = Offset(w * left, h * top),
                size = Size(w * width, h * height),
                cornerRadius = CornerRadius(radiusDp.dp.toPx()),
                style = Stroke(strokeW)
            )
            // Mirrored Right side
            val mirrorLeft = 1f - left - width
            drawRoundRect(
                color = fill,
                topLeft = Offset(w * mirrorLeft, h * top),
                size = Size(w * width, h * height),
                cornerRadius = CornerRadius(radiusDp.dp.toPx())
            )
            drawRoundRect(
                color = stroke,
                topLeft = Offset(w * mirrorLeft, h * top),
                size = Size(w * width, h * height),
                cornerRadius = CornerRadius(radiusDp.dp.toPx()),
                style = Stroke(strokeW)
            )
        }

        // 1. Shoulders
        drawSymmetricCapsule(BodyRegion.SHOULDERS, left = 0.255f, top = 0.175f, width = 0.135f, height = 0.068f, radiusDp = 12f)

        // 2. Biceps (upper arms)
        drawSymmetricCapsule(BodyRegion.BICEPS, left = 0.215f, top = 0.252f, width = 0.105f, height = 0.130f, radiusDp = 10f)

        // 3. Forearms (lower arms + stylized wrist end)
        drawSymmetricCapsule(BodyRegion.FOREARMS, left = 0.185f, top = 0.392f, width = 0.095f, height = 0.140f, radiusDp = 10f)

        // 4. Torso: Front shows Chest + Core/Abs; Back shows Back
        if (viewSide == BodyViewSide.FRONT) {
            // Chest armor plates
            drawSymmetricCapsule(BodyRegion.CHEST, left = 0.375f, top = 0.205f, width = 0.118f, height = 0.120f, radiusDp = 8f)

            // Core / Abs segmented center plate
            val (coreFill, coreStroke) = regionColors(BodyRegion.CORE_ABS)
            val coreStrokeW = if (selectedRegion == BodyRegion.CORE_ABS) 2.2.dp.toPx() else 1.2.dp.toPx()
            drawRoundRect(
                color = coreFill,
                topLeft = Offset(w * 0.388f, h * 0.338f),
                size = Size(w * 0.224f, h * 0.170f),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            drawRoundRect(
                color = coreStroke,
                topLeft = Offset(w * 0.388f, h * 0.338f),
                size = Size(w * 0.224f, h * 0.170f),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(coreStrokeW)
            )
            // Stylized tech segment lines inside Core
            drawLine(coreStroke.copy(alpha = 0.45f), Offset(w * 0.405f, h * 0.395f), Offset(w * 0.595f, h * 0.395f), 1.dp.toPx())
            drawLine(coreStroke.copy(alpha = 0.45f), Offset(w * 0.405f, h * 0.452f), Offset(w * 0.595f, h * 0.452f), 1.dp.toPx())
        } else {
            // Back armor shield polygon
            val (backFill, backStroke) = regionColors(BodyRegion.BACK)
            val backStrokeW = if (selectedRegion == BodyRegion.BACK) 2.2.dp.toPx() else 1.2.dp.toPx()
            val backPath = Path().apply {
                moveTo(w * 0.365f, h * 0.205f)
                lineTo(w * 0.635f, h * 0.205f)
                lineTo(w * 0.605f, h * 0.485f)
                lineTo(w * 0.395f, h * 0.485f)
                close()
            }
            drawPath(backPath, backFill)
            drawPath(backPath, backStroke, style = Stroke(backStrokeW))
            drawLine(backStroke.copy(alpha = 0.5f), Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.47f), 1.2.dp.toPx())
        }

        // Neutral pelvic hip bridge connector
        drawRoundRect(
            color = Color(0xFF10192D),
            topLeft = Offset(w * 0.382f, h * 0.514f),
            size = Size(w * 0.236f, h * 0.036f),
            cornerRadius = CornerRadius(6.dp.toPx())
        )

        // 5. Legs (thigh segments)
        drawSymmetricCapsule(BodyRegion.LEGS, left = 0.360f, top = 0.556f, width = 0.125f, height = 0.175f, radiusDp = 10f)

        // 6. Calves (lower legs)
        drawSymmetricCapsule(BodyRegion.CALVES, left = 0.368f, top = 0.742f, width = 0.108f, height = 0.165f, radiusDp = 10f)
    }
}
