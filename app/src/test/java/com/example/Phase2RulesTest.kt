package com.example

import com.example.domain.ItemDetailsResolver
import com.example.domain.Phase2Rules
import com.example.domain.RpgCatalog
import com.example.domain.WorkoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2RulesTest {

    @Test
    fun workoutValidation_acceptsValidRepsAndDuration() {
        assertNull(Phase2Rules.validateWorkoutConfig(sets = 3, reps = 12, durationSeconds = 0, restSeconds = 45))
        assertNull(Phase2Rules.validateWorkoutConfig(sets = 2, reps = 0, durationSeconds = 60, restSeconds = 30))
        assertNull(Phase2Rules.validateWorkoutConfig(sets = 4, reps = 10, durationSeconds = 30, restSeconds = 60))
    }

    @Test
    fun workoutValidation_rejectsInvalidBounds() {
        assertNotNull(Phase2Rules.validateWorkoutConfig(sets = 0, reps = 12, durationSeconds = 0, restSeconds = 45))
        assertNotNull(Phase2Rules.validateWorkoutConfig(sets = 11, reps = 12, durationSeconds = 0, restSeconds = 45))
        assertNotNull(Phase2Rules.validateWorkoutConfig(sets = 3, reps = 0, durationSeconds = 0, restSeconds = 30))
        assertNotNull(Phase2Rules.validateWorkoutConfig(sets = 3, reps = 12, durationSeconds = 0, restSeconds = 301))
    }

    @Test
    fun fullWorkoutCatalog_coversCategoriesWithoutDuplicates() {
        val catalog = Phase2Rules.fullWorkoutCatalog()
        assertEquals(catalog.size, catalog.map { it.exerciseKey }.distinct().size)
        val categoriesPresent = catalog.map { it.category }.toSet()
        assertTrue(categoriesPresent.contains(WorkoutCategory.CHEST))
        assertTrue(categoriesPresent.contains(WorkoutCategory.BACK))
        assertTrue(categoriesPresent.contains(WorkoutCategory.SHOULDERS))
        assertTrue(categoriesPresent.contains(WorkoutCategory.BICEPS))
        assertTrue(categoriesPresent.contains(WorkoutCategory.FOREARMS))
        assertTrue(categoriesPresent.contains(WorkoutCategory.CORE_ABS))
        assertTrue(categoriesPresent.contains(WorkoutCategory.LEGS))
        assertTrue(categoriesPresent.contains(WorkoutCategory.CALVES))
        assertTrue(categoriesPresent.contains(WorkoutCategory.CARDIO))
        assertTrue(categoriesPresent.contains(WorkoutCategory.OTHER))
    }

    @Test
    fun marketAdjustment_usesConfirmedDefaultsAndEnforcesCap() {
        val first = Phase2Rules.computeMarketAdjustment(
            periodKey = "2026-12-19",
            previousIncreasePercent = 0,
            normalBadCount = 2, // +10%
            highBadCount = 1    // +10%
        )
        assertEquals(20, first.deltaPercent)
        assertEquals(20, first.newPercent)

        val capped = Phase2Rules.computeMarketAdjustment(
            periodKey = "2026-12-20",
            previousIncreasePercent = 45,
            normalBadCount = 3, // +15% raw -> clamped to +5%
            highBadCount = 1
        )
        assertEquals(5, capped.deltaPercent)
        assertEquals(50, capped.newPercent)
    }

    @Test
    fun adjustedPrice_matchesPercentageAndNeverDropsBelowBase() {
        assertEquals(100, Phase2Rules.computeAdjustedPrice(100, 0))
        assertEquals(115, Phase2Rules.computeAdjustedPrice(100, 15))
        assertEquals(150, Phase2Rules.computeAdjustedPrice(100, 80, maxCapPercent = 50))
        assertEquals(0, Phase2Rules.computeAdjustedPrice(0, 25))
    }

    @Test
    fun clampDeduction_neverGoesNegative() {
        val (ded1, after1) = Phase2Rules.clampDeduction(available = 10, requested = 25)
        assertEquals(10, ded1)
        assertEquals(0, after1)

        val (ded2, after2) = Phase2Rules.clampDeduction(available = 40, requested = 15)
        assertEquals(15, ded2)
        assertEquals(25, after2)
    }

    @Test
    fun formatRemainingDuration_handlesHoursMinutesAndExpired() {
        assertEquals("Expired", Phase2Rules.formatRemainingDuration(0L))
        assertEquals("Expired", Phase2Rules.formatRemainingDuration(-5000L))
        assertEquals("6h 0m", Phase2Rules.formatRemainingDuration(6L * 60L * 60L * 1000L))
        assertEquals("1h 30m", Phase2Rules.formatRemainingDuration(90L * 60L * 1000L))
    }

    @Test
    fun itemDetailsResolver_showsAdjustedAndBasePriceWhenIncreased() {
        val product = RpgCatalog.shopProducts.first { it.price > 0 }
        val details = ItemDetailsResolver.resolveShopDetails(
            product = product,
            isAlreadyUnlocked = false,
            currentCoins = 500,
            adjustedIncreasePercent = 10,
            maxCapPercent = 50,
            adjustmentReason = "+10% from 1 High Bad Habit"
        )
        assertTrue(details.attributes.any { it.label == "Adjusted Price" })
        assertTrue(details.attributes.any { it.label == "Base Price" })
        assertTrue(details.attributes.any { it.label == "Market Reason" })
    }

    @Test
    fun defaultSeedHabits_containsAllThreeTypes() {
        val habits = Phase2Rules.defaultSeedHabits()
        assertTrue(habits.any { it.type == "GOOD" })
        assertTrue(habits.any { it.type == "BAD_NORMAL" })
        assertTrue(habits.any { it.type == "BAD_HIGH" })
    }
}
