package com.example

import com.example.domain.ItemDetailsResolver
import com.example.domain.ItemRarity
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreExpansionV45Test {

    @Test
    fun `store keeps exact 7 purchasable categories without adding or removing any`() {
        val expected = listOf(
            ShopCategory.REST,
            ShopCategory.EXTRA_EXERCISE,
            ShopCategory.FOOD_SHOP,
            ShopCategory.MOBILE_TIME,
            ShopCategory.WORKOUT_REDUCTION,
            ShopCategory.WORKOUT_PROTECTION,
            ShopCategory.SPECIAL_ITEMS
        )
        assertEquals(expected.size, ItemDetailsResolver.storePurchaseCategories.size)
        assertEquals(expected.toSet(), ItemDetailsResolver.storePurchaseCategories.toSet())
        assertFalse(ItemDetailsResolver.storePurchaseCategories.contains(ShopCategory.SELL))
    }

    @Test
    fun `every non-workout store category has at least 10 varieties and extra exercises stay untouched`() {
        val byCategory = RpgCatalog.shopProducts.groupBy { it.category }

        val nonWorkoutCategories = listOf(
            ShopCategory.REST,
            ShopCategory.MOBILE_TIME,
            ShopCategory.FOOD_SHOP,
            ShopCategory.WORKOUT_REDUCTION,
            ShopCategory.WORKOUT_PROTECTION,
            ShopCategory.SPECIAL_ITEMS
        )
        nonWorkoutCategories.forEach { category ->
            val items = byCategory[category].orEmpty()
            assertTrue("Expected >= 10 items in $category but found ${items.size}", items.size >= 10)
        }

        // Strict workout protection: all 17 EXTRA_EXERCISE items untouched
        assertEquals(17, byCategory[ShopCategory.EXTRA_EXERCISE].orEmpty().size)
    }

    @Test
    fun `all store products have unique ids unique names non-blank descriptions and positive prices`() {
        val products = RpgCatalog.shopProducts
        assertEquals(products.size, products.map { it.id }.toSet().size)
        assertEquals(products.size, products.map { it.name }.toSet().size)

        products.forEach { product ->
            assertTrue("Empty description for ${product.id}", product.description.isNotBlank())
            assertTrue("Non-positive price for ${product.id}", product.price > 0)
            assertTrue("Invalid category SELL for ${product.id}", product.category != ShopCategory.SELL)
        }
    }

    @Test
    fun `existing baseline item ids and prices are preserved`() {
        val expectedPrices = mapOf(
            "rest_5" to 15,
            "rest_10" to 25,
            "rest_15" to 35,
            "mobile_15" to 30,
            "mobile_30" to 55,
            "mobile_60" to 95,
            "treat_tea" to 30,
            "treat_coffee" to 35,
            "treat_sweet" to 45,
            "treat_junk_food" to 60,
            "pass_workout_reduction" to 220,
            "pass_workout_protection" to 280,
            "special_recovery_day" to 350,
            "special_short_penalty" to 500,
            "special_no_penalty" to 999
        )
        val byId = RpgCatalog.shopProducts.associateBy { it.id }
        expectedPrices.forEach { (id, price) ->
            val product = byId[id]
            assertNotNull("Missing baseline product $id", product)
            assertEquals("Baseline price changed for $id", price, product!!.price)
        }
    }

    @Test
    fun `rest and mobile time prices scale strictly monotonically with duration`() {
        val restItems = RpgCatalog.shopProducts
            .filter { it.category == ShopCategory.REST }
            .sortedBy { it.durationMinutes }
        for (i in 1 until restItems.size) {
            assertTrue(
                "REST duration did not increase: ${restItems[i - 1].id} vs ${restItems[i].id}",
                restItems[i].durationMinutes > restItems[i - 1].durationMinutes
            )
            assertTrue(
                "REST price did not increase: ${restItems[i - 1].id} (${restItems[i - 1].price}) vs ${restItems[i].id} (${restItems[i].price})",
                restItems[i].price > restItems[i - 1].price
            )
        }

        val mobileItems = RpgCatalog.shopProducts
            .filter { it.category == ShopCategory.MOBILE_TIME }
            .sortedBy { it.mobileMinutes }
        for (i in 1 until mobileItems.size) {
            assertTrue(
                "MOBILE_TIME duration did not increase: ${mobileItems[i - 1].id} vs ${mobileItems[i].id}",
                mobileItems[i].mobileMinutes > mobileItems[i - 1].mobileMinutes
            )
            assertTrue(
                "MOBILE_TIME price did not increase: ${mobileItems[i - 1].id} (${mobileItems[i - 1].price}) vs ${mobileItems[i].id} (${mobileItems[i].price})",
                mobileItems[i].price > mobileItems[i - 1].price
            )
        }
    }

    @Test
    fun `item details surface bundle qty bonus items friendly durations and accurate effects`() {
        val byId = RpgCatalog.shopProducts.associateBy { it.id }

        // Guardian Cache bundle
        val guardian = byId.getValue("bundle_guardian_cache")
        assertEquals(2, guardian.rewardItemTemplate?.quantity)
        assertEquals("special_recovery_day", guardian.bonusItemTemplate?.itemId)
        val guardianDetails = ItemDetailsResolver.resolveShopDetails(guardian, false, 2000)
        assertTrue(guardianDetails.attributes.any { it.label == "Bundle Qty" && it.value.contains("×2") })
        assertTrue(guardianDetails.attributes.any { it.label == "Bonus Included" && it.value.contains("Recovery Day Pass") })
        assertTrue(guardianDetails.statusFlags.any { it.label == "+BONUS ITEM" })
        assertTrue(guardianDetails.statusFlags.any { it.label == "×2 BUNDLE" })

        // Friendly long duration formatting & rarity scaling
        val rest90 = ItemDetailsResolver.resolveShopDetails(byId.getValue("rest_90"), false, 500)
        assertEquals(ItemRarity.EPIC, rest90.rarity)
        assertTrue(rest90.attributes.any { it.label == "Duration" && it.value == "1.5 hours (90 min)" })

        val rest180 = ItemDetailsResolver.resolveShopDetails(byId.getValue("rest_180"), false, 500)
        assertEquals(ItemRarity.LEGENDARY, rest180.rarity)
        assertTrue(rest180.attributes.any { it.label == "Duration" && it.value == "3 hours (180 min)" })

        val mobile300 = ItemDetailsResolver.resolveShopDetails(byId.getValue("mobile_300"), false, 500)
        assertEquals(ItemRarity.LEGENDARY, mobile300.rarity)
        assertTrue(mobile300.attributes.any { it.label == "Time Added" && it.value == "+5 hours (300 min)" })

        // Mystery Food Reward coupon
        val mysteryFood = ItemDetailsResolver.resolveShopDetails(byId.getValue("treat_mystery_food"), false, 500)
        assertTrue(mysteryFood.attributes.any { it.label == "Usage Type" && it.value.contains("surprise coupon", ignoreCase = true) })
        assertTrue(mysteryFood.effectText.orEmpty().contains("random", ignoreCase = true))
        assertTrue(mysteryFood.usageInstructions.orEmpty().contains("USE", ignoreCase = true))

        // Every non-exercise product has non-blank effect & usage text
        RpgCatalog.shopProducts.forEach { product ->
            val details = ItemDetailsResolver.resolveShopDetails(product, false, 2000)
            assertFalse("Blank effectText for ${product.id}", details.effectText.isNullOrBlank())
            assertFalse("Blank usageInstructions for ${product.id}", details.usageInstructions.isNullOrBlank())
        }

        // Verify distinct special item effects resolve accurately (not falling back to blank or generic)
        val healingDetails = ItemDetailsResolver.resolveShopDetails(byId.getValue("shop_healing_potion"), false, 500)
        assertTrue(healingDetails.effectText.orEmpty().contains("+25 EXP"))
        val crystalKeyDetails = ItemDetailsResolver.resolveShopDetails(byId.getValue("shop_crystal_key"), false, 500)
        assertTrue(crystalKeyDetails.effectText.orEmpty().contains("+220 SL Coins"))
        val goldBoxDetails = ItemDetailsResolver.resolveShopDetails(byId.getValue("shop_gold_loot_box"), false, 500)
        assertTrue(goldBoxDetails.effectText.orEmpty().contains("Gold-tier"))
    }
}
