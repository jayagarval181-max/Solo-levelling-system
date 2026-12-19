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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ExerciseCategory
import com.example.domain.ItemDetailsResolver
import com.example.domain.Phase2Rules
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import com.example.domain.ShopProduct
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.MobileTimeTimerBanner
import com.example.ui.components.RestTimerBanner
import com.example.ui.components.RpgGridSlotData
import com.example.ui.components.RpgItemDetailsDialog
import com.example.ui.components.RpgItemGrid
import com.example.ui.components.RpgPaginationBar
import com.example.ui.components.RpgTwoActionDock
import com.example.ui.components.SelectedItemPreviewBar
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun ShopScreen(
    state: HunterSystemUiState,
    initialTab: ShopCategory = ShopCategory.REST,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectSound: () -> Unit,
    onPurchaseRequest: (ShopProduct) -> Unit,
    onStopRestTimer: () -> Unit,
    onStartMobileTime: (Int) -> Unit,
    onStopMobileTimer: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val safeInitialTab = if (initialTab == ShopCategory.SELL) ShopCategory.REST else initialTab
    var selectedCategory by rememberSaveable { mutableStateOf(safeInitialTab) }
    var selectedExerciseFilter by rememberSaveable { mutableStateOf<ExerciseCategory?>(null) }
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var selectedProductId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailsProductId by rememberSaveable { mutableStateOf<String?>(null) }

    val unlockedKeys = remember(state.unlockedExtras) {
        state.unlockedExtras.map { it.exerciseKey }.toSet()
    }

    val filteredProducts = remember(selectedCategory, selectedExerciseFilter) {
        RpgCatalog.shopProducts.filter { product ->
            product.category == selectedCategory &&
                (selectedCategory != ShopCategory.EXTRA_EXERCISE ||
                    selectedExerciseFilter == null ||
                    product.exerciseCategory == selectedExerciseFilter)
        }
    }

    val pageSlice = remember(filteredProducts, currentPage) {
        ItemDetailsResolver.paginateGridItems(filteredProducts, currentPage)
    }

    LaunchedEffect(pageSlice.pageIndex) {
        if (currentPage != pageSlice.pageIndex) currentPage = pageSlice.pageIndex
    }

    // Ensure selected item still belongs to the visible filtered catalog
    val selectedProduct = remember(selectedProductId, filteredProducts) {
        filteredProducts.firstOrNull { it.id == selectedProductId }
    }
    val marketState = state.marketPriceState
    val isStoreLocked = state.storeLockRemainingMs > 0L
    val increasePct = marketState.currentIncreasePercent
    val maxCapPct = marketState.maxCapPercent

    val selectedUnlocked = selectedProduct?.extraExerciseKey?.let { unlockedKeys.contains(it) } == true
    val selectedEffectivePrice = selectedProduct?.let {
        Phase2Rules.computeAdjustedPrice(it.price, increasePct, maxCapPct)
    } ?: 0
    val selectedCanAfford = selectedProduct != null && state.profile.slCoins >= selectedEffectivePrice

    val slotDataList = remember(pageSlice.pageItems, unlockedKeys, state.profile.slCoins, increasePct, maxCapPct) {
        pageSlice.pageItems.map { product ->
            val unlocked = product.extraExerciseKey != null && unlockedKeys.contains(product.extraExerciseKey)
            val effPrice = Phase2Rules.computeAdjustedPrice(product.price, increasePct, maxCapPct)
            val affordable = state.profile.slCoins >= effPrice
            RpgGridSlotData(
                id = product.id,
                title = product.name,
                rarity = ItemDetailsResolver.resolveShopRarity(product),
                iconKey = ItemDetailsResolver.resolveShopIconKey(product),
                topRightBadge = if (unlocked) "OWN" else if (increasePct > 0) "+$increasePct%" else null,
                bottomBadge = if (unlocked) "UNLOCKED" else "$effPrice SL",
                bottomBadgeColor = when {
                    unlocked -> EmeraldSuccess
                    affordable -> GoldCoin
                    else -> PenaltyCrimson
                },
                isUnlockedFlag = unlocked,
                testTag = "shop_slot_${product.id}"
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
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
                .weight(1f)
                .widthIn(max = 880.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Separate Category Tabs above the 6×3 Grid (7 purchasable categories)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemDetailsResolver.storePurchaseCategories.forEach { category ->
                    val isTabSelected = selectedCategory == category
                    val tabAccent = when (category) {
                        ShopCategory.MOBILE_TIME -> RoyalPurple
                        ShopCategory.WORKOUT_REDUCTION -> ElectricBlue
                        ShopCategory.WORKOUT_PROTECTION -> EmeraldSuccess
                        ShopCategory.SPECIAL_ITEMS -> GoldCoin
                        else -> accent
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isTabSelected) tabAccent.copy(alpha = 0.22f) else PanelNavyElevated)
                            .border(
                                width = if (isTabSelected) 1.4.dp else 1.dp,
                                color = if (isTabSelected) tabAccent else HoloBorderDim,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (selectedCategory != category) {
                                    onSelectSound()
                                    selectedCategory = category
                                    selectedExerciseFilter = null
                                    currentPage = 0
                                    selectedProductId = null
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("shop_tab_${category.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.title.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isTabSelected) tabAccent else TextSecondary
                        )
                    }
                }
            }

            // Muscle Group Filters when Extra Exercise tab is active
            if (selectedCategory == ShopCategory.EXTRA_EXERCISE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopFilterPill(
                        label = "ALL",
                        selected = selectedExerciseFilter == null,
                        onClick = {
                            onSelectSound()
                            selectedExerciseFilter = null
                            currentPage = 0
                            selectedProductId = null
                        },
                        testTag = "exercise_filter_ALL"
                    )
                    ExerciseCategory.entries.forEach { cat ->
                        ShopFilterPill(
                            label = cat.label.uppercase(),
                            selected = selectedExerciseFilter == cat,
                            onClick = {
                                onSelectSound()
                                selectedExerciseFilter = cat
                                currentPage = 0
                                selectedProductId = null
                            },
                            testTag = "exercise_filter_${cat.name}"
                        )
                    }
                }
            }

            // Active Rest / Mobile Timers, Store Lock & Market Price Banners
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isStoreLocked) {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = PenaltyCrimson,
                        contentPadding = PaddingValues(12.dp),
                        testTag = "store_lock_banner"
                    ) {
                        Text(
                            text = "STORE LOCKED • ${Phase2Rules.formatRemainingDuration(state.storeLockRemainingMs)} remaining",
                            style = MaterialTheme.typography.titleSmall,
                            color = PenaltyCrimson
                        )
                        Text(
                            text = "${marketState.storeLockReason.ifBlank { "High Bad Habit Penalty" }} — Purchasing paused. Browsing & Details remain open.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                if (increasePct > 0) {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = WarningAmber,
                        contentPadding = PaddingValues(10.dp),
                        testTag = "market_price_adjustment_banner"
                    ) {
                        Text(
                            text = "MARKET ADJUSTMENT: +$increasePct% (Max +$maxCapPct% cap)",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarningAmber
                        )
                        if (marketState.lastReason.isNotBlank()) {
                            Text(
                                text = marketState.lastReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                if (state.restRemainingSeconds > 0) {
                    RestTimerBanner(
                        remainingSeconds = state.restRemainingSeconds,
                        restTitle = state.profile.activeRestTitle,
                        onStopEarly = onStopRestTimer
                    )
                }
                if (state.mobileTimeRemainingSeconds > 0) {
                    MobileTimeTimerBanner(
                        remainingSeconds = state.mobileTimeRemainingSeconds,
                        onStopEarly = onStopMobileTimer
                    )
                }
                if (selectedCategory == ShopCategory.MOBILE_TIME) {
                    val availableMins = state.profile.mobileTimeBalanceMinutes
                    val canStart = availableMins > 0 && state.mobileTimeRemainingSeconds == 0
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = RoyalPurple.copy(alpha = 0.8f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MOBILE TIME BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalPurple
                                )
                                Text(
                                    text = "$availableMins min stored",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HoloPrimaryButton(
                                    text = "15M",
                                    onClick = { onStartMobileTime(15) },
                                    enabled = canStart,
                                    accentColor = RoyalPurple,
                                    testTag = "start_mobile_15m"
                                )
                                HoloPrimaryButton(
                                    text = "ALL",
                                    onClick = { onStartMobileTime(availableMins) },
                                    enabled = canStart,
                                    accentColor = accent,
                                    testTag = "start_mobile_all"
                                )
                            }
                        }
                    }
                }
            }

            // Main 18-Slot Futuristic Store Grid (6×3 wide / 3×6 narrow)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredProducts.isEmpty()) {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = HoloBorderDim,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = "No items match this category filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                RpgItemGrid(
                    slots = slotDataList,
                    selectedId = selectedProduct?.id,
                    onSelectSlot = { id ->
                        onSelectSound()
                        selectedProductId = id
                    },
                    onTapEmptySlot = {
                        if (selectedProductId != null) {
                            onSelectSound()
                            selectedProductId = null
                        }
                    },
                    gridTestTag = "store_item_grid"
                )

                RpgPaginationBar(
                    currentPage = pageSlice.pageIndex,
                    totalPages = pageSlice.totalPages,
                    totalItemCount = filteredProducts.size,
                    onPrevPage = {
                        onSelectSound()
                        currentPage = (pageSlice.pageIndex - 1).coerceAtLeast(0)
                        selectedProductId = null
                    },
                    onNextPage = {
                        onSelectSound()
                        currentPage = (pageSlice.pageIndex + 1).coerceAtMost(pageSlice.totalPages - 1)
                        selectedProductId = null
                    }
                )

                SelectedItemPreviewBar(
                    hasSelection = selectedProduct != null,
                    title = selectedProduct?.name.orEmpty(),
                    rarity = selectedProduct?.let { ItemDetailsResolver.resolveShopRarity(it) }
                        ?: com.example.domain.ItemRarity.COMMON,
                    iconKey = selectedProduct?.let { ItemDetailsResolver.resolveShopIconKey(it) } ?: "COIN",
                    subtitle = selectedProduct?.category?.title.orEmpty(),
                    priceOrStatusLabel = when {
                        selectedProduct == null -> ""
                        selectedUnlocked -> "ALREADY UNLOCKED"
                        isStoreLocked -> "STORE LOCKED (${Phase2Rules.formatRemainingDuration(state.storeLockRemainingMs)})"
                        selectedEffectivePrice > selectedProduct.price && selectedCanAfford ->
                            "$selectedEffectivePrice SL (Base ${selectedProduct.price} • +$increasePct%)"
                        selectedEffectivePrice > selectedProduct.price ->
                            "$selectedEffectivePrice SL (Base ${selectedProduct.price}) • Need ${selectedEffectivePrice - state.profile.slCoins}"
                        selectedCanAfford -> "$selectedEffectivePrice SL Coins"
                        else -> "$selectedEffectivePrice SL Coins • Need ${selectedEffectivePrice - state.profile.slCoins} more"
                    },
                    priceOrStatusColor = when {
                        selectedUnlocked -> EmeraldSuccess
                        isStoreLocked -> PenaltyCrimson
                        selectedCanAfford -> GoldCoin
                        else -> PenaltyCrimson
                    },
                    unselectedHint = "Select any Store item slot above to view details or purchase."
                )

                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        // Strictly TWO primary Store buttons: PURCHASE & DETAILS
        RpgTwoActionDock(
            primaryLabel = when {
                state.isEconomyBusy -> "PROCESSING..."
                isStoreLocked -> "LOCKED"
                selectedUnlocked -> "UNLOCKED"
                else -> "PURCHASE"
            },
            primaryEnabled = selectedProduct != null && !selectedUnlocked && !isStoreLocked && !state.isEconomyBusy,
            primaryAccent = when {
                isStoreLocked -> PenaltyCrimson
                selectedProduct == null || selectedUnlocked -> TextSecondary
                selectedCanAfford -> GoldCoin
                else -> PenaltyCrimson
            },
            primaryTestTag = "store_purchase_button",
            onPrimaryClick = {
                selectedProduct?.let { onPurchaseRequest(it) }
            },
            secondaryLabel = "DETAILS",
            secondaryEnabled = selectedProduct != null,
            secondaryTestTag = "store_details_button",
            onSecondaryClick = {
                selectedProduct?.let {
                    onSelectSound()
                    detailsProductId = it.id
                }
            },
            modifier = Modifier.widthIn(max = 880.dp)
        )
    }

    val detailsProduct = remember(detailsProductId) {
        detailsProductId?.let { id -> RpgCatalog.shopProducts.firstOrNull { it.id == id } }
    }
    detailsProduct?.let { product ->
        val isUnlocked = product.extraExerciseKey?.let { unlockedKeys.contains(it) } == true
        RpgItemDetailsDialog(
            details = ItemDetailsResolver.resolveShopDetails(
                product = product,
                isAlreadyUnlocked = isUnlocked,
                currentCoins = state.profile.slCoins,
                adjustedIncreasePercent = increasePct,
                maxCapPercent = maxCapPct,
                adjustmentReason = marketState.lastReason
            ),
            onDismiss = {
                onSelectSound()
                detailsProductId = null
            }
        )
    }
}

@Composable
private fun ShopFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val accent = LocalSystemAccent.current
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.2f) else PanelNavyElevated)
            .border(1.dp, if (selected) accent else HoloBorderDim, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else TextSecondary
        )
    }
}
