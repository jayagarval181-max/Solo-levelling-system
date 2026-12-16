package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.LevelUpCelebrationEvent
import com.example.data.SystemNotificationEvent
import com.example.domain.ItemRarity
import com.example.domain.RandomMissionTemplate
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloDangerBorder
import com.example.ui.theme.HoloGoldBorder
import com.example.ui.theme.IceHolo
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
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun rarityColor(rarityName: String): Color = when (rarityName.uppercase()) {
    ItemRarity.LEGENDARY.name, "LEGENDARY" -> RarityLegendary
    ItemRarity.EPIC.name, "EPIC" -> RarityEpic
    ItemRarity.RARE.name, "RARE" -> RarityRare
    ItemRarity.UNCOMMON.name, "UNCOMMON" -> RarityUncommon
    else -> RarityCommon
}

@Composable
fun SystemBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_pulse")
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianVoid, DeepNavy, Color(0xFF050A17))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 56.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = ElectricBlue.copy(alpha = 0.055f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = SystemCyan.copy(alpha = 0.045f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
            // Subtle sweeping holographic horizon beam
            val beamY = size.height * scanOffset
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        SystemCyan.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    startY = (beamY - 90f).coerceAtLeast(0f),
                    endY = beamY + 90f
                )
            )
        }
        content()
    }
}

@Composable
fun HoloPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = HoloBorder,
    backgroundColor: Color = PanelGlass,
    animateBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "holo_border")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val effectiveBorder = if (animateBorder) borderColor.copy(alpha = glowAlpha) else borderColor

    val baseMod = modifier
        .let { if (testTag != null) it.testTag(testTag) else it }
        .clip(RoundedCornerShape(12.dp))
        .background(backgroundColor)
        .border(1.dp, effectiveBorder, RoundedCornerShape(12.dp))
        .drawBehind {
            val bracket = 12.dp.toPx()
            val stroke = 2.dp.toPx()
            val accent = effectiveBorder.copy(alpha = 0.95f)
            // Top-left corner bracket
            drawLine(accent, Offset(0f, 0f), Offset(bracket, 0f), stroke, StrokeCap.Square)
            drawLine(accent, Offset(0f, 0f), Offset(0f, bracket), stroke, StrokeCap.Square)
            // Top-right corner bracket
            drawLine(accent, Offset(size.width - bracket, 0f), Offset(size.width, 0f), stroke, StrokeCap.Square)
            drawLine(accent, Offset(size.width, 0f), Offset(size.width, bracket), stroke, StrokeCap.Square)
            // Bottom-left corner bracket
            drawLine(accent, Offset(0f, size.height), Offset(bracket, size.height), stroke, StrokeCap.Square)
            drawLine(accent, Offset(0f, size.height - bracket), Offset(0f, size.height), stroke, StrokeCap.Square)
            // Bottom-right corner bracket
            drawLine(accent, Offset(size.width - bracket, size.height), Offset(size.width, size.height), stroke, StrokeCap.Square)
            drawLine(accent, Offset(size.width, size.height - bracket), Offset(size.width, size.height), stroke, StrokeCap.Square)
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
    accentColor: Color = SystemCyan,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor.copy(alpha = 0.18f),
            contentColor = if (accentColor == GoldCoin) GoldCoin else IceHolo,
            disabledContainerColor = PanelNavy.copy(alpha = 0.5f),
            disabledContentColor = TextMuted
        ),
        border = BorderStroke(1.2.dp, if (enabled) accentColor else TextMuted.copy(alpha = 0.4f)),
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
fun SystemHeaderBar(
    title: String,
    slCoins: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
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
                tint = SystemCyan
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "[SYSTEM]",
                style = MaterialTheme.typography.labelSmall,
                color = SystemCyan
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
                tint = if (soundEnabled) SystemCyan else TextMuted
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
fun SystemNotificationBanner(
    notification: SystemNotificationEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            val accent = if (event.isPenalty) PenaltyCrimson else SystemCyan
            HoloPanel(
                borderColor = accent,
                backgroundColor = Color(0xF2081226),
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
                        modifier = Modifier.size(36.dp)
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
    accentColor: Color = SystemCyan,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 420.dp),
            borderColor = accentColor,
            backgroundColor = Color(0xFA09142B),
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
    Dialog(onDismissRequest = onReject) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 440.dp),
            borderColor = SystemCyan,
            backgroundColor = Color(0xFA071329),
            animateBorder = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Random Mission",
                    tint = SystemCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "[SYSTEM] RANDOM QUEST",
                    style = MaterialTheme.typography.labelLarge,
                    color = SystemCyan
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
                    color = SystemCyan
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
                    accentColor = SystemCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "accept_random_mission_button"
                )
            }
        }
    }
}

@Composable
fun LevelUpOverlay(
    event: LevelUpCelebrationEvent,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = true,
            enter = scaleIn(initialScale = 0.85f) + fadeIn()
        ) {
            HoloPanel(
                modifier = Modifier.widthIn(max = 440.dp),
                borderColor = GoldCoin,
                backgroundColor = Color(0xFA08132B),
                animateBorder = true,
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "[SYSTEM NOTIFICATION]",
                        style = MaterialTheme.typography.labelMedium,
                        color = SystemCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "LEVEL UP!",
                        style = MaterialTheme.typography.displayMedium,
                        color = GoldCoin
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(SystemCyan.copy(alpha = 0.35f), PanelNavyElevated)
                                )
                            )
                            .border(2.dp, SystemCyan, CircleShape),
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
                            .background(PanelNavyElevated)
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

@Composable
fun SettingsModal(
    currentName: String,
    soundEnabled: Boolean,
    onSaveName: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }

    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 420.dp),
            borderColor = SystemCyan,
            backgroundColor = Color(0xFA08132B),
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = "[SYSTEM SETTINGS]",
                style = MaterialTheme.typography.labelLarge,
                color = SystemCyan
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "HUNTER DESIGNATION",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 24) nameInput = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SystemCyan,
                    unfocusedBorderColor = HoloBorderDim,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = SystemCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_name_input")
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PanelNavyElevated)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "System Sound Effects",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (soundEnabled) "Audio feedback ON" else "Muted",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianVoid,
                        checkedTrackColor = SystemCyan
                    ),
                    modifier = Modifier.testTag("settings_sound_switch")
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, TextMuted),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CLOSE", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
                HoloPrimaryButton(
                    text = "SAVE",
                    onClick = {
                        onSaveName(nameInput)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_settings_button"
                )
            }
        }
    }
}
