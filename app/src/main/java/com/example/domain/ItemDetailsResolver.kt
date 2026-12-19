package com.example.domain

import com.example.data.local.InventoryItemEntity
import com.example.data.local.ShopPurchaseEntity

enum class DetailTone {
    DEFAULT,
    ACCENT,
    GOLD,
    EMERALD,
    VIOLET,
    DANGER,
    MUTED
}

data class ItemDetailAttribute(
    val label: String,
    val value: String,
    val tone: DetailTone = DetailTone.DEFAULT
)

data class ItemStatusFlag(
    val label: String,
    val tone: DetailTone
)

data class ResolvedItemDetails(
    val title: String,
    val subtitleCategory: String,
    val rarity: ItemRarity,
    val iconKey: String,
    val description: String,
    val attributes: List<ItemDetailAttribute>,
    val statusFlags: List<ItemStatusFlag>,
    val effectText: String?,
    val usageInstructions: String?
)

data class GridPageSlice<T>(
    val pageIndex: Int,
    val totalPages: Int,
    val pageItems: List<T>,
    val emptySlotCount: Int
)

object ItemDetailsResolver {

    const val RPG_GRID_PAGE_SIZE = 18

    val storePurchaseCategories: List<ShopCategory> =
        ShopCategory.entries.filter { it != ShopCategory.SELL }

    fun <T> paginateGridItems(
        items: List<T>,
        requestedPage: Int,
        pageSize: Int = RPG_GRID_PAGE_SIZE
    ): GridPageSlice<T> {
        val safePageSize = pageSize.coerceAtLeast(1)
        val totalPages = if (items.isEmpty()) 1 else ((items.size - 1) / safePageSize) + 1
        val clampedPage = requestedPage.coerceIn(0, totalPages - 1)
        val from = clampedPage * safePageSize
        val to = (from + safePageSize).coerceAtMost(items.size)
        val pageItems = if (from < to) items.subList(from, to) else emptyList()
        return GridPageSlice(
            pageIndex = clampedPage,
            totalPages = totalPages,
            pageItems = pageItems,
            emptySlotCount = (safePageSize - pageItems.size).coerceAtLeast(0)
        )
    }

    fun resolveShopRarity(product: ShopProduct): ItemRarity {
        product.rewardItemTemplate?.let { template ->
            return parseRarity(template.rarity)
        }
        return when (product.category) {
            ShopCategory.REST -> when {
                product.durationMinutes >= 120 -> ItemRarity.LEGENDARY
                product.durationMinutes >= 60 -> ItemRarity.EPIC
                product.durationMinutes >= 15 -> ItemRarity.RARE
                product.durationMinutes >= 10 -> ItemRarity.UNCOMMON
                else -> ItemRarity.COMMON
            }
            ShopCategory.MOBILE_TIME -> when {
                product.mobileMinutes >= 240 -> ItemRarity.LEGENDARY
                product.mobileMinutes >= 60 -> ItemRarity.EPIC
                product.mobileMinutes >= 30 -> ItemRarity.RARE
                else -> ItemRarity.UNCOMMON
            }
            ShopCategory.EXTRA_EXERCISE -> when {
                product.extraExerciseExp >= 26 -> ItemRarity.RARE
                product.extraExerciseExp >= 24 -> ItemRarity.UNCOMMON
                else -> ItemRarity.COMMON
            }
            ShopCategory.WORKOUT_REDUCTION -> ItemRarity.RARE
            ShopCategory.WORKOUT_PROTECTION -> ItemRarity.EPIC
            ShopCategory.SPECIAL_ITEMS -> when {
                product.price >= 900 -> ItemRarity.LEGENDARY
                product.price >= 450 -> ItemRarity.EPIC
                else -> ItemRarity.RARE
            }
            else -> ItemRarity.COMMON
        }
    }

