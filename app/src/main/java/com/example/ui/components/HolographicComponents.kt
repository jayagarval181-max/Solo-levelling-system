package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.data.LevelUpCelebrationEvent
import com.example.data.RankUpCelebrationEvent
import com.example.data.SystemNotificationEvent
import com.example.domain.ItemRarity
import com.example.domain.LootBoxOutcome
import com.example.domain.RandomMissionTemplate
import com.example.domain.RpgCatalog
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GraphiteDark
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloGoldBorder
import com.example.ui.theme.IceHolo
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelGlass
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SubtleSilver
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

fun rarityColor(rarityName: String): Color = when (rarityName.uppercase()) {
    ItemRarity.LEGENDARY.name, "LEGENDARY" -> RarityLegendary
    ItemRarity.EPIC.name, "EPIC" -> RarityEpic
    ItemRarity.RARE.name, "RARE" -> RarityRare
    ItemRarity.UNCOMMON.name, "UNCOMMON" -> RarityUncommon
    else -> RarityCommon
}

fun rankColor(rankCode: String): Color = rankVisualTheme(rankCode).primary

@Composable
fun SystemBackground(
    rankCode: String = "E",
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalSystemAccent.current
    val rColor = rankColor(rankCode)
    val infiniteTransition = rememberInfiniteTransition(label = "bg_pulse")
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightBlack, ObsidianVoid, Color(0xFF070C17))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 64.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = accent.copy(alpha = 0.035f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = ElectricBlue.copy(alpha = 0.03f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
            val beamY = size.height * scanOffset
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accent.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    startY = (beamY - 90f).coerceAtLeast(0f),
                    endY = beamY + 90f
                )
            )
        }
        AmbientManaParticleLayer(rankColor = rColor)
        content()
    }
}

@Composable
fun HoloPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = LocalSystemAccent.current.copy(alpha = 0.48f),
    backgroundColor: Color = PanelGlass,
    animateBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "holo_border")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val effectiveBorder = if (animateBorder) borderColor.copy(alpha = glowAlpha) else borderColor

    val baseMod = modifier
        .let { if (testTag != null) it.testTag(testTag) else it }
        .clip(RoundedCornerShape(14.dp))
        .background(
            Brush.verticalGradient(
                listOf(backgroundColor, GraphiteDark.copy(alpha = 0.88f))
            )
        )
        .border(0.9.dp, effectiveBorder, RoundedCornerShape(14.dp))
        .drawBehind {
            val bracket = 10.dp.toPx()
            val stroke = 1.8.dp.toPx()
            val cornerAccent = effectiveBorder.copy(alpha = 0.9f)
            drawLine(cornerAccent, Offset(0f, 0f), Offset(bracket, 0f), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(0f, 0f), Offset(0f, bracket), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(size.width - bracket, 0f), Offset(size.width, 0f), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(size.width, 0f), Offset(size.width, bracket), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(0f, size.height), Offset(bracket, size.height), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(0f, size.height - bracket), Offset(0f, size.height), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(size.width - bracket, size.height), Offset(size.width, size.height), stroke, StrokeCap.Square)
            drawLine(cornerAccent, Offset(size.width, size.height - bracket), Offset(size.width, size.height), stroke, StrokeCap.Square)
        }
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseMod.padding(contentPadding),
        content = content
    )
}

@Composable
fun HoloPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = LocalSystemAccent.current,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor.copy(alpha = 0.16f),
            contentColor = if (accentColor == GoldCoin) GoldCoin else IceHolo,
            disabledContainerColor = GraphiteDark.copy(alpha = 0.55f),
            disabledContentColor = TextMuted
        ),
        border = BorderStroke(1.dp, if (enabled) accentColor.copy(alpha = 0.85f) else TextMuted.copy(alpha = 0.35f)),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RankBadge(
    rankCode: String,
    size: Dp = 38.dp,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    RankLogoEmblem(
        rankCode = rankCode,
        size = size,
        animated = animated,
        showCodeOverlay = true,
        modifier = modifier
    )
}

