package com.example

import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RpgCalculationsTest {

    private fun coreExercises(completedCount: Int): List<DailyExerciseEntity> {
        return RpgCatalog.coreDailyExercises.mapIndexed { idx, t ->
            DailyExerciseEntity(
                id = "2026-12-15_${t.key}",
                date = "2026-12-15",
                exerciseKey = t.key,
                name = t.name,
                details = t.details,
                isCompleted = idx < completedCount,
                isExtra = false,
                expReward = t.expReward,
                sortOrder = t.sortOrder
            )
        }
    }

    @Test
    fun `progressive level exp increases and handles multi level up`() {
        val req1 = RpgCalculations.expRequiredForLevel(1)
        val req2 = RpgCalculations.expRequiredForLevel(2)
        val req3 = RpgCalculations.expRequiredForLevel(3)
        assertTrue(req2 > req1 && req3 > req2)

        val result = RpgCalculations.applyExp(currentLevel = 1, currentExp = 0, addedExp = req1 + req2 + 15)
        assertEquals(3, result.newLevel)
        assertEquals(15, result.remainingExp)
        assertEquals(listOf(2, 3), result.levelsGained)
    }

    @Test
    fun `situation E generates no penalty when all requirements met`() {
        val log = DailyLogEntity(
            date = "2026-12-15",
            waterIntakeMl = 3000,
            waterTargetMl = 3000,
            habitStatus = "GOOD"
        )
        val eval = RpgCalculations.evaluateDailyReport("2026-12-15", coreExercises(5), log)
        assertTrue(eval.allRequirementsMet)
        assertNull(eval.penalty)
        assertTrue(eval.expEarned > 100)
    }

    @Test
    fun `situation A B C D generate accurate safe penalties including Coin and Item penalties`() {
        // Situation A: workout done, water short, habit good
        val evalA = RpgCalculations.evaluateDailyReport(
            "2026-12-15",
            coreExercises(5),
            DailyLogEntity(date = "2026-12-15", waterIntakeMl = 1000, waterTargetMl = 3000, habitStatus = "GOOD")
        )
        assertEquals("SITUATION_A", evalA.penalty?.situationCode)
        assertEquals("TASK", evalA.penalty?.penaltyType)

        // Situation B with >= 40 coins: generates COINS penalty
        val evalBCoins = RpgCalculations.evaluateDailyReport(
            date = "2026-12-15",
            exercises = coreExercises(3),
            log = DailyLogEntity(date = "2026-12-15", waterIntakeMl = 3000, waterTargetMl = 3000, habitStatus = "GOOD"),
            availableSlCoins = 80
        )
        assertEquals("SITUATION_B", evalBCoins.penalty?.situationCode)
        assertEquals("COINS", evalBCoins.penalty?.penaltyType)
        assertEquals(30, evalBCoins.penalty?.coinCost)

        // Situation B with eligible item & low coins: generates ITEM penalty
        val evalBItem = RpgCalculations.evaluateDailyReport(
            date = "2026-12-15",
            exercises = coreExercises(3),
            log = DailyLogEntity(date = "2026-12-15", waterIntakeMl = 3000, waterTargetMl = 3000, habitStatus = "GOOD"),
            availableSlCoins = 10,
            eligiblePenaltyItem = RpgCatalog.itemHealingPotion
        )
        assertEquals("SITUATION_B", evalBItem.penalty?.situationCode)
        assertEquals("ITEM", evalBItem.penalty?.penaltyType)
        assertEquals(RpgCatalog.itemHealingPotion.itemId, evalBItem.penalty?.requiredItemId)

        // Situation C: workout & water done, habit missed
        val evalC = RpgCalculations.evaluateDailyReport(
            "2026-12-15",
            coreExercises(5),
            DailyLogEntity(date = "2026-12-15", waterIntakeMl = 3000, waterTargetMl = 3000, habitStatus = "MISSED")
        )
        assertEquals("SITUATION_C", evalC.penalty?.situationCode)

        // Situation D: multiple missed
        val evalD = RpgCalculations.evaluateDailyReport(
            "2026-12-15",
            coreExercises(2),
            DailyLogEntity(date = "2026-12-15", waterIntakeMl = 500, waterTargetMl = 3000, habitStatus = "MISSED")
        )
        assertEquals("SITUATION_D", evalD.penalty?.situationCode)
        assertNotNull(evalD.penalty)
    }

    @Test
    fun `workout reduction pass lowers required core workouts safely to min 3`() {
        assertEquals(5, RpgCalculations.requiredCoreWorkouts(5, 0))
        assertEquals(3, RpgCalculations.requiredCoreWorkouts(5, 2))
        assertEquals(3, RpgCalculations.requiredCoreWorkouts(5, 5))

        val reducedLog = DailyLogEntity(
            date = "2026-12-15",
            waterIntakeMl = 3000,
            waterTargetMl = 3000,
            habitStatus = "GOOD",
            workoutReducedBy = 2
        )
        val eval = RpgCalculations.evaluateDailyReport("2026-12-15", coreExercises(3), reducedLog)
        assertTrue(eval.allRequirementsMet)
        assertNull(eval.penalty)
    }

    @Test
    fun `workout protection and recovery day prevent workout penalties`() {
        val protectedLog = DailyLogEntity(
            date = "2026-12-15",
            waterIntakeMl = 3000,
            waterTargetMl = 3000,
            habitStatus = "GOOD",
            isWorkoutProtected = true
        )
        val evalProtected = RpgCalculations.evaluateDailyReport("2026-12-15", coreExercises(0), protectedLog)
        assertTrue(evalProtected.allRequirementsMet)
        assertNull(evalProtected.penalty)

        val recoveryLog = DailyLogEntity(
            date = "2026-12-15",
            waterIntakeMl = 0,
            waterTargetMl = 3000,
            habitStatus = "MISSED",
            isRecoveryDay = true
        )
        val evalRecovery = RpgCalculations.evaluateDailyReport("2026-12-15", coreExercises(0), recoveryLog)
        assertNull(evalRecovery.penalty)
    }

    @Test
    fun `10 hunter ranks E through V evaluate cleanly against thresholds`() {
        val thresholds = RpgCatalog.defaultRankThresholds()
        assertEquals(
            listOf("E", "D", "C", "B", "A", "S", "K", "R", "W", "V"),
            RpgCatalog.hunterRanks.map { it.code }
        )

        assertEquals("E", RpgCalculations.evaluateHighestEligibleRank(1, 0, 0, thresholds))
        assertEquals("D", RpgCalculations.evaluateHighestEligibleRank(2, 150, 1, thresholds))
        assertEquals("S", RpgCalculations.evaluateHighestEligibleRank(12, 2200, 16, thresholds))
        assertEquals("V", RpgCalculations.evaluateHighestEligibleRank(32, 12000, 60, thresholds))
    }

    @Test
    fun `loot boxes and V2 catalog items roll valid outcomes and drop rates sum to 100`() {
        assertEquals(100, RpgCatalog.silverBoxProbabilities.sumOf { it.percent })
        assertEquals(100, RpgCatalog.goldBoxProbabilities.sumOf { it.percent })
        assertEquals(7, RpgCatalog.weeklyLoginRewards.size)
        assertFalse(RpgCatalog.weeklyLoginRewards[4].isLootBox)
        assertTrue(RpgCatalog.weeklyLoginRewards[5].isLootBox)
        assertTrue(RpgCatalog.weeklyLoginRewards[6].isLootBox)

        val rng = Random(42)
        repeat(20) {
            val silver = RpgCatalog.rollLootBox(isGoldBox = false, random = rng)
            assertNotNull(silver.item)
            val gold = RpgCatalog.rollLootBox(isGoldBox = true, random = rng)
            assertNotNull(gold.item)
        }
    }

    @Test
    fun `dob masking hides month and day while keeping birth year`() {
        assertEquals("••/••/1998", RpgCalculations.maskDob("05/14/1998"))
        assertEquals("••/••/••••", RpgCalculations.maskDob("98"))
    }

    @Test
    fun `sell offer stays within min and max range`() {
        repeat(30) {
            val offer = RpgCalculations.generateSellOffer(25, 45)
            assertTrue(offer in 25..45)
        }
    }
}