    fun resolveShopIconKey(product: ShopProduct): String {
        product.rewardItemTemplate?.let { return it.iconKey }
        return when (product.category) {
            ShopCategory.REST -> "REST_TIMER"
            ShopCategory.MOBILE_TIME -> "MOBILE_TIME"
            ShopCategory.EXTRA_EXERCISE -> "EXERCISE"
            ShopCategory.FOOD_SHOP -> "FOOD"
            ShopCategory.WORKOUT_REDUCTION -> "REDUCTION"
            ShopCategory.WORKOUT_PROTECTION -> "SHIELD"
            ShopCategory.SPECIAL_ITEMS -> "MYSTERY"
            ShopCategory.SELL -> "COIN"
        }
    }

    fun parseRarity(raw: String): ItemRarity =
        ItemRarity.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ItemRarity.COMMON

    fun resolveOriginalPurchasePrice(
        item: InventoryItemEntity,
        purchases: List<ShopPurchaseEntity>
    ): Int? = purchases
        .asSequence()
        .filter { it.productId == item.itemId && it.pricePaid > 0 }
        .maxByOrNull { it.timestampEpochMs }
        ?.pricePaid

    fun resolveShopDetails(
        product: ShopProduct,
        isAlreadyUnlocked: Boolean,
        currentCoins: Int,
        adjustedIncreasePercent: Int = 0,
        maxCapPercent: Int = Phase2Rules.DEFAULT_MAX_PRICE_CAP_PERCENT,
        adjustmentReason: String = ""
    ): ResolvedItemDetails {
        val rarity = resolveShopRarity(product)
        val iconKey = resolveShopIconKey(product)
        val attrs = mutableListOf<ItemDetailAttribute>()
        val flags = mutableListOf<ItemStatusFlag>()

        val effectivePrice = Phase2Rules.computeAdjustedPrice(
            basePrice = product.price,
            increasePercent = adjustedIncreasePercent,
            maxCapPercent = maxCapPercent
        )
        if (effectivePrice > product.price) {
            attrs.add(ItemDetailAttribute("Adjusted Price", "$effectivePrice SL Coins (+$adjustedIncreasePercent%)", DetailTone.DANGER))
            attrs.add(ItemDetailAttribute("Base Price", "${product.price} SL Coins", DetailTone.MUTED))
            if (adjustmentReason.isNotBlank()) {
                attrs.add(ItemDetailAttribute("Market Reason", adjustmentReason, DetailTone.GOLD))
            }
            flags.add(ItemStatusFlag("+$adjustedIncreasePercent% MARKET", DetailTone.DANGER))
        } else {
            attrs.add(ItemDetailAttribute("Price", "${product.price} SL Coins", DetailTone.GOLD))
        }
        attrs.add(ItemDetailAttribute("Category", product.category.title, DetailTone.ACCENT))

        val canAfford = currentCoins >= effectivePrice
        when {
            isAlreadyUnlocked -> flags.add(ItemStatusFlag("UNLOCKED", DetailTone.EMERALD))
            canAfford -> flags.add(ItemStatusFlag("AFFORDABLE", DetailTone.GOLD))
            else -> flags.add(ItemStatusFlag("NEED ${effectivePrice - currentCoins} SL", DetailTone.DANGER))
        }

        var effectText: String? = null
        var usageInstructions: String? = null

        when (product.category) {
            ShopCategory.REST -> {
                val friendly = formatMinutesLabel(product.durationMinutes)
                val attrValue = if (product.durationMinutes >= 60) "$friendly (${product.durationMinutes} min)" else friendly
                attrs.add(ItemDetailAttribute("Duration", attrValue, DetailTone.ACCENT))
                effectText = "Starts an official $friendly System rest countdown timer to support balanced recovery."
                usageInstructions = "Activates immediately upon purchase. You may end the timer early from Home or the Shop."
                flags.add(ItemStatusFlag("INSTANT", DetailTone.ACCENT))
            }
            ShopCategory.MOBILE_TIME -> {
                val friendly = formatMinutesLabel(product.mobileMinutes)
                val attrValue = if (product.mobileMinutes >= 60) "+$friendly (${product.mobileMinutes} min)" else "+$friendly"
                attrs.add(ItemDetailAttribute("Time Added", attrValue, DetailTone.VIOLET))
                effectText = "Credits $friendly to your stored Mobile Time balance."
                usageInstructions = "After purchasing, open the Mobile Time tab to launch a 15-minute session or use your full balance."
                flags.add(ItemStatusFlag("STACKABLE", DetailTone.VIOLET))
            }
            ShopCategory.EXTRA_EXERCISE -> {
                product.exerciseCategory?.let { exCat ->
                    attrs.add(ItemDetailAttribute("Muscle Group", exCat.label, DetailTone.ACCENT))
                }
                product.extraExerciseTarget?.let { target ->
                    attrs.add(ItemDetailAttribute("Target", target, DetailTone.DEFAULT))
                }
                attrs.add(ItemDetailAttribute("EXP Reward", "+${product.extraExerciseExp} EXP", DetailTone.EMERALD))
                val mappedRegions = BodyProgressCalculations.defaultRegionsForExercise(
                    exerciseKey = product.extraExerciseKey.orEmpty(),
                    exerciseName = product.name
                )
                if (mappedRegions.isNotEmpty()) {
                    attrs.add(
                        ItemDetailAttribute(
                            "Body Regions",
                            mappedRegions.joinToString(", ") { it.displayName },
                            DetailTone.VIOLET
                        )
                    )
                }
                effectText = "Permanently unlocks this optional bonus exercise for your Daily Mission and Body Progress."
                usageInstructions = product.extraExerciseInstructions
                    ?: "Complete anytime from Daily Mission for bonus EXP. Optional extras never trigger penalties."
                flags.add(ItemStatusFlag("ONE-TIME UNLOCK", DetailTone.EMERALD))
            }
            ShopCategory.FOOD_SHOP,
            ShopCategory.WORKOUT_REDUCTION,
            ShopCategory.WORKOUT_PROTECTION,
            ShopCategory.SPECIAL_ITEMS -> {
                val tpl = product.rewardItemTemplate
                val bonus = product.bonusItemTemplate
                if (tpl != null) {
                    if (tpl.quantity > 1) {
                        attrs.add(ItemDetailAttribute("Bundle Qty", "×${tpl.quantity} ${tpl.name}", DetailTone.ACCENT))
                        flags.add(ItemStatusFlag("×${tpl.quantity} BUNDLE", DetailTone.ACCENT))
                    }
                    if (bonus != null) {
                        val bonusQty = bonus.quantity.coerceAtLeast(1)
                        attrs.add(ItemDetailAttribute("Bonus Included", "×$bonusQty ${bonus.name}", DetailTone.EMERALD))
                        flags.add(ItemStatusFlag("+BONUS ITEM", DetailTone.EMERALD))
                    }
                    if (product.category == ShopCategory.FOOD_SHOP) {
                        attrs.add(
                            ItemDetailAttribute(
                                "Usage Type",
                                if (tpl.effectTag == "MYSTERY_FOOD_TREAT") "One-time surprise coupon" else "One-time optional coupon",
                                DetailTone.ACCENT
                            )
                        )
                    }
                    if (tpl.isSellable) {
                        val sellPrice = RpgCalculations.fixedSellPrice(tpl.minSellPrice, tpl.maxSellPrice)
                        attrs.add(ItemDetailAttribute("Resale Value", "$sellPrice SL Coins", DetailTone.GOLD))
                        flags.add(ItemStatusFlag("SELLABLE", DetailTone.GOLD))
                    } else {
                        flags.add(ItemStatusFlag("RESTRICTED", DetailTone.DANGER))
                    }
                    if (tpl.isUsable) flags.add(ItemStatusFlag("USABLE", DetailTone.EMERALD))
                    if (tpl.equipSlot != null) {
                        attrs.add(ItemDetailAttribute("Equip Slot", tpl.equipSlot, DetailTone.VIOLET))
                        flags.add(ItemStatusFlag("EQUIPPABLE", DetailTone.VIOLET))
                    }
                    effectText = effectSummaryForTag(tpl.effectTag, tpl.description)
                    usageInstructions = usageInstructionsForItem(tpl)
                }
            }
            ShopCategory.SELL -> Unit
        }

        return ResolvedItemDetails(
            title = product.name,
            subtitleCategory = product.category.title,
            rarity = rarity,
            iconKey = iconKey,
            description = product.description,
            attributes = attrs,
            statusFlags = flags,
            effectText = effectText,
            usageInstructions = usageInstructions
        )
    }