@Composable
fun LootChestArt(
    isGold: Boolean,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val bodyColor = if (isGold) MetallicGold else SubtleSilver
    val trimColor = if (isGold) Color(0xFFFEF08A) else Color(0xFFF8FAFC)
    val glowColor = if (isGold) GoldCoin else SystemCyan

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Soft aura
        drawCircle(
            color = glowColor.copy(alpha = 0.18f),
            radius = w * 0.48f,
            center = Offset(w / 2f, h / 2f)
        )
        // Chest lid
        drawRoundRect(
            color = bodyColor.copy(alpha = 0.9f),
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Chest base
        drawRoundRect(
            color = bodyColor.copy(alpha = 0.72f),
            topLeft = Offset(w * 0.16f, h * 0.46f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Trim & lock clasp
        drawRoundRect(
            color = trimColor,
            topLeft = Offset(w * 0.14f, h * 0.43f),
            size = Size(w * 0.72f, h * 0.07f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = trimColor,
            topLeft = Offset(w * 0.43f, h * 0.40f),
            size = Size(w * 0.14f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
fun SystemHeaderBar(
    title: String,
    slCoins: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    val accent = LocalSystemAccent.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Navigate back",
                tint = accent
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "[SYSTEM // V2.0]",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        CoinBadge(slCoins = slCoins)

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onToggleSound,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .testTag("sound_toggle_button")
        ) {
            Icon(
                imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = if (soundEnabled) "Mute system sound" else "Enable system sound",
                tint = if (soundEnabled) accent else TextMuted
            )
        }
    }
}

@Composable
fun CoinBadge(slCoins: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(PanelNavyElevated)
            .border(1.dp, HoloGoldBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = "SL Coins",
            tint = GoldCoin,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$slCoins",
            style = MaterialTheme.typography.labelMedium,
            color = GoldCoin
        )
    }
}

@Composable
fun RestTimerBanner(
    remainingSeconds: Int,
    restTitle: String,
    onStopEarly: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (remainingSeconds <= 0) return
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    HoloPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = EmeraldSuccess,
        animateBorder = true,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Rest timer",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = restTitle.ifBlank { "SYSTEM REST TIMER" }.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess
                    )
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
            OutlinedButton(
                onClick = onStopEarly,
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("END REST", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
            }
        }
    }
}

@Composable
fun MobileTimeTimerBanner(
    remainingSeconds: Int,
    onStopEarly: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (remainingSeconds <= 0) return
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    HoloPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = RoyalPurple,
        animateBorder = true,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = "Mobile Time timer",
                    tint = RoyalPurple,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "MOBILE TIME ALLOWANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple
                    )
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
            OutlinedButton(
                onClick = onStopEarly,
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.6f)),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("END", style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
            }
        }
    }
}

@Composable
fun SystemNotificationBanner(
    notification: SystemNotificationEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val systemAccent = LocalSystemAccent.current
    AnimatedVisibility(
        visible = notification != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        notification?.let { event ->
            val accent = if (event.isPenalty) PenaltyCrimson else systemAccent
            HoloPanel(
                borderColor = accent,
                backgroundColor = Color(0xF5070D1B),
                animateBorder = true,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                onClick = onDismiss,
                testTag = "system_notification_banner"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (event.isPenalty) Icons.Rounded.Warning else Icons.Rounded.Bolt,
                        contentDescription = "System notification",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "[SYSTEM] ${event.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Text(
                            text = event.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notification",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SystemConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "YES",
    dismissLabel: String = "NO",
    accentColor: Color = LocalSystemAccent.current,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 420.dp),
            borderColor = accentColor,
            backgroundColor = Color(0xFA080E1E),
            animateBorder = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = "[SYSTEM CONFIRMATION]",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, TextMuted),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("confirm_no_button")
                ) {
                    Text(dismissLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
                HoloPrimaryButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_yes_button"
                )
            }
        }
    }
}

@Composable
fun RandomMissionModal(
    mission: RandomMissionTemplate,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val accent = LocalSystemAccent.current
    Dialog(onDismissRequest = onReject) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 440.dp),
            borderColor = accent,
            backgroundColor = Color(0xFA071022),
            animateBorder = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Random Mission",
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "[SYSTEM] RANDOM QUEST",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mission.title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mission.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(PanelNavyElevated)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "REWARD: +${mission.coinReward} SL COINS",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldCoin
                )
                Text(
                    text = "+${mission.expReward} EXP",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    border = BorderStroke(1.dp, PenaltyCrimson.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("reject_random_mission_button")
                ) {
                    Text("REJECT", style = MaterialTheme.typography.labelLarge, color = PenaltyCrimson)
                }
                HoloPrimaryButton(
                    text = "ACCEPT",
                    onClick = onAccept,
                    accentColor = accent,
                    modifier = Modifier.weight(1f),
                    testTag = "accept_random_mission_button"
                )
            }
        }
    }
}

