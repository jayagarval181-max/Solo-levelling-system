package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.InventoryItemEntity
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.components.rarityColor
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun InventoryScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onEquipToggle: (InventoryItemEntity) -> Unit,
    onUseItem: (InventoryItemEntity) -> Unit,
    onOpenSellInShop: () -> Unit
) {
    val weapon = state.inventory.firstOrNull { it.equipSlot == "WEAPON" && it.isEquipped }
    val armor = state.inventory.firstOrNull { it.equipSlot == "ARMOR" && it.isEquipped }
    val accessory = state.inventory.firstOrNull { it.equipSlot == "ACCESSORY" && it.isEquipped }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "INVENTORY",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Equipment Loadout Summary
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MonarchViolet,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EQUIPPED LOADOUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = MonarchViolet
                        )
                        OutlinedButton(
                            onClick = onOpenSellInShop,
                            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("inventory_go_to_sell_button")
                        ) {
                            Text("SELL IN SHOP", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipSlotPill("WEAPON", weapon?.name ?: "Empty", Modifier.weight(1f))
                        EquipSlotPill("ARMOR", armor?.name ?: "Empty", Modifier.weight(1f))
                        EquipSlotPill("RING", accessory?.name ?: "Empty", Modifier.weight(1f))
                    }
                }
            }

            item {
                Text(
                    text = "COLLECTED ITEMS (${state.inventory.sumOf { it.quantity }})",
                    style = MaterialTheme.typography.labelLarge,
                    color = SystemCyan
                )
            }

            if (state.inventory.isEmpty()) {
                item {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = HoloBorderDim,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Backpack,
                                contentDescription = null,
                                tint = SystemCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Inventory Empty", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "Level up or visit the System Shop to acquire potions, crystals, and gear.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.inventory, key = { it.itemId }) { item ->
                    InventoryItemCard(
                        item = item,
                        onEquipToggle = { onEquipToggle(item) },
                        onUse = { onUseItem(item) },
                        onGoToSell = onOpenSellInShop
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun EquipSlotPill(slotLabel: String, itemName: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(PanelNavyElevated)
            .border(1.dp, HoloBorderDim, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Text(text = slotLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(
            text = itemName,
            style = MaterialTheme.typography.bodySmall,
            color = if (itemName == "Empty") TextMuted else TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun InventoryItemCard(
    item: InventoryItemEntity,
    onEquipToggle: () -> Unit,
    onUse: () -> Unit,
    onGoToSell: () -> Unit
) {
    val accent = rarityColor(item.rarity)
    val icon = itemIconForKey(item.iconKey)

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.75f),
        contentPadding = PaddingValues(14.dp),
        testTag = "inventory_item_${item.itemId}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = item.name, tint = accent, modifier = Modifier.size(26.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "×${item.quantity}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SystemCyan
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.rarity,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = item.category.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    if (item.isEquipped) {
                        Text(
                            text = "EQUIPPED",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmeraldSuccess.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Sell Range: ${item.minSellPrice}–${item.maxSellPrice} SL Coins",
            style = MaterialTheme.typography.labelSmall,
            color = GoldCoin
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (item.equipSlot != null) {
                HoloPrimaryButton(
                    text = if (item.isEquipped) "UNEQUIP" else "EQUIP",
                    onClick = onEquipToggle,
                    accentColor = if (item.isEquipped) EmeraldSuccess else SystemCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "equip_button_${item.itemId}"
                )
            }
            if (item.isUsable) {
                HoloPrimaryButton(
                    text = "USE",
                    onClick = onUse,
                    accentColor = SystemCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "use_button_${item.itemId}"
                )
            }
            OutlinedButton(
                onClick = onGoToSell,
                enabled = !item.isEquipped && !item.isLocked && item.isSellable,
                border = BorderStroke(1.dp, if (!item.isEquipped) GoldCoin.copy(alpha = 0.8f) else TextMuted.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("sell_link_button_${item.itemId}")
            ) {
                Text(
                    text = if (item.isEquipped) "LOCKED" else "SELL",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!item.isEquipped) GoldCoin else TextMuted
                )
            }
        }
    }
}

private fun itemIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "POTION" -> Icons.Rounded.LocalDrink
    "CRYSTAL" -> Icons.Rounded.Diamond
    "MYSTERY" -> Icons.Rounded.AutoAwesome
    "DAGGER", "SWORD" -> Icons.Rounded.FlashOn
    "ARMOR", "SHIELD" -> Icons.Rounded.Shield
    "RING" -> Icons.Rounded.Stars
    "TEA", "COFFEE" -> Icons.Rounded.Coffee
    "SWEET" -> Icons.Rounded.AutoAwesome
    "HOURGLASS" -> Icons.Rounded.HourglassBottom
    "RECOVERY" -> Icons.Rounded.Spa
    else -> Icons.Rounded.Diamond
}
