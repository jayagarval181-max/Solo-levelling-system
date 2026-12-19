package com.example

import com.example.domain.BodyProgressCalculations
import com.example.domain.BodyRegion
import com.example.domain.RpgCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyProgressTest {

    @Test
    fun `body region catalog contains all 8 required zones`() {
        assertEquals(8, BodyRegion.ordered.size)
        assertEquals(
            setOf("BICEPS", "FOREARMS", "CHEST", "CORE_ABS", "SHOULDERS", "BACK", "LEGS", "CALVES"),
            BodyRegion.ordered.map { it.code }.toSet()
        )
    }

    @Test
    fun `score clamping stays strictly between 0 and 100`() {
        assertEquals(0, BodyProgressCalculations.clampScore(-25))
        assertEquals(0, BodyProgressCalculations.clampScore(0))
        assertEquals(42, BodyProgressCalculations.clampScore(42))
        assertEquals(100, BodyProgressCalculations.clampScore(100))
        assertEquals(100, BodyProgressCalculations.clampScore(140))
    }

    @Test
    fun `core and shop workout mappings cover expected regions cleanly`() {
        assertEquals(
            setOf(BodyRegion.CHEST, BodyRegion.SHOULDERS),
            BodyProgressCalculations.defaultRegionsForExercise("push_ups")
        )
        assertEquals(
            setOf(BodyRegion.LEGS),
            BodyProgressCalculations.defaultRegionsForExercise("squats")
        )
        assertEquals(
            setOf(BodyRegion.CORE_ABS),
            BodyProgressCalculations.defaultRegionsForExercise("leg_raises")
        )
        assertEquals(
            setOf(BodyRegion.CORE_ABS, BodyRegion.LEGS, BodyRegion.SHOULDERS),
            BodyProgressCalculations.defaultRegionsForExercise("mountain_climbers")
        )
        assertEquals(
            setOf(BodyRegion.CORE_ABS, BodyRegion.SHOULDERS),
            BodyProgressCalculations.defaultRegionsForExercise("plank")
        )

        // All shop extra exercises resolve to at least one region
        val shopExtras = RpgCatalog.shopProducts.filter { it.extraExerciseKey != null }
        assertTrue(shopExtras.isNotEmpty())
        shopExtras.forEach { product ->
            val mapped = BodyProgressCalculations.defaultRegionsForExercise(
                exerciseKey = product.extraExerciseKey.orEmpty(),
                exerciseName = product.name
            )
            assertTrue("Expected mapping for ${product.extraExerciseKey}", mapped.isNotEmpty())
        }
    }

    @Test
    fun `region CSV encode decode deduplicates and orders consistently`() {
        val encoded = BodyProgressCalculations.encodeRegions(
            listOf(BodyRegion.LEGS, BodyRegion.CHEST, BodyRegion.LEGS)
        )
        assertEquals("CHEST,LEGS", encoded)
        assertEquals(
            setOf(BodyRegion.CHEST, BodyRegion.LEGS),
            BodyProgressCalculations.decodeRegions(encoded)
        )
        assertTrue(BodyProgressCalculations.decodeRegions("").isEmpty())
    }

    @Test
    fun `daily score and delta serialization preserves negative and clamped values`() {
        val scoreMap = mapOf(
            "BICEPS" to 12,
            "CHEST" to 145,
            "BACK" to -10
        )
        val encodedScores = BodyProgressCalculations.serializeDailyScores(scoreMap)
        val decodedScores = BodyProgressCalculations.parseDailyScores(encodedScores)
        assertEquals(12, decodedScores["BICEPS"])
        assertEquals(100, decodedScores["CHEST"])
        assertEquals(0, decodedScores["BACK"])
        assertEquals(0, decodedScores["CALVES"])

        val deltaMap = mapOf("CHEST" to 4, "CORE_ABS" to -4)
        val encodedDeltas = BodyProgressCalculations.serializeDailyDeltas(deltaMap)
        val decodedDeltas = BodyProgressCalculations.parseDailyDeltas(encodedDeltas)
        assertEquals(4, decodedDeltas["CHEST"])
        assertEquals(-4, decodedDeltas["CORE_ABS"])
        assertEquals(0, decodedDeltas["LEGS"])
    }

    @Test
    fun `overall progress milestones trigger at 1000 and every 500 points afterward`() {
        assertEquals(1000, BodyProgressCalculations.nextMilestoneTarget(0))
        assertEquals(1000, BodyProgressCalculations.nextMilestoneTarget(999))
        assertEquals(1500, BodyProgressCalculations.nextMilestoneTarget(1000))
        assertEquals(2000, BodyProgressCalculations.nextMilestoneTarget(1620))

        assertEquals(emptyList<Int>(), BodyProgressCalculations.milestonesCrossed(500, 999))
        assertEquals(listOf(1000), BodyProgressCalculations.milestonesCrossed(985, 1000))
        assertEquals(listOf(1000, 1500), BodyProgressCalculations.milestonesCrossed(990, 1520))
        assertEquals(listOf(2000), BodyProgressCalculations.milestonesCrossed(1990, 2005))
        assertEquals(emptyList<Int>(), BodyProgressCalculations.milestonesCrossed(1200, 1200))
    }

    @Test
    fun `milestone rewards grant SL coins plus tiered inventory items`() {
        val m1000 = BodyProgressCalculations.milestoneRewardFor(1000)
        val m1500 = BodyProgressCalculations.milestoneRewardFor(1500)
        val m2000 = BodyProgressCalculations.milestoneRewardFor(2000)

        assertTrue(m1000.rewardCoins > 0)
        assertTrue(m1500.rewardCoins > m1000.rewardCoins)
        assertTrue(m2000.rewardCoins > m1500.rewardCoins)
        assertTrue(m1000.rewardItem.name.isNotBlank())
        assertTrue(m1500.rewardItem.itemId != m1000.rewardItem.itemId)
    }
}
