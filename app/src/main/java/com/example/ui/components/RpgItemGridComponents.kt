package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.DetailTone
import com.example.domain.ItemDetailsResolver
import com.example.domain.ItemRarity
import com.example.domain.ResolvedItemDetails
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GraphiteDark
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelGlass
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun rpgItemIconForKey(iconKey: String): ImageVector = when (iconKey.uppercase()) {
    "POTION" -> Icons.Rounded.LocalDrink
    "CRYSTAL" -> Icons.Rounded.Diamond
    "MYSTERY", "TELEPORT" -> Icons.Rounded.AutoAwesome
    "DAGGER", "SWORD", "BOW" -> Icons.Rounded.FlashOn
    "TOOL" -> Icons.Rounded.Build
    "KEY" -> Icons.Rounded.VpnKey
    "REDUCTION" -> Icons.Rounded.TrendingDown
    "FOOD" -> Icons.Rounded.Fastfood
    "ARMOR", "SHIELD" -> Icons.Rounded.Shield
    "RING" -> Icons.Rounded.Stars
    "TEA", "COFFEE" -> Icons.Rounded.Coffee
    "SWEET" -> Icons.Rounded.AutoAwesome
    "HOURGLASS" -> Icons.Rounded.HourglassBottom
    "RECOVERY" -> Icons.Rounded.Spa
    "REST_TIMER" -> Icons.Rounded.Timer
    "MOBILE_TIME" -> Icons.Rounded.PhoneAndroid
    "EXERCISE" -> Icons.Rounded.FitnessCenter
    "COIN" -> Icons.Rounded.MonetizationOn
    else -> Icons.Rounded.Diamond
}

fun detailToneColor(tone: DetailTone, accent: Color): Color = when (tone) {
    DetailTone.DEFAULT -> TextPrimary
    DetailTone.ACCENT -> accent
    DetailTone.GOLD -> GoldCoin
    DetailTone.EMERALD -> EmeraldSuccess
    DetailTone.VIOLET -> MonarchViolet
    DetailTone.DANGER -> PenaltyCrimson
    DetailTone.MUTED -> TextMuted
}

data class RpgGridSlotData(
    val id: String,
    val title: String,
    val rarity: ItemRarity,
    val iconKey: String,
    val topRightBadge: String? = null,
    val bottomBadge: String? = null,
    val bottomBadgeColor: Color? = null,
    val isEquipped: Boolean = false,
    val isLockedOrRestricted: Boolean = false,
    val isUnlockedFlag: Boolean = false,
    val testTag: String
)

@Composable
fun RpgItemArtwork(
    iconKey: String,
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (iconKey == "BOX_SILVER" || iconKey == "BOX_GOLD") {
        LootChestArt(isGold = iconKey == "BOX_GOLD", size = size)
    } else {
        Icon(
            imageVector = rpgItemIconForKey(iconKey),
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(size)
        )
    }
}

/**
 * Responsive 18-slot RPG item grid:
 * - Wide screens (>= 600.dp): 6 columns × 3 rows
 * - Narrow portrait phones (< 600.dp): 3 columns × 6 rows
 */