    fun resolveInventoryDetails(
        item: InventoryItemEntity,
        shopPurchases: List<ShopPurchaseEntity>
    ): ResolvedItemDetails {
        val rarity = parseRarity(item.rarity)
        val attrs = mutableListOf<ItemDetailAttribute>()
        val flags = mutableListOf<ItemStatusFlag>()

        attrs.add(ItemDetailAttribute("Owned Quantity", "×${item.quantity}", DetailTone.ACCENT))

        val originalPrice = resolveOriginalPurchasePrice(item, shopPurchases)
        if (originalPrice != null) {
            attrs.add(ItemDetailAttribute("Original Purchase", "$originalPrice SL Coins", DetailTone.DEFAULT))
        }

        val canSell = !item.isEquipped && !item.isLocked && item.isSellable
        if (item.isSellable) {
            val sellPrice = RpgCalculations.fixedSellPrice(item.minSellPrice, item.maxSellPrice)
            attrs.add(
                ItemDetailAttribute(
                    "Sell Price",
                    "$sellPrice SL Coins",
                    if (canSell) DetailTone.GOLD else DetailTone.MUTED
                )
            )
        } else {
            attrs.add(ItemDetailAttribute("Sell Price", "Non-sellable", DetailTone.DANGER))
        }

        if (item.equipSlot != null) {
            attrs.add(ItemDetailAttribute("Equipment Slot", item.equipSlot.replace("_", " "), DetailTone.VIOLET))
        }

        // Explicit status badges
        if (item.isUsable) {
            flags.add(ItemStatusFlag("USABLE", DetailTone.EMERALD))
        }
        if (item.equipSlot != null) {
            flags.add(ItemStatusFlag("EQUIPPABLE", DetailTone.VIOLET))
        }
        if (item.isEquipped) {
            flags.add(ItemStatusFlag("EQUIPPED", DetailTone.ACCENT))
        }
        if (canSell) {
            flags.add(ItemStatusFlag("SELLABLE", DetailTone.GOLD))
        } else {
            val reason = when {
                item.isEquipped -> "UNEQUIP TO SELL"
                item.isLocked -> "LOCKED"
                else -> "RESTRICTED"
            }
            flags.add(ItemStatusFlag(reason, DetailTone.DANGER))
        }

        return ResolvedItemDetails(
            title = item.name,
            subtitleCategory = item.category.replace("_", " "),
            rarity = rarity,
            iconKey = item.iconKey,
            description = item.description,
            attributes = attrs,
            statusFlags = flags,
            effectText = effectSummaryForTag(item.effectTag, null),
            usageInstructions = usageInstructionsForItem(item)
        )
    }

