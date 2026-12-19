package com.example

import com.example.data.local.InventoryItemEntity
import com.example.data.local.ShopPurchaseEntity
import com.example.domain.ItemDetailsResolver
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreInventoryV4Test {

    @Test
    fun `fixedSellPrice computes deterministic midpoint safely`() {
        assertEquals(20, RpgCalculations.fixedSellPrice(10, 30))
        assertEquals(19, RpgCalculations.fixedSellPrice(15, 24))
        assertEquals(25, RpgCalculations.fixedSellPrice(25, 25))
        assertEquals(1, RpgCalculations.fixedSellPrice(-5, 0))
        assertEquals(15, RpgCalculations.fixedSellPrice(15, 5))
    }

    @Test
    fun `18-slot pagination handles empty exact multiple and partial pages`() {
        val emptySlice = ItemDetailsResolver.paginateGridItems(emptyList<Int>(), 0)
        assertEquals(0, emptySlice.pageIndex)
        assertEquals(1, emptySlice.totalPages)
        assertEquals(0, emptySlice.pageItems.size)
        assertEquals(18, emptySlice.emptySlotCount)

        val exact18 = ItemDetailsResolver.paginateGridItems((1..18).toList(), 0)
        assertEquals(1, exact18.totalPages)
        assertEquals(18, exact18.pageItems.size)
        assertEquals(0, exact18.emptySlotCount)

        val page0 = ItemDetailsResolver.paginateGridItems((1..33).toList(), 0)
        assertEquals(2, page0.totalPages)
        assertEquals(18, page0.pageItems.size)
        assertEquals(0, page0.emptySlotCount)

        val page1 = ItemDetailsResolver.paginateGridItems((1..33).toList(), 1)
        assertEquals(1, page1.pageIndex)
        assertEquals(15, page1.pageItems.size)
        assertEquals(3, page1.emptySlotCount)

        // Out-of-bounds page clamps safely
        val clampedHigh = ItemDetailsResolver.paginateGridItems((1..33).toList(), 99)
        assertEquals(1, clampedHigh.pageIndex)
        val clampedLow = ItemDetailsResolver.paginateGridItems((1..33).toList(), -5)
        assertEquals(0, clampedLow.pageIndex)
    }

    @Test
    fun `storePurchaseCategories preserves all 7 buyable tabs and excludes SELL`() {
        val categories = ItemDetailsResolver.storePurchaseCategories
        assertEquals(7, categories.size)
        assertFalse(categories.contains(ShopCategory.SELL))
        assertTrue(categories.contains(ShopCategory.REST))
        assertTrue(categories.contains(ShopCategory.EXTRA_EXERCISE))
        assertTrue(categories.contains(ShopCategory.FOOD_SHOP))
        assertTrue(categories.contains(ShopCategory.MOBILE_TIME))
        assertTrue(categories.contains(ShopCategory.WORKOUT_REDUCTION))
        assertTrue(categories.contains(ShopCategory.WORKOUT_PROTECTION))
        assertTrue(categories.contains(ShopCategory.SPECIAL_ITEMS))
    }

    @Test
    fun `all 33 store products resolve cleanly with only applicable attributes`() {
        assertTrue(RpgCatalog.shopProducts.isNotEmpty())
        RpgCatalog.shopProducts.forEach { product ->
            val details = ItemDetailsResolver.resolveShopDetails(
                product = product,
                isAlreadyUnlocked = false,
                currentCoins = 1000
            )
            assertTrue(details.title.isNotBlank())
            assertTrue(details.attributes.any { it.label == "Price" })
            assertTrue(details.attributes.any { it.label == "Category" })

            val labels = details.attributes.map { it.label }.toSet()
            when (product.category) {
                ShopCategory.REST -> {
                    assertTrue(labels.contains("Duration"))
                    assertFalse(labels.contains("Equip Slot"))
                    assertFalse(labels.contains("Muscle Group"))
                }
                ShopCategory.MOBILE_TIME -> {
                    assertTrue(labels.contains("Time Added"))
                    assertFalse(labels.contains("Duration"))
                    assertFalse(labels.contains("Muscle Group"))
                }
                ShopCategory.EXTRA_EXERCISE -> {
                    assertTrue(labels.contains("EXP Reward"))
                    assertTrue(labels.contains("Muscle Group"))
                    assertFalse(labels.contains("Duration"))
                }
                ShopCategory.FOOD_SHOP,
                ShopCategory.WORKOUT_REDUCTION,
                ShopCategory.WORKOUT_PROTECTION,
                ShopCategory.SPECIAL_ITEMS -> {
                    assertFalse(labels.contains("Duration"))
                    assertFalse(labels.contains("Time Added"))
                }
                ShopCategory.SELL -> Unit
            }
        }
    }

    @Test
    fun `inventory details match original purchase price only when recorded and reflect flags`() {
        val purchasedPass = RpgCatalog.shopProducts
            .first { it.id == "pass_workout_reduction" }
            .rewardItemTemplate!!
            .copy(quantity = 2)

        val purchases = listOf(
            ShopPurchaseEntity(
                id = "p1",
                productId = "pass_workout_reduction",
                productName = "Workout Reduction Pass",
                category = ShopCategory.WORKOUT_REDUCTION.name,
                pricePaid = 220,
                purchasedDate = "2026-12-18",
                timestampEpochMs = 1000L
            ),
            ShopPurchaseEntity(
                id = "p2",
                productId = "pass_workout_reduction",
                productName = "Workout Reduction Pass",
                category = ShopCategory.WORKOUT_REDUCTION.name,
                pricePaid = 200,
                purchasedDate = "2026-12-19",
                timestampEpochMs = 2000L
            )
        )

        val passDetails = ItemDetailsResolver.resolveInventoryDetails(purchasedPass, purchases)
        assertEquals(200, ItemDetailsResolver.resolveOriginalPurchasePrice(purchasedPass, purchases))
        assertTrue(passDetails.attributes.any { it.label == "Original Purchase" && it.value == "200 SL Coins" })
        assertTrue(passDetails.attributes.any { it.label == "Sell Price" && it.value == "142 SL Coins" })
        assertTrue(passDetails.statusFlags.any { it.label == "USABLE" })
        assertTrue(passDetails.statusFlags.any { it.label == "SELLABLE" })
        assertNotNull(passDetails.usageInstructions)

        // Equipped & unsellable item (dropped, not bought) omits Original Purchase and shows restriction
        val equippedDrop = InventoryItemEntity(
            itemId = "drop_sword",
            name = "Kasaka's Fang",
            description = "Rare blade.",
            category = "WEAPON",
            rarity = "RARE",
            quantity = 1,
            baseValue = 150,
            minSellPrice = 80,
            maxSellPrice = 120,
            equipSlot = "WEAPON",
            isEquipped = true,
            isLocked = false,
            isUsable = false,
            isSellable = true,
            iconKey = "DAGGER"
        )
        val dropDetails = ItemDetailsResolver.resolveInventoryDetails(equippedDrop, purchases)
        assertNull(ItemDetailsResolver.resolveOriginalPurchasePrice(equippedDrop, purchases))
        assertFalse(dropDetails.attributes.any { it.label == "Original Purchase" })
        assertTrue(dropDetails.statusFlags.any { it.label == "EQUIPPABLE" })
        assertTrue(dropDetails.statusFlags.any { it.label == "EQUIPPED" })
        assertTrue(dropDetails.statusFlags.any { it.label == "UNEQUIP TO SELL" })
        assertFalse(dropDetails.statusFlags.any { it.label == "SELLABLE" })
    }
}