@Composable
fun RpgItemGrid(
    slots: List<RpgGridSlotData>,
    selectedId: String?,
    onSelectSlot: (String) -> Unit,
    onTapEmptySlot: () -> Unit,
    gridTestTag: String,
    modifier: Modifier = Modifier
) {
    val pageSize = ItemDetailsResolver.RPG_GRID_PAGE_SIZE
    val paddedSlots: List<RpgGridSlotData?> = List(pageSize) { index -> slots.getOrNull(index) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth().testTag(gridTestTag)) {
        val columns = if (maxWidth >= 600.dp) 6 else 3
        val rows = pageSize / columns
        val spacing = if (columns == 6) 8.dp else 10.dp

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    for (c in 0 until columns) {
                        val slotIndex = r * columns + c
                        val slot = paddedSlots[slotIndex]
                        if (slot != null) {
                            RpgOccupiedItemSlot(
                                data = slot,
                                isSelected = slot.id == selectedId,
                                onClick = { onSelectSlot(slot.id) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            RpgEmptyItemSlot(
                                slotNumber = slotIndex + 1,
                                onClick = onTapEmptySlot,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RpgOccupiedItemSlot(
    data: RpgGridSlotData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    val rColor = rarityColor(data.rarity.name)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.045f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "slot_scale"
    )
    val borderColor = when {
        isSelected -> accent
        data.isUnlockedFlag -> EmeraldSuccess.copy(alpha = 0.7f)
        else -> rColor.copy(alpha = 0.58f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    if (isSelected) {
                        listOf(rColor.copy(alpha = 0.24f), PanelNavyElevated)
                    } else {
                        listOf(rColor.copy(alpha = 0.11f), PanelNavy.copy(alpha = 0.94f))
                    }
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .drawBehind {
                if (isSelected) {
                    val b = 9.dp.toPx()
                    val stroke = 2.2.dp.toPx()
                    drawLine(GoldCoin, Offset(0f, 0f), Offset(b, 0f), stroke, StrokeCap.Square)
                    drawLine(GoldCoin, Offset(0f, 0f), Offset(0f, b), stroke, StrokeCap.Square)
                    drawLine(GoldCoin, Offset(size.width - b, size.height), Offset(size.width, size.height), stroke, StrokeCap.Square)
                    drawLine(GoldCoin, Offset(size.width, size.height - b), Offset(size.width, size.height), stroke, StrokeCap.Square)
                }
            }
            .clickable(onClick = onClick)
            .padding(6.dp)
            .testTag(data.testTag)
    ) {
        // Subtle rarity dot top-left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(7.dp)
                .clip(CircleShape)
                .background(rColor)
        )

        // Quantity or short tag top-right
        data.topRightBadge?.let { badge ->
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isSelected) accent else TextPrimary,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(5.dp))
                    .background(ObsidianVoid.copy(alpha = 0.78f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }

        // Main Item Artwork
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            RpgItemArtwork(
                iconKey = data.iconKey,
                tint = rColor,
                size = 34.dp
            )
        }

        // Status Icon (Equipped / Unlocked / Locked)
        if (data.isEquipped) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(EmeraldSuccess.copy(alpha = 0.25f))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "EQ",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    color = EmeraldSuccess
                )
            }
        } else if (data.isUnlockedFlag) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Unlocked",
                tint = EmeraldSuccess,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp)
                    .size(13.dp)
            )
        } else if (data.isLockedOrRestricted) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Restricted",
                tint = PenaltyCrimson.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp)
                    .size(12.dp)
            )
        }

        // Bottom caption (Price or Short Name)
        data.bottomBadge?.let { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = data.bottomBadgeColor ?: TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianVoid.copy(alpha = 0.65f))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun RpgEmptyItemSlot(
    slotNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.42f))
            .border(1.dp, HoloBorderDim.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("empty_slot_$slotNumber"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .border(1.dp, HoloBorderDim.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
        )
    }
}