@Composable
fun CelebrationRaysBackground(
    primaryColor: Color,
    secondaryColor: Color = GoldCoin,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "celebration_rays")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rays_spin"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rays_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height * 0.42f)
        val rayLen = size.maxDimension * 0.72f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.25f * pulse), Color.Transparent),
                center = c,
                radius = rayLen * 0.7f
            ),
            radius = rayLen * 0.7f,
            center = c
        )
        rotate(spin, c) {
            val rayCount = 12
            for (i in 0 until rayCount) {
                val angle = ((i * (360f / rayCount)) * PI / 180.0).toFloat()
                val end = Offset(c.x + rayLen * cos(angle), c.y + rayLen * sin(angle))
                val col = if (i % 2 == 0) primaryColor else secondaryColor
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(col.copy(alpha = 0.24f * pulse), Color.Transparent),
                        start = c,
                        end = end
                    ),
                    start = c,
                    end = end,
                    strokeWidth = 10.dp.toPx()
                )
            }
        }
    }
}

@Composable
fun AwakeningOverlay(
    playerFullName: String,
    rankCode: String,
    onDismiss: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val rankTheme = rankVisualTheme(rankCode)
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = scaleIn(initialScale = 0.72f) + fadeIn(tween(320))) {
            HoloPanel(
                modifier = Modifier.widthIn(max = 440.dp),
                borderColor = accent,
                backgroundColor = Color(0xFC050A17),
                animateBorder = true,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CelebrationRaysBackground(primaryColor = accent, secondaryColor = rankTheme.primary, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "[SYSTEM AWAKENING COMPLETE]",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "WELCOME, HUNTER",
                            style = MaterialTheme.typography.displayMedium,
                            color = GoldCoin,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        RankBadge(rankCode = rankCode, size = 92.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = rankTheme.emblemTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = rankTheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = playerFullName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You have accepted the qualifications to become a Player. Your real-life progression system is now active.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        HoloPrimaryButton(
                            text = "ENTER SYSTEM",
                            onClick = onDismiss,
                            accentColor = accent,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "dismiss_awakening_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LevelUpOverlay(
    event: LevelUpCelebrationEvent,
    onDismiss: () -> Unit
) {
    val accent = LocalSystemAccent.current
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = true,
            enter = scaleIn(initialScale = 0.72f) + fadeIn(tween(300))
        ) {
            HoloPanel(
                modifier = Modifier.widthIn(max = 440.dp),
                borderColor = GoldCoin,
                backgroundColor = Color(0xFA081024),
                animateBorder = true,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CelebrationRaysBackground(primaryColor = GoldCoin, secondaryColor = accent, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "[SYSTEM NOTIFICATION]",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "LEVEL UP!",
                            style = MaterialTheme.typography.displayMedium,
                            color = GoldCoin
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .size(94.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(GoldCoin.copy(alpha = 0.28f), accent.copy(alpha = 0.18f), PanelNavyElevated)
                                    )
                                )
                                .border(2.5.dp, Brush.linearGradient(listOf(GoldCoin, accent)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LV", style = MaterialTheme.typography.labelSmall, color = IceHolo)
                                Text(
                                    "${event.newLevel}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "NEW REWARD ACQUIRED",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated.copy(alpha = 0.92f))
                                .border(1.dp, rarityColor(event.rewardRarity), RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = event.rewardName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${event.rewardRarity.uppercase()} • ${event.valueText}",
                                style = MaterialTheme.typography.labelMedium,
                                color = rarityColor(event.rewardRarity)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = event.rewardDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        HoloPrimaryButton(
                            text = "CLAIM & CONTINUE",
                            onClick = onDismiss,
                            accentColor = GoldCoin,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "dismiss_level_up_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RankUpOverlay(
    event: RankUpCelebrationEvent,
    onDismiss: () -> Unit
) {
    val theme = rankVisualTheme(event.newRankCode)
    val color = theme.primary
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = scaleIn(initialScale = 0.68f) + fadeIn(tween(340))) {
            HoloPanel(
                modifier = Modifier.widthIn(max = 440.dp),
                borderColor = color,
                backgroundColor = Color(0xFA070B1A),
                animateBorder = true,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CelebrationRaysBackground(primaryColor = color, secondaryColor = theme.secondary, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "[HUNTER ASSOCIATION PROMOTION]",
                            style = MaterialTheme.typography.labelSmall,
                            color = color
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "RANK UP!",
                            style = MaterialTheme.typography.displayMedium,
                            color = GoldCoin
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        RankBadge(rankCode = event.newRankCode, size = 104.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = theme.emblemTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${event.newRankCode}-RANK • ${event.newRankTitle}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated.copy(alpha = 0.92f))
                                .border(1.dp, GoldCoin.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "RANK-UP REWARD GRANTED",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldCoin
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = event.rewardName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        HoloPrimaryButton(
                            text = "ACKNOWLEDGE",
                            onClick = onDismiss,
                            accentColor = color,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "dismiss_rank_up_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LootBoxOpeningOverlay(
    outcome: LootBoxOutcome,
    onDismiss: () -> Unit
) {
    var revealed by remember(outcome) { mutableStateOf(false) }
    val shakeTransition = rememberInfiniteTransition(label = "chest_shake")
    val shakeAngle by shakeTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(90, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake_angle"
    )
    LaunchedEffect(outcome) {
        delay(850L)
        revealed = true
    }

    val isGold = outcome.boxName.contains("Gold", ignoreCase = true)
    val accent = if (revealed) rarityColor(outcome.rarity.name) else if (isGold) GoldCoin else SubtleSilver

    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 440.dp),
            borderColor = accent,
            backgroundColor = Color(0xFC060B18),
            animateBorder = true,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (revealed) {
                    CelebrationRaysBackground(primaryColor = accent, secondaryColor = GoldCoin, modifier = Modifier.matchParentSize())
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = outcome.boxName.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isGold) GoldCoin else SubtleSilver
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (!revealed) {
                        Box(
                            modifier = Modifier.size(96.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                                        center = Offset(r, r),
                                        radius = r
                                    ),
                                    radius = r
                                )
                                rotate(shakeAngle, Offset(r, r)) {
                                    drawCircle(
                                        color = accent.copy(alpha = 0.5f),
                                        radius = r * 0.85f,
                                        center = Offset(r, r),
                                        style = Stroke(2.dp.toPx())
                                    )
                                }
                            }
                            LootChestArt(isGold = isGold, size = 78.dp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "DECRYPTING REWARD SEAL...",
                            style = MaterialTheme.typography.labelMedium,
                            color = SystemCyan
                        )
                    } else {
                        Text(
                            text = outcome.rarity.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = outcome.rewardName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = outcome.rewardDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Added to Inventory • +10 EXP",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        HoloPrimaryButton(
                            text = "COLLECT REWARD",
                            onClick = onDismiss,
                            accentColor = accent,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "collect_loot_box_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LootBoxProbabilitiesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 440.dp),
            borderColor = SystemCyan,
            backgroundColor = Color(0xFA080F1F),
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = "LOOT BOX DROP RATES",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "All loot boxes are earned through gameplay and roll randomized rewards by rarity weight.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            Text("SILVER LOOT BOX", style = MaterialTheme.typography.labelLarge, color = SubtleSilver)
            Spacer(modifier = Modifier.height(4.dp))
            RpgCatalog.silverBoxProbabilities.forEach { p ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(p.rarity.label, style = MaterialTheme.typography.bodySmall, color = rarityColor(p.rarity.name))
                    Text("${p.percent}%", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("GOLD LOOT BOX", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
            Spacer(modifier = Modifier.height(4.dp))
            RpgCatalog.goldBoxProbabilities.forEach { p ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(p.rarity.label, style = MaterialTheme.typography.bodySmall, color = rarityColor(p.rarity.name))
                    Text("${p.percent}%", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HoloPrimaryButton(
                text = "CLOSE",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