    private fun formatMinutesLabel(minutes: Int): String = when {
        minutes == 1 -> "1 minute"
        minutes < 60 -> "$minutes minutes"
        minutes % 60 == 0 -> {
            val hours = minutes / 60
            if (hours == 1) "1 hour" else "$hours hours"
        }
        minutes % 30 == 0 -> "${minutes / 60}.5 hours"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }

    private fun effectSummaryForTag(effectTag: String, fallback: String?): String? = when (effectTag) {
        "WORKOUT_REDUCTION_1" -> "Reduces today's mandatory core workout target by 1 exercise (never below 3/5)."
        "WORKOUT_REDUCTION" -> "Reduces today's mandatory core workout target by 2 exercises (never below 3/5)."
        "WORKOUT_REDUCTION_EXP" -> "Reduces today's core workout target by 2 (safe min 3/5) and awards +15 bonus EXP."
        "WORKOUT_REDUCTION_COIN" -> "Reduces today's core workout target by 2 (safe min 3/5) and refunds +25 SL Coins."
        "WORKOUT_PROTECTION" -> "Shields today against workout-incomplete penalties if you cannot finish all sets."
        "WORKOUT_PROTECTION_COIN" -> "Shields today against workout-incomplete penalties and refunds +20 SL Coins."
        "WORKOUT_PROTECTION_EXP" -> "Shields today against workout-incomplete penalties and grants +25 bonus EXP."
        "WORKOUT_PROTECTION_EXP_40" -> "Shields today against workout-incomplete penalties and grants +40 bonus EXP."
        "NO_PENALTY_TODAY" -> "Grants full penalty immunity for today's Daily Mission evaluation."
        "SHORT_PENALTY" -> "Shortens an active penalty into a quick 5-minute safe recovery reset."
        "RECOVERY_DAY" -> "Marks today as an official Recovery Day with no mandatory workout or penalty."
        "MYSTERY_FOOD_TREAT" ->
            "Opens to reveal 1 random optional Food Shop reward coupon stored in your Inventory plus +10 EXP."
        "TEA_TREAT",
        "DRINK_TREAT",
        "BREW_TREAT",
        "SNACK_TREAT",
        "SWEET_TREAT",
        "ICE_CREAM_TREAT",
        "JUNK_TREAT",
        "DESSERT_TREAT",
        "BREAKFAST_TREAT",
        "SPECIAL_MEAL_TREAT",
        "PREMIUM_FOOD_TREAT" ->
            "Redeems an optional one-time personal reward coupon stored safely in your Inventory."
        "GRANT_EXP_25", "HEALING_POTION", "EXP_BOOST_SMALL" ->
            "Instant consumable boost granting +25 EXP directly to your Hunter progression."
        "GRANT_EXP_50", "EXP_BOOST_LARGE" ->
            "Instant crystal boost granting +50 EXP directly to your Hunter progression."
        "CRYSTAL_TOOL_BOOST" ->
            "Precision mana resonator granting +40 EXP and +15 SL Coins immediately."
        "TELEPORT_ESCAPE" ->
            "Clears 1 active penalty safely and grants +35 EXP (or +35 EXP & +10 SL Coins if no penalty is active)."
        "KEY_SILVER" -> "Unlocks a silver vault cache for +45 SL Coins & +20 EXP."
        "KEY_GOLD" -> "Unlocks a gold vault cache for +90 SL Coins & +35 EXP."
        "KEY_DIAMOND" -> "Unlocks a diamond vault cache for +140 SL Coins & +50 EXP."
        "KEY_CRYSTAL" -> "Unlocks a sovereign crystal vault for +220 SL Coins & +80 EXP."
        "MYSTERY_BOX" -> "Shatters to grant 40–100 SL Coins and +15 EXP."
        "OPEN_SILVER_BOX", "LOOT_BOX_SILVER" -> "Opens for a guaranteed Silver-tier item or SL Coin reward."
        "OPEN_GOLD_BOX", "LOOT_BOX_GOLD" -> "Opens for a guaranteed Gold-tier item or high-value SL Coin reward."
        else -> fallback?.takeIf { it.isNotBlank() }
    }

    private fun usageInstructionsForItem(item: InventoryItemEntity): String {
        return when {
            item.category == "LOOT_BOX" ->
                "Select this Loot Box in Inventory and tap OPEN in the preview bar to reveal your reward."
            item.effectTag == "MYSTERY_FOOD_TREAT" ->
                "Select this coupon in Inventory and tap USE in the preview bar to receive a random Food Shop reward coupon plus +10 EXP."
            item.equipSlot != null ->
                "Tap EQUIP/UNEQUIP in the preview bar. Equipped items cannot be sold until unequipped."
            item.isUsable ->
                "Tap USE in the preview bar to activate this item. One unit is consumed per activation."
            item.isLocked || !item.isSellable ->
                "Protected item held in your collection. It cannot be sold."
            else ->
                "Collectible or tradeable Hunter item. Select SALE to exchange 1 unit for SL Coins."
        }
    }
}