@Composable
fun RpgPaginationBar(
    currentPage: Int,
    totalPages: Int,
    totalItemCount: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelNavy.copy(alpha = 0.8f))
            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onPrevPage,
            enabled = currentPage > 0,
            modifier = Modifier.size(48.dp).testTag("grid_prev_page_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous page",
                tint = if (currentPage > 0) accent else TextMuted.copy(alpha = 0.4f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PAGE ${currentPage + 1} / $totalPages",
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
            Text(
                text = "$totalItemCount item${if (totalItemCount == 1) "" else "s"} • 18 slots/page",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        IconButton(
            onClick = onNextPage,
            enabled = currentPage < totalPages - 1,
            modifier = Modifier.size(48.dp).testTag("grid_next_page_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next page",
                tint = if (currentPage < totalPages - 1) accent else TextMuted.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun SelectedItemPreviewBar(
    hasSelection: Boolean,
    title: String = "",
    rarity: ItemRarity = ItemRarity.COMMON,
    iconKey: String = "CRYSTAL",
    subtitle: String = "",
    priceOrStatusLabel: String = "",
    priceOrStatusColor: Color = GoldCoin,
    unselectedHint: String,
    quickActionContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    val rColor = if (hasSelection) rarityColor(rarity.name) else HoloBorderDim

    HoloPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (hasSelection) rColor.copy(alpha = 0.85f) else HoloBorderDim,
        contentPadding = PaddingValues(12.dp),
        testTag = "selected_item_preview_bar"
    ) {
        AnimatedContent(
            targetState = if (hasSelection) "$title|$subtitle|$priceOrStatusLabel" else "EMPTY",
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "preview_bar_transition"
        ) { stateKey ->
            if (stateKey == "EMPTY") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.75f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = unselectedHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(rColor.copy(alpha = 0.16f))
                            .border(1.dp, rColor, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        RpgItemArtwork(iconKey = iconKey, tint = rColor, size = 28.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = rarity.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = rColor
                            )
                            if (subtitle.isNotBlank()) {
                                Text("•", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (priceOrStatusLabel.isNotBlank()) {
                            Text(
                                text = priceOrStatusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = priceOrStatusColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    quickActionContent?.invoke()
                }
            }
        }
    }
}

/**
 * Strictly two primary action buttons pinned safely above the system navigation bar.
 */
@Composable
fun RpgTwoActionDock(
    primaryLabel: String,
    primaryEnabled: Boolean,
    primaryAccent: Color,
    primaryTestTag: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String = "DETAILS",
    secondaryEnabled: Boolean,
    secondaryTestTag: String,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalSystemAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianVoid.copy(alpha = 0.94f))
            .border(width = 1.dp, color = HoloBorderDim.copy(alpha = 0.65f))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HoloPrimaryButton(
            text = primaryLabel,
            onClick = onPrimaryClick,
            enabled = primaryEnabled,
            accentColor = primaryAccent,
            modifier = Modifier.weight(1f),
            testTag = primaryTestTag
        )
        OutlinedButton(
            onClick = onSecondaryClick,
            enabled = secondaryEnabled,
            border = BorderStroke(
                1.2.dp,
                if (secondaryEnabled) accent.copy(alpha = 0.85f) else TextMuted.copy(alpha = 0.35f)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag(secondaryTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = if (secondaryEnabled) accent else TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = secondaryLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (secondaryEnabled) accent else TextMuted.copy(alpha = 0.5f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RpgItemDetailsDialog(
    details: ResolvedItemDetails,
    onDismiss: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val rColor = rarityColor(details.rarity.name)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8020409))
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            HoloPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .clickable(enabled = false, onClick = {}),
                borderColor = rColor,
                backgroundColor = PanelGlass,
                contentPadding = PaddingValues(18.dp),
                testTag = "item_details_dialog"
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(rColor.copy(alpha = 0.16f))
                            .border(1.5.dp, rColor, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        RpgItemArtwork(iconKey = details.iconKey, tint = rColor, size = 34.dp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = details.rarity.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = rColor
                        )
                        Text(
                            text = details.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = details.subtitleCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("details_close_icon")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close details", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status flags
                    if (details.statusFlags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            details.statusFlags.forEach { flag ->
                                val toneColor = detailToneColor(flag.tone, accent)
                                Text(
                                    text = flag.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = toneColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(toneColor.copy(alpha = 0.16f))
                                        .border(1.dp, toneColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Description
                    Text(
                        text = details.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    // Applicable Attributes only
                    if (details.attributes.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(GraphiteDark.copy(alpha = 0.85f))
                                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ATTRIBUTES",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            details.attributes.forEach { attr ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = attr.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = attr.value,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = detailToneColor(attr.tone, accent),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }

                    details.effectText?.let { effect ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rColor.copy(alpha = 0.08f))
                                .border(1.dp, rColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("EFFECT", style = MaterialTheme.typography.labelSmall, color = rColor)
                            Text(effect, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }

                    details.usageInstructions?.let { usage ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated.copy(alpha = 0.8f))
                                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("USAGE INSTRUCTIONS", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(usage, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                HoloPrimaryButton(
                    text = "CLOSE",
                    onClick = onDismiss,
                    accentColor = rColor,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "details_close_button"
                )
            }
        }
    }
}
