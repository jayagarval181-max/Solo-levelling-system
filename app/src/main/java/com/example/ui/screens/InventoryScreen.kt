package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.InventoryItemEntity
import com.example.domain.ItemDetailsResolver
import com.example.domain.ItemRarity
import com.example.domain.RpgCalculations
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.RpgGridSlotData
import com.example.ui.components.RpgItemDetailsDialog
import com.example.ui.components.RpgItemGrid
import com.example.ui.components.RpgPaginationBar
import com.example.ui.components.RpgTwoActionDock
import com.example.ui.components.SelectedItemPreviewBar
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun InventoryScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectSound: () -> Unit,
    onEquipToggle: (InventoryItemEntity) -> Unit,
    onUseItem: (InventoryItemEntity) -> Unit,
    onSellRequest: (InventoryItemEntity) -> Unit,
    onOpenDropRates: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val weapon = remember(state.inventory) { state.inventory.firstOrNull { it.equipSlot == "WEAPON" && it.isEquipped } }
    val armor = remember(state.inventory) { state.inventory.firstOrNull { it.equipSlot == "ARMOR" && it.isEquipped } }
    val shield = remember(state.inventory) { state.inventory.firstOrNull { it.equipSlot == "SHIELD" && it.isEquipped } }
    val accessory = remember(state.inventory) { state.inventory.firstOrNull { it.equipSlot == "ACCESSORY" && it.isEquipped } }

    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var selectedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailsItemId by rememberSaveable { mutableStateOf<String?>(null) }

    val pageSlice = remember(state.inventory, currentPage) {
        ItemDetailsResolver.paginateGridItems(state.inventory, currentPage)
    }

    LaunchedEffect(pageSlice.pageIndex) {
        if (currentPage != pageSlice.pageIndex) currentPage = pageSlice.pageIndex
    }

    val selectedItem = remember(selectedItemId, state.inventory) {
        state.inventory.firstOrNull { it.itemId == selectedItemId }
    }

    // Clear stale selection if the selected item was sold/consumed completely
    LaunchedEffect(state.inventory, selectedItemId) {
        if (selectedItemId != null && state.inventory.none { it.itemId == selectedItemId }) {
            selectedItemId = null
        }
        if (detailsItemId != null && state.inventory.none { it.itemId == detailsItemId }) {
            detailsItemId = null
        }
    }

    val slotDataList = remember(pageSlice.pageItems) {
        pageSlice.pageItems.map { item ->
            val canSell = !item.isEquipped && !item.isLocked && item.isSellable
            val fixedPrice = RpgCalculations.fixedSellPrice(item.minSellPrice, item.maxSellPrice)
            RpgGridSlotData(
                id = item.itemId,
                title = item.name,
                rarity = ItemDetailsResolver.parseRarity(item.rarity),
                iconKey = item.iconKey,
                topRightBadge = if (item.quantity > 1) "×${item.quantity}" else "×1",
                bottomBadge = when {
                    item.isEquipped -> "EQUIPPED"
                    !item.isSellable || item.isLocked -> "LOCKED"
                    else -> "${fixedPrice} SL"
                },
                bottomBadgeColor = when {
                    item.isEquipped -> EmeraldSuccess
                    !canSell -> PenaltyCrimson
                    else -> GoldCoin
                },
                isEquipped = item.isEquipped,
                isLockedOrRestricted = !item.isEquipped && (item.isLocked || !item.isSellable),
                testTag = "inventory_slot_${item.itemId}"
            )
        }
    }

    val selectedCanSell = selectedItem != null &&
        !selectedItem.isEquipped &&
        !selectedItem.isLocked &&
        selectedItem.isSellable
    val selectedFixedSellPrice = selectedItem?.let {
        RpgCalculations.fixedSellPrice(it.minSellPrice, it.maxSellPrice)
    } ?: 0

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "INVENTORY",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 880.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Equipped Loadout Header + Loot Box Drop Rates Button
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MonarchViolet.copy(alpha = 0.85f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EQUIPPED LOADOUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = MonarchViolet
                        )
                        Text(
                            text = "${state.inventory.size} unique • ${state.inventory.sumOf { it.quantity }} total units",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onOpenDropRates,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelNavyElevated)
                            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                            .testTag("inventory_drop_rates_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Loot Box drop rates",
                            tint = accent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompactEquipSlot("WPN", weapon?.name ?: "Empty", Modifier.weight(1f))
                    CompactEquipSlot("ARM", armor?.name ?: "Empty", Modifier.weight(1f))
                    CompactEquipSlot("SHD", shield?.name ?: "Empty", Modifier.weight(1f))
                    CompactEquipSlot("RNG", accessory?.name ?: "Empty", Modifier.weight(1f))
                }
            }

            if (state.inventory.isEmpty()) {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = HoloBorderDim,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Backpack,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Your vault is empty. Purchase items in the Shop or earn rewards to fill slots.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Main 18-Slot Futuristic Inventory Grid (6×3 wide / 3×6 narrow)
            RpgItemGrid(
                slots = slotDataList,
                selectedId = selectedItem?.itemId,
                onSelectSlot = { id ->
                    onSelectSound()
                    selectedItemId = id
                },
                onTapEmptySlot = {
                    if (selectedItemId != null) {
                        onSelectSound()
                        selectedItemId = null
                    }
                },
                gridTestTag = "inventory_item_grid"
            )

            RpgPaginationBar(
                currentPage = pageSlice.pageIndex,
                totalPages = pageSlice.totalPages,
                totalItemCount = state.inventory.size,
                onPrevPage = {
                    onSelectSound()
                    currentPage = (pageSlice.pageIndex - 1).coerceAtLeast(0)
                    selectedItemId = null
                },
                onNextPage = {
                    onSelectSound()
                    currentPage = (pageSlice.pageIndex + 1).coerceAtMost(pageSlice.totalPages - 1)
                    selectedItemId = null
                }
            )

            // Selected Item Preview Bar WITH quick action chip for Equip / Use / Open Loot Box
            SelectedItemPreviewBar(
                hasSelection = selectedItem != null,
                title = selectedItem?.name.orEmpty(),
                rarity = selectedItem?.let { ItemDetailsResolver.parseRarity(it.rarity) } ?: ItemRarity.COMMON,
                iconKey = selectedItem?.iconKey ?: "CRYSTAL",
                subtitle = selectedItem?.let { "Qty: ×${it.quantity}" }.orEmpty(),
                priceOrStatusLabel = when {
                    selectedItem == null -> ""
                    selectedItem.isEquipped -> "Equipped • Unequip to sell"
                    selectedItem.isLocked || !selectedItem.isSellable -> "Restricted • Cannot be sold"
                    else -> "Sell Price: $selectedFixedSellPrice SL Coins"
                },
                priceOrStatusColor = when {
                    selectedCanSell -> GoldCoin
                    else -> PenaltyCrimson
                },
                unselectedHint = "Select any owned Inventory slot above to sell, inspect, equip, or use.",
                quickActionContent = {
                    selectedItem?.let { item ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.equipSlot != null) {
                                PreviewQuickActionChip(
                                    label = if (item.isEquipped) "UNEQUIP" else "EQUIP",
                                    accentColor = if (item.isEquipped) EmeraldSuccess else accent,
                                    onClick = { onEquipToggle(item) },
                                    testTag = "preview_equip_chip_${item.itemId}"
                                )
                            } else if (item.isUsable) {
                                val isLootBox = item.category == "LOOT_BOX"
                                PreviewQuickActionChip(
                                    label = if (isLootBox) "OPEN" else "USE",
                                    accentColor = if (isLootBox) GoldCoin else EmeraldSuccess,
                                    onClick = { onUseItem(item) },
                                    testTag = "preview_use_chip_${item.itemId}"
                                )
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(2.dp))
        }

        // Strictly TWO primary Inventory action buttons: SALE & DETAILS
        RpgTwoActionDock(
            primaryLabel = if (state.isEconomyBusy) "PROCESSING..." else "SALE",
            primaryEnabled = selectedItem != null && !state.isEconomyBusy,
            primaryAccent = if (selectedCanSell) GoldCoin else TextMuted,
            primaryTestTag = "inventory_sale_button",
            onPrimaryClick = {
                selectedItem?.let { onSellRequest(it) }
            },
            secondaryLabel = "DETAILS",
            secondaryEnabled = selectedItem != null,
            secondaryTestTag = "inventory_details_button",
            onSecondaryClick = {
                selectedItem?.let {
                    onSelectSound()
                    detailsItemId = it.itemId
                }
            },
            modifier = Modifier.widthIn(max = 880.dp)
        )
    }

    val detailsItem = remember(detailsItemId, state.inventory) {
        detailsItemId?.let { id -> state.inventory.firstOrNull { it.itemId == id } }
    }
    detailsItem?.let { item ->
        RpgItemDetailsDialog(
            details = ItemDetailsResolver.resolveInventoryDetails(
                item = item,
                shopPurchases = state.shopPurchases
            ),
            onDismiss = {
                onSelectSound()
                detailsItemId = null
            }
        )
    }
}

@Composable
private fun CompactEquipSlot(slotLabel: String, itemName: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(PanelNavyElevated)
            .border(1.dp, HoloBorderDim, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Text(text = slotLabel, style = MaterialTheme.typography.labelSmall, color = MonarchViolet)
        Text(
            text = itemName,
            style = MaterialTheme.typography.labelSmall,
            color = if (itemName == "Empty") TextMuted else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PreviewQuickActionChip(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(accentColor.copy(alpha = 0.2f))
            .border(1.2.dp, accentColor, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accentColor
        )
    }
}
