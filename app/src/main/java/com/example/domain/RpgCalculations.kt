package com.example.domain

import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.PenaltyEntity
import kotlin.random.Random

data class LevelProgressResult(
    val newLevel: Int,
    val remainingExp: Int,
    val levelsGained: List<Int>
)

data class DailyEvaluationResult(
    val completedWorkouts: Int,
    val incompleteWorkouts: Int,
    val expEarned: Int,
    val coinsEarned: Int,
    val allRequirementsMet: Boolean,
    val penalty: PenaltyEntity?
)

object RpgCalculations {

    const val MIN_WATER_TARGET_ML = 1500
    const val MAX_WATER_TARGET_ML = 4500
    const val DEFAULT_WATER_TARGET_ML = 3000

    fun expRequiredForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return 100 + (safeLevel - 1) * 60 + ((safeLevel - 1) * (safeLevel - 1) * 10)
    }

    fun hunterRankForLevel(level: Int): String {
        return when {
            level >= 25 -> "SHADOW MONARCH"
            level >= 17 -> "S-RANK HUNTER"
            level >= 12 -> "A-RANK HUNTER"
            level >= 8 -> "B-RANK HUNTER"
            level >= 5 -> "C-RANK HUNTER"
            level >= 3 -> "D-RANK HUNTER"
            else -> "E-RANK AWAKENED"
        }
    }

    fun applyExp(currentLevel: Int, currentExp: Int, addedExp: Int): LevelProgressResult {
        var lvl = currentLevel.coerceAtLeast(1)
        var exp = (currentExp + addedExp).coerceAtLeast(0)
        val gained = mutableListOf<Int>()
        while (exp >= expRequiredForLevel(lvl)) {
            exp -= expRequiredForLevel(lvl)
            lvl += 1
            gained.add(lvl)
        }
        return LevelProgressResult(
            newLevel = lvl,
            remainingExp = exp,
            levelsGained = gained
        )
    }

    fun evaluateDailyReport(
        date: String,
        exercises: List<DailyExerciseEntity>,
        log: DailyLogEntity,
        nowMs: Long = System.currentTimeMillis()
    ): DailyEvaluationResult {
        val completedExercises = exercises.count { it.isCompleted }
        val incompleteExercises = (exercises.size - completedExercises).coerceAtLeast(0)

        // Core 5 exercises determine workout completion; extra exercises grant bonus EXP
        val coreExercises = exercises.filter { !it.isExtra }
        val workoutComplete = coreExercises.isNotEmpty() && coreExercises.all { it.isCompleted }
        val hydrationComplete = log.waterIntakeMl >= log.waterTargetMl
        val habitGoodOrMixed = log.habitStatus == "GOOD" || log.habitStatus == "MIXED"
        val habitGood = log.habitStatus == "GOOD"

        if (log.isRecoveryDay) {
            return DailyEvaluationResult(
                completedWorkouts = completedExercises,
                incompleteWorkouts = incompleteExercises,
                expEarned = 40 + exercises.filter { it.isCompleted }.sumOf { it.expReward },
                coinsEarned = 15,
                allRequirementsMet = true,
                penalty = null
            )
        }

        val exerciseExp = exercises.filter { it.isCompleted }.sumOf { it.expReward }
        val waterExp = if (hydrationComplete) 30 else 0
        val habitExp = when (log.habitStatus) {
            "GOOD" -> 35
            "MIXED" -> 15
            else -> 0
        }
        val allCleared = workoutComplete && hydrationComplete && habitGoodOrMixed
        val bonusExp = if (allCleared && habitGood) 30 else 0
        val totalExp = exerciseExp + waterExp + habitExp + bonusExp

        val baseCoins = (completedExercises * 3) +
            (if (hydrationComplete) 8 else 0) +
            (if (habitGood) 10 else if (log.habitStatus == "MIXED") 5 else 0) +
            (if (allCleared) 20 else 0)

        if (allCleared || log.isPenaltyProtected) {
            return DailyEvaluationResult(
                completedWorkouts = completedExercises,
                incompleteWorkouts = incompleteExercises,
                expEarned = totalExp,
                coinsEarned = baseCoins,
                allRequirementsMet = allCleared,
                penalty = null
            )
        }

        val penalty = buildSafePenalty(
            date = date,
            workoutComplete = workoutComplete,
            hydrationComplete = hydrationComplete,
            habitMaintained = habitGoodOrMixed,
            nowMs = nowMs
        )

        return DailyEvaluationResult(
            completedWorkouts = completedExercises,
            incompleteWorkouts = incompleteExercises,
            expEarned = totalExp,
            coinsEarned = baseCoins,
            allRequirementsMet = false,
            penalty = penalty
        )
    }

    private fun buildSafePenalty(
        date: String,
        workoutComplete: Boolean,
        hydrationComplete: Boolean,
        habitMaintained: Boolean,
        nowMs: Long
    ): PenaltyEntity {
        val incompleteCount = listOf(workoutComplete, hydrationComplete, habitMaintained).count { !it }
        return when {
            // Situation A: Workout completed, hydration target not reached
            workoutComplete && !hydrationComplete && habitMaintained -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_A",
                title = "Mindful Hydration & Mobility Reset",
                description = "Workout cleared, but hydration goal was missed. Take a calm 5-minute walk, sip water comfortably at your own pace, and perform gentle neck and shoulder stretches.",
                expReward = 20,
                createdAtEpochMs = nowMs
            )
            // Situation B: Hydration target reached, workout incomplete
            !workoutComplete && hydrationComplete && habitMaintained -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_B",
                title = "Focused Recovery Circuit",
                description = "Hydration goal reached, but daily workout was incomplete. Complete 10 minutes of gentle bodyweight mobility and 1 controlled set of any missed exercise at a comfortable pace.",
                expReward = 25,
                createdAtEpochMs = nowMs
            )
            // Situation C: Workout and hydration completed, habits not maintained
            workoutComplete && hydrationComplete && !habitMaintained -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_C",
                title = "Digital Detox & Workspace Reset",
                description = "Physical goals cleared, but daily habits drifted. Put your phone aside for 15 minutes, tidy your desk or room, and write down one clear intention for tomorrow.",
                expReward = 25,
                createdAtEpochMs = nowMs
            )
            // Situation D: Multiple daily requirements incomplete
            incompleteCount >= 2 -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_D",
                title = "Shadow Trial: Steady Realignment",
                description = "Multiple daily targets were missed. Take a 10-minute refreshing walk, do 5 minutes of relaxed stretching, sip water if thirsty, and organize one small area around you.",
                expReward = 35,
                createdAtEpochMs = nowMs
            )
            else -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_D",
                title = "Mindful Reset Trial",
                description = "Complete 5 minutes of light stretching and set up your space for tomorrow's mission.",
                expReward = 20,
                createdAtEpochMs = nowMs
            )
        }
    }

    fun generateSellOffer(minPrice: Int, maxPrice: Int, random: Random = Random.Default): Int {
        val low = minPrice.coerceAtLeast(1)
        val high = maxPrice.coerceAtLeast(low)
        return if (low == high) low else random.nextInt(low, high + 1)
    }
}
