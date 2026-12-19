package com.example.domain

import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.PenaltyEntity
import com.example.data.local.RankThresholdEntity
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
    const val MIN_SAFE_CORE_WORKOUTS = 3

    fun expRequiredForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return 100 + (safeLevel - 1) * 60 + ((safeLevel - 1) * (safeLevel - 1) * 10)
    }

    fun evaluateHighestEligibleRank(
        level: Int,
        totalExpEarned: Int,
        missionsCompleted: Int,
        thresholds: List<RankThresholdEntity>
    ): String {
        val sorted = if (thresholds.isEmpty()) RpgCatalog.defaultRankThresholds()
        else thresholds.sortedBy { it.sortOrder }

        var highest = "E"
        for (t in sorted) {
            if (level >= t.minLevel && totalExpEarned >= t.minTotalExp && missionsCompleted >= t.minMissionsCompleted) {
                highest = t.rankCode
            }
        }
        return highest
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

    fun requiredCoreWorkouts(totalCoreCount: Int, reductionCount: Int): Int {
        if (totalCoreCount <= 0) return 0
        val reduced = (totalCoreCount - reductionCount.coerceAtLeast(0))
        return reduced.coerceAtLeast(MIN_SAFE_CORE_WORKOUTS.coerceAtMost(totalCoreCount))
    }

    fun evaluateDailyReport(
        date: String,
        exercises: List<DailyExerciseEntity>,
        log: DailyLogEntity,
        availableSlCoins: Int = 0,
        eligiblePenaltyItem: InventoryItemEntity? = null,
        nowMs: Long = System.currentTimeMillis()
    ): DailyEvaluationResult {
        val completedExercises = exercises.count { it.isCompleted }
        val incompleteExercises = (exercises.size - completedExercises).coerceAtLeast(0)

        val coreExercises = exercises.filter { !it.isExtra }
        val completedCoreCount = coreExercises.count { it.isCompleted }
        val requiredCore = requiredCoreWorkouts(coreExercises.size, log.workoutReducedBy)
        val workoutComplete = coreExercises.isNotEmpty() && completedCoreCount >= requiredCore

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
        val effectiveWorkoutComplete = workoutComplete || log.isWorkoutProtected
        val allCleared = effectiveWorkoutComplete && hydrationComplete && habitGoodOrMixed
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

        val penalty = buildSafeV2Penalty(
            date = date,
            workoutComplete = effectiveWorkoutComplete,
            hydrationComplete = hydrationComplete,
            habitMaintained = habitGoodOrMixed,
            waterIntakeMl = log.waterIntakeMl,
            waterTargetMl = log.waterTargetMl,
            availableSlCoins = availableSlCoins,
            eligiblePenaltyItem = eligiblePenaltyItem,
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

    private fun buildSafeV2Penalty(
        date: String,
        workoutComplete: Boolean,
        hydrationComplete: Boolean,
        habitMaintained: Boolean,
        waterIntakeMl: Int,
        waterTargetMl: Int,
        availableSlCoins: Int,
        eligiblePenaltyItem: InventoryItemEntity?,
        nowMs: Long
    ): PenaltyEntity {
        val incompleteCount = listOf(workoutComplete, hydrationComplete, habitMaintained).count { !it }
        return when {
            // Situation A: Workout cleared, hydration incomplete
            workoutComplete && !hydrationComplete && habitMaintained -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_A",
                title = "Hydration & Mobility Calibration",
                description = "Hydration progress logged at $waterIntakeMl / $waterTargetMl ml. Take a calm 5-minute walk, sip water comfortably at your own pace, and stretch your shoulders.",
                expReward = 20,
                createdAtEpochMs = nowMs,
                penaltyType = "TASK"
            )

            // Situation B: Hydration cleared, workout incomplete -> V2 Coin, Item, or Safe Task penalty
            !workoutComplete && hydrationComplete && habitMaintained -> {
                when {
                    eligiblePenaltyItem != null && availableSlCoins < 40 -> PenaltyEntity(
                        id = "penalty_$date",
                        dateReceived = date,
                        situationCode = "SITUATION_B",
                        title = "Tribute of Discipline (Item Penalty)",
                        description = "Daily workout target was incomplete. Submit 1 × ${eligiblePenaltyItem.name} from your Inventory or confirm to resolve the trial.",
                        expReward = 25,
                        createdAtEpochMs = nowMs,
                        penaltyType = "ITEM",
                        requiredItemId = eligiblePenaltyItem.itemId,
                        requiredItemName = eligiblePenaltyItem.name
                    )
                    availableSlCoins >= 40 -> PenaltyEntity(
                        id = "penalty_$date",
                        dateReceived = date,
                        situationCode = "SITUATION_B",
                        title = "Hunter Guild Fine (Coin Penalty)",
                        description = "Daily workout target was incomplete. Pay 30 SL Coins to clear the System sanction safely.",
                        expReward = 25,
                        createdAtEpochMs = nowMs,
                        penaltyType = "COINS",
                        coinCost = 30
                    )
                    else -> PenaltyEntity(
                        id = "penalty_$date",
                        dateReceived = date,
                        situationCode = "SITUATION_B",
                        title = "Focused Recovery Circuit",
                        description = "Daily workout was incomplete. Complete 10 minutes of gentle bodyweight mobility and 1 controlled set of any missed exercise.",
                        expReward = 25,
                        createdAtEpochMs = nowMs,
                        penaltyType = "TASK"
                    )
                }
            }

            // Situation C: Workout & hydration cleared, habits incomplete
            workoutComplete && hydrationComplete && !habitMaintained -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_C",
                title = "Digital Detox & Workspace Reset",
                description = "Physical goals cleared, but daily habits drifted. Put your phone aside for 15 minutes, tidy your desk or room, and write down one priority for tomorrow.",
                expReward = 25,
                createdAtEpochMs = nowMs,
                penaltyType = "TASK"
            )

            // Situation D: Multiple requirements incomplete
            incompleteCount >= 2 -> {
                if (availableSlCoins >= 50) {
                    PenaltyEntity(
                        id = "penalty_$date",
                        dateReceived = date,
                        situationCode = "SITUATION_D",
                        title = "Shadow Trial Sanction (Coin + Reset)",
                        description = "Multiple daily targets were missed (Hydration: $waterIntakeMl/$waterTargetMl ml). Pay 40 SL Coins and take a 10-minute calming walk to restore discipline.",
                        expReward = 35,
                        createdAtEpochMs = nowMs,
                        penaltyType = "COINS",
                        coinCost = 40
                    )
                } else {
                    PenaltyEntity(
                        id = "penalty_$date",
                        dateReceived = date,
                        situationCode = "SITUATION_D",
                        title = "Shadow Trial: Steady Realignment",
                        description = "Multiple daily targets were missed. Take a 10-minute refreshing walk, do 5 minutes of relaxed stretching, and organize one small area around you.",
                        expReward = 35,
                        createdAtEpochMs = nowMs,
                        penaltyType = "TASK"
                    )
                }
            }

            else -> PenaltyEntity(
                id = "penalty_$date",
                dateReceived = date,
                situationCode = "SITUATION_D",
                title = "Mindful Reset Trial",
                description = "Complete 5 minutes of light stretching and set up your space for tomorrow's mission.",
                expReward = 20,
                createdAtEpochMs = nowMs,
                penaltyType = "TASK"
            )
        }
    }

    fun generateSellOffer(minPrice: Int, maxPrice: Int, random: Random = Random.Default): Int {
        val low = minPrice.coerceAtLeast(1)
        val high = maxPrice.coerceAtLeast(low)
        return if (low == high) low else random.nextInt(low, high + 1)
    }

    /**
     * Deterministic fixed selling price (midpoint of the item's min–max sell range).
     */
    fun fixedSellPrice(minPrice: Int, maxPrice: Int): Int {
        val low = minPrice.coerceAtLeast(1)
        val high = maxPrice.coerceAtLeast(low)
        return (low + high) / 2
    }

    fun maskDob(dob: String): String {
        val clean = dob.trim()
        if (clean.length < 4) return "••/••/••••"
        val yearPart = clean.takeLast(4)
        return "••/••/$yearPart"
    }
}
