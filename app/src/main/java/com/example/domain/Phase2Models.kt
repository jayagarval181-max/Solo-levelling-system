package com.example.domain

import com.example.data.local.CustomWorkoutItemEntity
import com.example.data.local.HabitEntity
import kotlin.math.roundToInt

enum class WorkoutCategory(val code: String, val label: String) {
    CHEST("CHEST", "Chest"),
    BACK("BACK", "Back"),
    SHOULDERS("SHOULDERS", "Shoulders"),
    BICEPS("BICEPS", "Biceps"),
    FOREARMS("FOREARMS", "Forearms"),
    CORE_ABS("CORE_ABS", "Core / Abs"),
    LEGS("LEGS", "Legs"),
    CALVES("CALVES", "Calves"),
    CARDIO("CARDIO", "Cardio"),
    OTHER("OTHER", "Other");

    companion object {
        fun fromCode(code: String): WorkoutCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class HabitType(val code: String, val label: String) {
    GOOD("GOOD", "Good Habit"),
    BAD_NORMAL("BAD_NORMAL", "Normal Bad Habit"),
    BAD_HIGH("BAD_HIGH", "High Bad Habit");

    companion object {
        fun fromCode(code: String): HabitType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: GOOD
    }
}

enum class AdvancedPenaltyCategory(val code: String, val label: String) {
    STORE_LOCK("STORE_LOCK", "Store Lock Penalty"),
    GROWTH_SCORE("GROWTH_SCORE", "Growth Score Penalty"),
    LEVEL_PROGRESS("LEVEL_PROGRESS", "Level Progress Penalty"),
    BODY_PROGRESS("BODY_PROGRESS", "Body Progress Penalty"),
    ACTIVITY("ACTIVITY", "Activity Penalty");

    companion object {
        fun fromCode(code: String): AdvancedPenaltyCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: GROWTH_SCORE
    }
}

enum class AdvancedPenaltyStatus(val code: String, val label: String) {
    ACTIVE("ACTIVE", "Active"),
    COMPLETED("COMPLETED", "Completed"),
    EXPIRED("EXPIRED", "Expired"),
    PROTECTED("PROTECTED", "Protected");

    companion object {
        fun fromCode(code: String): AdvancedPenaltyStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

data class WorkoutCatalogEntry(
    val exerciseKey: String,
    val name: String,
    val category: WorkoutCategory,
    val isDefaultCore: Boolean,
    val requiresStorePurchase: Boolean,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultDurationSeconds: Int,
    val defaultRestSeconds: Int,
    val expReward: Int,
    val instructions: String
)

data class MarketPriceAdjustmentResult(
    val periodKey: String,
    val normalBadCount: Int,
    val highBadCount: Int,
    val deltaPercent: Int,
    val previousPercent: Int,
    val newPercent: Int,
    val reason: String
)

object Phase2Rules {
    // Confirmed Market Price Adjustment defaults
    const val DEFAULT_NORMAL_BAD_RATE_PERCENT = 5
    const val DEFAULT_HIGH_BAD_RATE_PERCENT = 10
    const val DEFAULT_MAX_PRICE_CAP_PERCENT = 50
    const val MARKET_EVAL_INTERVAL_MS = 24L * 60L * 60L * 1000L

    // Confirmed Store Lock duration per High Bad Habit event
    const val STORE_LOCK_HOURS_PER_HIGH_BAD = 6
    const val STORE_LOCK_DURATION_MS = STORE_LOCK_HOURS_PER_HIGH_BAD * 60L * 60L * 1000L

    // Default safe Habit & Penalty amounts
    const val DEFAULT_GOOD_HABIT_EXP = 12
    const val DEFAULT_GOOD_HABIT_SCORE = 10
    const val DEFAULT_NORMAL_BAD_GROWTH_DEDUCTION = 10
    const val DEFAULT_NORMAL_BAD_PENALTY_POINTS = 10
    const val DEFAULT_NORMAL_BAD_ACTIVITY_DEDUCTION = 5
    const val DEFAULT_HIGH_BAD_GROWTH_DEDUCTION = 25
    const val DEFAULT_HIGH_BAD_PENALTY_POINTS = 25
    const val DEFAULT_HIGH_BAD_ACTIVITY_DEDUCTION = 15
    const val DEFAULT_HIGH_BAD_EXP_DEDUCTION = 15
    const val DEFAULT_HIGH_BAD_BODY_DEDUCTION = 3

    // Workout validation bounds
    const val MIN_SETS = 1
    const val MAX_SETS = 10
    const val MIN_REPS = 0
    const val MAX_REPS = 100
    const val MIN_DURATION_SEC = 0
    const val MAX_DURATION_SEC = 600
    const val MIN_REST_SEC = 0
    const val MAX_REST_SEC = 300

    fun validateWorkoutConfig(
        sets: Int,
        reps: Int,
        durationSeconds: Int,
        restSeconds: Int
    ): String? = when {
        sets !in MIN_SETS..MAX_SETS -> "Sets must be between $MIN_SETS and $MAX_SETS."
        reps !in MIN_REPS..MAX_REPS -> "Reps must be between $MIN_REPS and $MAX_REPS."
        durationSeconds !in MIN_DURATION_SEC..MAX_DURATION_SEC ->
            "Duration must be between $MIN_DURATION_SEC and $MAX_DURATION_SEC seconds."
        restSeconds !in MIN_REST_SEC..MAX_REST_SEC ->
            "Rest duration must be between $MIN_REST_SEC and $MAX_REST_SEC seconds."
        reps == 0 && durationSeconds == 0 ->
            "Enter at least 1 repetition or a duration greater than 0 seconds."
        else -> null
    }

    fun formatWorkoutDetails(
        sets: Int,
        reps: Int,
        durationSeconds: Int,
        restSeconds: Int
    ): String {
        val parts = mutableListOf<String>()
        if (reps > 0 && durationSeconds > 0) {
            parts.add("$sets sets × $reps reps (${durationSeconds}s)")
        } else if (reps > 0) {
            parts.add("$sets sets × $reps reps")
        } else {
            parts.add("$sets sets × ${durationSeconds}s")
        }
        if (restSeconds > 0) {
            parts.add("${restSeconds}s rest")
        }
        return parts.joinToString(" • ")
    }

    fun computeAdjustedPrice(
        basePrice: Int,
        increasePercent: Int,
        maxCapPercent: Int = DEFAULT_MAX_PRICE_CAP_PERCENT
    ): Int {
        val safeBase = basePrice.coerceAtLeast(0)
        if (safeBase == 0) return 0
        val safeCap = maxCapPercent.coerceIn(0, 200)
        val clampedPercent = increasePercent.coerceIn(0, safeCap)
        if (clampedPercent == 0) return safeBase
        return (safeBase * (100 + clampedPercent) / 100.0).roundToInt().coerceAtLeast(safeBase)
    }

    fun computeMarketAdjustment(
        periodKey: String,
        previousIncreasePercent: Int,
        normalBadCount: Int,
        highBadCount: Int,
        normalRatePercent: Int = DEFAULT_NORMAL_BAD_RATE_PERCENT,
        highRatePercent: Int = DEFAULT_HIGH_BAD_RATE_PERCENT,
        maxCapPercent: Int = DEFAULT_MAX_PRICE_CAP_PERCENT
    ): MarketPriceAdjustmentResult {
        val safeCap = maxCapPercent.coerceIn(0, 200)
        val safeNormalRate = normalRatePercent.coerceIn(0, 50)
        val safeHighRate = highRatePercent.coerceIn(0, 50)
        val prev = previousIncreasePercent.coerceIn(0, safeCap)
        val rawDelta = (normalBadCount.coerceAtLeast(0) * safeNormalRate) +
            (highBadCount.coerceAtLeast(0) * safeHighRate)
        val target = (prev + rawDelta).coerceIn(0, safeCap)
        val appliedDelta = target - prev
        val reason = if (rawDelta == 0) {
            "No Bad Habits recorded in period $periodKey — prices held steady."
        } else if (appliedDelta == 0) {
            "Bad Habits logged ($normalBadCount Normal, $highBadCount High), already at max +$safeCap% cap."
        } else {
            "+$appliedDelta% from $normalBadCount Normal (+$safeNormalRate%) & $highBadCount High (+$safeHighRate%) Bad Habits."
        }
        return MarketPriceAdjustmentResult(
            periodKey = periodKey,
            normalBadCount = normalBadCount.coerceAtLeast(0),
            highBadCount = highBadCount.coerceAtLeast(0),
            deltaPercent = appliedDelta,
            previousPercent = prev,
            newPercent = target,
            reason = reason
        )
    }

    fun clampDeduction(available: Int, requested: Int): Pair<Int, Int> {
        val safeAvailable = available.coerceAtLeast(0)
        val safeRequested = requested.coerceAtLeast(0)
        val actual = safeRequested.coerceAtMost(safeAvailable)
        return actual to (safeAvailable - actual)
    }

    fun formatRemainingDuration(remainingMs: Long): String {
        if (remainingMs <= 0L) return "Expired"
        val totalMinutes = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }

    /**
     * Full eligible Workout Catalog across all 10 categories:
     * 5 default core exercises + 17 Store-unlockable extras + 8 free bodyweight options.
     */
    fun fullWorkoutCatalog(): List<WorkoutCatalogEntry> {
        val core = listOf(
            WorkoutCatalogEntry("push_ups", "Push-ups", WorkoutCategory.CHEST, true, false, 3, 12, 0, 45, 25, "Keep body rigid, lower chest smoothly near floor."),
            WorkoutCatalogEntry("squats", "Squats", WorkoutCategory.LEGS, true, false, 3, 15, 0, 60, 25, "Controlled depth, knees tracking over toes."),
            WorkoutCatalogEntry("leg_raises", "Leg Raises", WorkoutCategory.CORE_ABS, true, false, 3, 12, 0, 45, 25, "Core engaged, slow controlled lowering phase."),
            WorkoutCatalogEntry("mountain_climbers", "Mountain Climbers", WorkoutCategory.CARDIO, true, false, 3, 0, 30, 30, 25, "Rhythmic cadence with neutral spine."),
            WorkoutCatalogEntry("plank", "Plank", WorkoutCategory.CORE_ABS, true, false, 2, 0, 60, 45, 25, "Tight core, calm steady breathing.")
        )

        val bonusFree = listOf(
            WorkoutCatalogEntry("shoulder_taps", "Shoulder Taps", WorkoutCategory.SHOULDERS, false, false, 3, 16, 0, 30, 20, "Hold high plank, tap opposite shoulders with minimal hip sway."),
            WorkoutCatalogEntry("arm_circles", "Arm Circles", WorkoutCategory.SHOULDERS, false, false, 2, 0, 45, 20, 15, "Controlled forward and backward shoulder circles."),
            WorkoutCatalogEntry("wall_sit", "Wall Sit", WorkoutCategory.LEGS, false, false, 3, 0, 45, 45, 20, "Back flat against wall, thighs parallel to floor."),
            WorkoutCatalogEntry("jumping_jacks", "Jumping Jacks", WorkoutCategory.CARDIO, false, false, 3, 25, 0, 30, 18, "Light landings, steady rhythm and full arm sweep."),
            WorkoutCatalogEntry("high_knees", "High Knees", WorkoutCategory.CARDIO, false, false, 3, 0, 30, 30, 18, "Quick controlled cadence driving knees toward hip level."),
            WorkoutCatalogEntry("hollow_hold", "Hollow Body Hold", WorkoutCategory.CORE_ABS, false, false, 3, 0, 25, 40, 20, "Press lower back gently into floor, extend arms and legs."),
            WorkoutCatalogEntry("calf_stretch_holds", "Single-Leg Calf Balance", WorkoutCategory.CALVES, false, false, 2, 0, 30, 20, 16, "Rise smoothly on one foot, steady ankle control."),
            WorkoutCatalogEntry("shadow_boxing", "Shadow Boxing", WorkoutCategory.OTHER, false, false, 2, 0, 60, 30, 20, "Light footwork and crisp controlled punches for stamina.")
        )

        val storeExtras = RpgCatalog.shopProducts
            .filter { it.category == ShopCategory.EXTRA_EXERCISE && it.extraExerciseKey != null }
            .map { product ->
                val cat = when {
                    product.extraExerciseKey == "calf_raises" -> WorkoutCategory.CALVES
                    else -> when (product.exerciseCategory) {
                        ExerciseCategory.CHEST -> WorkoutCategory.CHEST
                        ExerciseCategory.BACK -> WorkoutCategory.BACK
                        ExerciseCategory.LEGS -> WorkoutCategory.LEGS
                        ExerciseCategory.BICEPS -> WorkoutCategory.BICEPS
                        ExerciseCategory.FOREARMS -> WorkoutCategory.FOREARMS
                        ExerciseCategory.CORE -> WorkoutCategory.CORE_ABS
                        null -> WorkoutCategory.OTHER
                    }
                }
                val isTimed = product.extraExerciseTarget?.contains("sec", ignoreCase = true) == true
                WorkoutCatalogEntry(
                    exerciseKey = product.extraExerciseKey!!,
                    name = product.name,
                    category = cat,
                    isDefaultCore = false,
                    requiresStorePurchase = true,
                    defaultSets = 3,
                    defaultReps = if (isTimed) 0 else 12,
                    defaultDurationSeconds = if (isTimed) 30 else 0,
                    defaultRestSeconds = 45,
                    expReward = product.extraExerciseExp,
                    instructions = product.extraExerciseInstructions ?: product.description
                )
            }

        return (core + bonusFree + storeExtras).distinctBy { it.exerciseKey }
    }

    fun defaultCustomWorkoutEntities(applyFromDate: String = ""): List<CustomWorkoutItemEntity> =
        fullWorkoutCatalog().filter { it.isDefaultCore }.mapIndexed { idx, entry ->
            CustomWorkoutItemEntity(
                exerciseKey = entry.exerciseKey,
                name = entry.name,
                category = entry.category.code,
                isExtra = false,
                sets = entry.defaultSets,
                reps = entry.defaultReps,
                durationSeconds = entry.defaultDurationSeconds,
                restSeconds = entry.defaultRestSeconds,
                expReward = entry.expReward,
                instructions = entry.instructions,
                isActive = true,
                sortOrder = idx + 1,
                applyFromDate = applyFromDate
            )
        }

    fun defaultSeedHabits(nowMs: Long = System.currentTimeMillis()): List<HabitEntity> = listOf(
        HabitEntity("habit_good_reading", "Focused Reading", "Read 15+ minutes of books or educational material.", HabitType.GOOD.code, 10, 12, 0, false, nowMs),
        HabitEntity("habit_good_study", "Study / Skill Practice", "Complete a planned study or skill-building block.", HabitType.GOOD.code, 12, 15, 0, false, nowMs + 1),
        HabitEntity("habit_good_tidy", "Organized Workspace", "Keep your room or desk tidy before resting.", HabitType.GOOD.code, 8, 10, 0, false, nowMs + 2),
        HabitEntity("habit_good_schedule", "Follow Daily Schedule", "Stay aligned with your planned daily priorities.", HabitType.GOOD.code, 10, 12, 0, false, nowMs + 3),
        HabitEntity("habit_bad_procrastination", "Unnecessary Procrastination", "Delaying planned responsibilities without a valid reason.", HabitType.BAD_NORMAL.code, DEFAULT_NORMAL_BAD_GROWTH_DEDUCTION, 0, DEFAULT_NORMAL_BAD_PENALTY_POINTS, false, nowMs + 4),
        HabitEntity("habit_bad_distraction", "Unplanned Distractions", "Excessive scrolling or drifting away from focus blocks.", HabitType.BAD_NORMAL.code, DEFAULT_NORMAL_BAD_GROWTH_DEDUCTION, 0, DEFAULT_NORMAL_BAD_PENALTY_POINTS, false, nowMs + 5),
        HabitEntity("habit_bad_skip_resp", "Major Responsibility Skipped", "Ignoring an important commitment or core discipline rule.", HabitType.BAD_HIGH.code, DEFAULT_HIGH_BAD_GROWTH_DEDUCTION, 0, DEFAULT_HIGH_BAD_PENALTY_POINTS, false, nowMs + 6)
    )
}
