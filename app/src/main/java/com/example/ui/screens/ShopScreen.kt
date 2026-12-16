package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.InventoryItemEntity
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import com.example.domain.ShopProduct
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.RestTimerBanner
import com.example.ui.components.SystemHeaderBar
import com.example.ui.components.rarityColor
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloGoldBorder
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShopScreen(
    state: HunterSystemUiState,
    initialTab: ShopCategory = ShopCategory.REST,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectCategorySound: () -> Unit,
    onPurchaseRequest: (ShopProduct) -> Unit,
    onSellRequest: (InventoryItemEntity) -> Unit,
    onStopRestTimer: () -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf(initialTab) }
    val unlockedKeys = state.unlockedExtras.map { it.exerciseKey }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "SYSTEM SHOP",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShopCategory.entries.forEach { category ->
                    val selected = selectedCategory == category
                    val accent = if (category == ShopCategory.SELL) GoldCoin else SystemCyan
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.2f) else PanelNavyElevated)
                            .border(
                                1.dp,
                                if (selected) accent else HoloBorderDim,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onSelectCategorySound()
                                selectedCategory = category
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("shop_tab_${category.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.title.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) accent else TextSecondary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.restRemainingSeconds > 0) {
                    item {
                        RestTimerBanner(
                            remainingSeconds = state.restRemainingSeconds,
                            restTitle = state.profile.activeRestTitle,
                            onStopEarly = onStopRestTimer
                        )
                    }
                }

                if (selectedCategory == ShopCategory.SELL) {
                    item {
                        HoloPanel(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = HoloGoldBorder,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "SYSTEM EXCHANGE — SELL ITEMS",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldCoin
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select any unequipped, unlocked item to receive a random buyback offer within its value range.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (state.inventory.isEmpty()) {
                        item {
                            HoloPanel(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(18.dp)
                            ) {
                                Text(
                                    text = "Your inventory is currently empty.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        items(state.inventory, key = { it.itemId }) { item ->
                            SellableInventoryRow(
                                item = item,
                                onSell = { onSellRequest(item) }
                            )
                        }
                    }
                } else {
                    val products = RpgCatalog.shopProducts.filter { it.category == selectedCategory }
                    items(products, key = { it.id }) { product ->
                        val isAlreadyUnlocked = product.extraExerciseKey != null &&
                            unlockedKeys.contains(product.extraExerciseKey)
                        val canAfford = state.profile.slCoins >= product.price
                        ShopProductCard(
                            product = product,
                            isAlreadyUnlocked = isAlreadyUnlocked,
                            canAfford = canAfford,
                            onPurchase = { onPurchaseRequest(product) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ShopProductCard(
    product: ShopProduct,
    isAlreadyUnlocked: Boolean,
    canAfford: Boolean,
    onPurchase: () -> Unit
) {
    val icon: ImageVector = when (product.category) {
        ShopCategory.REST -> Icons.Rounded.Timer
        ShopCategory.EXTRA_EXERCISE -> Icons.Rounded.FitnessCenter
        ShopCategory.FOOD_DRINK -> Icons.Rounded.Coffee
        ShopCategory.SPECIAL -> if (product.id.contains("short")) Icons.Rounded.HourglassBottom else Icons.Rounded.Shield
        ShopCategory.SELL -> Icons.Rounded.MonetizationOn
    }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isAlreadyUnlocked) EmeraldSuccess.copy(alpha = 0.6f) else HoloBorder,
        contentPadding = PaddingValues(16.dp),
        testTag = "shop_product_${product.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SystemCyan.copy(alpha = 0.14f))
                    .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = product.name, tint = SystemCyan)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "Price",
                    tint = GoldCoin,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${product.price} SL Coins",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (canAfford || isAlreadyUnlocked) GoldCoin else PenaltyCrimson
                )
            }

            when {
                isAlreadyUnlocked -> {
                    Text(
                        text = "UNLOCKED",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldSuccess.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                else -> {
                    HoloPrimaryButton(
                        text = if (canAfford) "PURCHASE" else "NEED COINS",
                        onClick = onPurchase,
                        enabled = canAfford,
                        accentColor = if (canAfford) GoldCoin else TextMuted,
                        testTag = "purchase_button_${product.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun SellableInventoryRow(
    item: InventoryItemEntity,
    onSell: () -> Unit
) {
    val accent = rarityColor(item.rarity)
    val canSell = !item.isEquipped && !item.isLocked && item.isSellable

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.65f),
        contentPadding = PaddingValues(14.dp),
        testTag = "sell_item_row_${item.itemId}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isEquipped) Icons.Rounded.Lock else Icons.Rounded.Inventory2,
                    contentDescription = item.name,
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.name} (×${item.quantity})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Offer Range: ${item.minSellPrice}–${item.maxSellPrice} SL Coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin
                )
                if (item.isEquipped) {
                    Text(
                        text = "Currently Equipped — Unequip in Inventory to sell",
                        style = MaterialTheme.typography.bodySmall,
                        color = PenaltyCrimson
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            HoloPrimaryButton(
                text = "SELL",
                onClick = onSell,
                enabled = canSell,
                accentColor = GoldCoin,
                testTag = "sell_button_${item.itemId}"
            )
        }
    }
}
