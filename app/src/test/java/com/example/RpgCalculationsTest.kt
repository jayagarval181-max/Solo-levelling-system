package com.example

import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun `situation A B C D generate accurate safe penalties`() {
        // Situation A: workout done, water short, habit good
        val evalA = RpgCalculations.evaluateDailyReport(
            "2026-12-15",
            coreExercises(5),
            DailyLogEntity(date = "2026-12-15", waterIntakeMl = 1000, waterTargetMl = 3000, habitStatus = "GOOD")
        )
        assertEquals("SITUATION_A", evalA.penalty?.situationCode)

        // Situation B: water done, workout incomplete, habit good
        val evalB = RpgCalculations.evaluateDailyReport(
            "2026-12-15",
            coreExercises(3),
            DailyLogEntity(date = "2026-12-15", waterIntakeMl = 3000, waterTargetMl = 3000, habitStatus = "GOOD")
        )
        assertEquals("SITUATION_B", evalB.penalty?.situationCode)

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
    fun `recovery day and penalty protection prevent penalties`() {
        val log = DailyLogEntity(
            date = "2026-12-15",
            waterIntakeMl = 0,
            waterTargetMl = 3000,
            habitStatus = "MISSED",
            isRecoveryDay = true
        )
        val eval = RpgCalculations.evaluateDailyReport("2026-12-15", coreExercises(0), log)
        assertNull(eval.penalty)
    }

    @Test
    fun `sell offer stays within min and max range`() {
        repeat(30) {
            val offer = RpgCalculations.generateSellOffer(25, 45)
            assertTrue(offer in 25..45)
        }
    }
}
