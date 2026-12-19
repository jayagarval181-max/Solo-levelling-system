package com.example.data

import androidx.room.withTransaction
import com.example.data.local.AdvancedPenaltyEntity
import com.example.data.local.BodyProgressEventEntity
import com.example.data.local.CustomWorkoutItemEntity
import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitOccurrenceEntity
import com.example.data.local.MarketPriceHistoryEntity
import com.example.data.local.MarketPriceStateEntity
import com.example.data.local.OverallProgressEventEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SystemDatabase
import com.example.data.local.WorkoutRegionMappingEntity
import com.example.domain.AdvancedPenaltyCategory
import com.example.domain.AdvancedPenaltyStatus
import com.example.domain.BodyProgressCalculations
import com.example.domain.BodyRegion
import com.example.domain.HabitType
import com.example.domain.OverallProgressCategory
import com.example.domain.Phase2Rules
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class HabitActionResult(
    val message: String,
    val penaltiesCreated: List<AdvancedPenaltyEntity> = emptyList(),
    val storeLockedUntilMs: Long = 0L,
    val isProtected: Boolean = false
)

data class Phase2EvalResult(
    val marketAdjustment: MarketPriceHistoryEntity? = null,
    val expiredLockCount: Int = 0,
    val appliedPendingWorkout: Boolean = false
)

class Phase2Engine(private val db: SystemDatabase) {

    private val customWorkoutDao = db.customWorkoutDao()
    private val dailyExerciseDao = db.dailyExerciseDao()
    private val unlockedDao = db.unlockedExtraExerciseDao()
    private val habitDao = db.habitDao()
    private val occurrenceDao = db.habitOccurrenceDao()
    private val marketStateDao = db.marketPriceStateDao()
    private val marketHistoryDao = db.marketPriceHistoryDao()
    private val advancedPenaltyDao = db.advancedPenaltyDao()
    private val logDao = db.dailyLogDao()
    private val profileDao = db.playerProfileDao()
    private val overallDao = db.overallProgressEventDao()
    private val bodyStateDao = db.bodyPartStateDao()
    private val bodyEventDao = db.bodyProgressEventDao()
    private val mappingDao = db.workoutRegionMappingDao()

    fun observeCustomWorkouts(): Flow<List<CustomWorkoutItemEntity>> = customWorkoutDao.observeAll()
    fun observeHabits(): Flow<List<HabitEntity>> = habitDao.observeActiveHabits()
    fun observeHabitOccurrences(): Flow<List<HabitOccurrenceEntity>> = occurrenceDao.observeRecent()
    fun observeMarketPriceState(): Flow<MarketPriceStateEntity> =
        marketStateDao.observeState().map { it ?: MarketPriceStateEntity() }
    fun observeMarketPriceHistory(): Flow<List<MarketPriceHistoryEntity>> = marketHistoryDao.observeHistory()
    fun observeAdvancedPenalties(): Flow<List<AdvancedPenaltyEntity>> = advancedPenaltyDao.observeAll()

    suspend fun getMarketStateOnce(): MarketPriceStateEntity =
        marketStateDao.getStateOnce() ?: MarketPriceStateEntity()

    suspend fun ensureSeededAndEvaluate(nowMs: Long = System.currentTimeMillis()): Phase2EvalResult {
        val today = DateUtils.todayKey(nowMs)
        var appliedPendingWorkout = false

        // 1. Seed default custom workout if empty
        val existingCustom = customWorkoutDao.getAllOnce()
        if (existingCustom.isEmpty()) {
            customWorkoutDao.upsertAll(Phase2Rules.defaultCustomWorkoutEntities(applyFromDate = today))
        } else {
            // Apply any custom workout scheduled for today or earlier
            val pendingToday = existingCustom.any { it.applyFromDate.isNotBlank() && it.applyFromDate <= today }
            if (pendingToday) {
                val todayLog = logDao.getLogForDateOnce(today)
                if (todayLog?.isSubmitted != true) {
                    reconcileDailyExercisesWithCustom(today, existingCustom, nowMs)
                    val updated = existingCustom.map {
                        if (it.applyFromDate.isNotBlank() && it.applyFromDate <= today) {
                            it.copy(applyFromDate = "")
                        } else {
                            it
                        }
                    }
                    customWorkoutDao.upsertAll(updated)
                    appliedPendingWorkout = true
                }
            }
        }

        // 2. Seed default Good & Bad habits if empty
        if (habitDao.getAllOnce().isEmpty()) {
            habitDao.insertAllIgnore(Phase2Rules.defaultSeedHabits(nowMs))
        }

        // 3. Seed singleton MarketPriceState if absent
        var marketState = marketStateDao.getStateOnce()
        if (marketState == null) {
            marketState = MarketPriceStateEntity(
                normalBadHabitRatePercent = Phase2Rules.DEFAULT_NORMAL_BAD_RATE_PERCENT,
                highBadHabitRatePercent = Phase2Rules.DEFAULT_HIGH_BAD_RATE_PERCENT,
                maxCapPercent = Phase2Rules.DEFAULT_MAX_PRICE_CAP_PERCENT,
                currentIncreasePercent = 0,
                lastEvaluationPeriodKey = today,
                lastEvaluatedEpochMs = nowMs,
                lastReason = "Market baseline initialized."
            )
            marketStateDao.upsert(marketState)
        }

        // 4. Auto-expire elapsed Store Locks & clear lock timestamp
        val expiredCount = expireElapsedStoreLocks(nowMs)

        // 5. Evaluate 24-hour Market Price Adjustment (idempotent per periodKey)
        val newHistory = evaluateMarketPricesIfDue(nowMs)

        return Phase2EvalResult(
            marketAdjustment = newHistory,
            expiredLockCount = expiredCount,
            appliedPendingWorkout = appliedPendingWorkout
        )
    }

    suspend fun expireElapsedStoreLocks(nowMs: Long = System.currentTimeMillis()): Int {
        var expiredCount = 0
        val activePenalties = advancedPenaltyDao.getActiveOnce()
        for (penalty in activePenalties) {
            if (penalty.category == AdvancedPenaltyCategory.STORE_LOCK.code &&
                penalty.expiresAtEpochMs > 0L &&
                nowMs >= penalty.expiresAtEpochMs
            ) {
                advancedPenaltyDao.upsert(
                    penalty.copy(
                        status = AdvancedPenaltyStatus.EXPIRED.code,
                        resolvedAtEpochMs = nowMs
                    )
                )
                expiredCount++
            }
        }
        val state = marketStateDao.getStateOnce()
        if (state != null && state.storeLockUntilEpochMs > 0L && nowMs >= state.storeLockUntilEpochMs) {
            marketStateDao.upsert(
                state.copy(
                    storeLockUntilEpochMs = 0L,
                    storeLockReason = ""
                )
            )
        }
        return expiredCount
    }

    private suspend fun evaluateMarketPricesIfDue(nowMs: Long): MarketPriceHistoryEntity? {
        val state = marketStateDao.getStateOnce() ?: return null
        val periodKey = DateUtils.todayKey(nowMs)

        if (state.lastEvaluatedEpochMs <= 0L) {
            marketStateDao.upsert(
                state.copy(
                    lastEvaluationPeriodKey = periodKey,
                    lastEvaluatedEpochMs = nowMs
                )
            )
            return null
        }

        val elapsedMs = nowMs - state.lastEvaluatedEpochMs
        if (elapsedMs < Phase2Rules.MARKET_EVAL_INTERVAL_MS) return null
        if (marketHistoryDao.getByPeriodOnce(periodKey) != null) return null

        val windowOccurrences = occurrenceDao.getBetweenOnce(state.lastEvaluatedEpochMs, nowMs)
        val normalCount = windowOccurrences.count { it.habitType == HabitType.BAD_NORMAL.code }
        val highCount = windowOccurrences.count { it.habitType == HabitType.BAD_HIGH.code }

        val calc = Phase2Rules.computeMarketAdjustment(
            periodKey = periodKey,
            previousIncreasePercent = state.currentIncreasePercent,
            normalBadCount = normalCount,
            highBadCount = highCount,
            normalRatePercent = state.normalBadHabitRatePercent,
            highRatePercent = state.highBadHabitRatePercent,
            maxCapPercent = state.maxCapPercent
        )

        val historyRow = MarketPriceHistoryEntity(
            periodKey = periodKey,
            normalBadCount = calc.normalBadCount,
            highBadCount = calc.highBadCount,
            previousPercent = calc.previousPercent,
            newPercent = calc.newPercent,
            deltaPercent = calc.deltaPercent,
            reason = calc.reason,
            evaluatedAtEpochMs = nowMs
        )
        val inserted = marketHistoryDao.insertIgnore(historyRow)
        if (inserted <= 0L) return null

        marketStateDao.upsert(
            state.copy(
                currentIncreasePercent = calc.newPercent,
                lastEvaluationPeriodKey = periodKey,
                lastEvaluatedEpochMs = nowMs,
                lastReason = calc.reason
            )
        )
        return historyRow
    }

    // --- 1. Workout Customization ---

    suspend fun saveCustomWorkout(
        selectedItems: List<CustomWorkoutItemEntity>,
        applyToday: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> {
        val deduped = selectedItems.distinctBy { it.exerciseKey }
        if (deduped.isEmpty()) {
            return Result.failure(IllegalArgumentException("Select at least one exercise for your workout."))
        }

        val unlockedKeys = unlockedDao.getUnlockedOnce().map { it.exerciseKey }.toSet()
        val catalogByKey = Phase2Rules.fullWorkoutCatalog().associateBy { it.exerciseKey }

        for (item in deduped) {
            val catalogEntry = catalogByKey[item.exerciseKey]
            if (catalogEntry != null && catalogEntry.requiresStorePurchase && item.exerciseKey !in unlockedKeys) {
                return Result.failure(IllegalStateException("${item.name} must be unlocked in the Store first."))
            }
            val validationError = Phase2Rules.validateWorkoutConfig(
                sets = item.sets,
                reps = item.reps,
                durationSeconds = item.durationSeconds,
                restSeconds = item.restSeconds
            )
            if (validationError != null) {
                return Result.failure(IllegalArgumentException("${item.name}: $validationError"))
            }
        }

        val today = DateUtils.todayKey(nowMs)
        val tomorrow = DateUtils.tomorrowKey(nowMs)
        val todayLog = logDao.getLogForDateOnce(today)
        val canApplyToday = applyToday && todayLog?.isSubmitted != true
        val effectiveDate = if (canApplyToday) "" else tomorrow

        val normalized = deduped.mapIndexed { idx, item ->
            item.copy(
                isActive = true,
                sortOrder = idx + 1,
                applyFromDate = effectiveDate
            )
        }

        db.withTransaction {
            customWorkoutDao.clearAll()
            customWorkoutDao.upsertAll(normalized)
            if (canApplyToday) {
                reconcileDailyExercisesWithCustom(today, normalized, nowMs)
            }
        }

        return Result.success(
            when {
                canApplyToday -> "Custom workout saved and applied to today's Daily Mission (${normalized.size} exercises)."
                applyToday && todayLog?.isSubmitted == true ->
                    "Today's report is already submitted. Custom workout scheduled for tomorrow (${normalized.size} exercises)."
                else -> "Custom workout saved and scheduled to start tomorrow (${normalized.size} exercises)."
            }
        )
    }

    suspend fun resetCustomWorkoutToDefault(
        applyToday: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> {
        val today = DateUtils.todayKey(nowMs)
        val defaults = Phase2Rules.defaultCustomWorkoutEntities(
            applyFromDate = if (applyToday) "" else DateUtils.tomorrowKey(nowMs)
        )
        return saveCustomWorkout(defaults, applyToday = applyToday, nowMs = nowMs).map {
            if (applyToday) {
                "Workout reset to the 5 default exercises for today. Unlocked Store exercises remain safely owned."
            } else {
                "Workout reset to the 5 default exercises starting tomorrow. Unlocked Store exercises remain safely owned."
            }
        }
    }

    private suspend fun reconcileDailyExercisesWithCustom(
        dateKey: String,
        customItems: List<CustomWorkoutItemEntity>,
        nowMs: Long
    ) {
        val activeItems = customItems.filter { it.isActive }.distinctBy { it.exerciseKey }
        val existingToday = dailyExerciseDao.getExercisesForDateOnce(dateKey)
        val existingByKey = existingToday.associateBy { it.exerciseKey }
        val desiredKeys = activeItems.map { it.exerciseKey }.toSet()

        // Remove unselected exercises ONLY if they have NOT already been completed today
        for (existing in existingToday) {
            if (existing.exerciseKey !in desiredKeys && !existing.isCompleted) {
                dailyExerciseDao.deleteById(existing.id)
            }
        }

        // Upsert selected exercises while preserving completion status and ensuring Body Progress mapping exists
        activeItems.forEachIndexed { idx, item ->
            val details = buildString {
                append(
                    Phase2Rules.formatWorkoutDetails(
                        sets = item.sets,
                        reps = item.reps,
                        durationSeconds = item.durationSeconds,
                        restSeconds = item.restSeconds
                    )
                )
                if (item.instructions.isNotBlank()) {
                    append(" • ")
                    append(item.instructions)
                }
            }
            val existing = existingByKey[item.exerciseKey]
            if (existing != null) {
                dailyExerciseDao.upsert(
                    existing.copy(
                        name = item.name,
                        details = details,
                        expReward = item.expReward,
                        sortOrder = idx + 1
                    )
                )
            } else {
                val idPrefix = if (item.isExtra) "${dateKey}_extra_" else "${dateKey}_"
                dailyExerciseDao.upsert(
                    DailyExerciseEntity(
                        id = "$idPrefix${item.exerciseKey}",
                        date = dateKey,
                        exerciseKey = item.exerciseKey,
                        name = item.name,
                        details = details,
                        isCompleted = false,
                        isExtra = item.isExtra,
                        expReward = item.expReward,
                        sortOrder = idx + 1
                    )
                )
            }

            if (mappingDao.getByKeyOnce(item.exerciseKey) == null) {
                val mappedRegions = BodyProgressCalculations.defaultRegionsForExercise(
                    exerciseKey = item.exerciseKey,
                    exerciseName = item.name,
                    categoryHint = item.category
                )
                mappingDao.upsert(
                    WorkoutRegionMappingEntity(
                        exerciseKey = item.exerciseKey,
                        exerciseName = item.name,
                        isExtra = item.isExtra,
                        mappedRegionsCsv = BodyProgressCalculations.encodeRegions(mappedRegions),
                        updatedAtEpochMs = nowMs
                    )
                )
            }
        }
    }

    // --- 2. Good Habits & Bad Habits ---

    suspend fun saveHabit(
        habitId: String?,
        title: String,
        description: String,
        type: HabitType,
        scoreImpact: Int,
        expReward: Int,
        penaltyPoints: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Result<HabitEntity> {
        val cleanTitle = title.trim().take(50)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Habit title cannot be empty."))
        }
        val safeScore = scoreImpact.coerceIn(1, 100)
        val safeExp = if (type == HabitType.GOOD) expReward.coerceIn(0, 100) else 0
        val safePenalty = if (type == HabitType.GOOD) 0 else penaltyPoints.coerceIn(1, 100)
        val id = habitId?.takeIf { it.isNotBlank() } ?: "habit_${UUID.randomUUID().toString().take(8)}"

        val entity = HabitEntity(
            habitId = id,
            title = cleanTitle,
            description = description.trim().take(160),
            type = type.code,
            scoreImpact = safeScore,
            expReward = safeExp,
            penaltyPoints = safePenalty,
            isArchived = false,
            createdAtEpochMs = nowMs
        )
        habitDao.upsert(entity)
        return Result.success(entity)
    }

    suspend fun archiveHabit(habitId: String): Result<String> {
        val existing = habitDao.getByIdOnce(habitId)
            ?: return Result.failure(IllegalStateException("Habit not found."))
        habitDao.upsert(existing.copy(isArchived = true))
        return Result.success("${existing.title} removed from active list (history preserved).")
    }

    suspend fun completeGoodHabit(
        habitId: String,
        note: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): Result<HabitActionResult> {
        val habit = habitDao.getByIdOnce(habitId)
            ?: return Result.failure(IllegalStateException("Habit not found."))
        if (habit.type != HabitType.GOOD.code) {
            return Result.failure(IllegalArgumentException("Only Good Habits can be marked as completed."))
        }

        val today = DateUtils.todayKey(nowMs)
        val occurrenceId = "good_${habitId}_$today"
        if (occurrenceDao.getByIdOnce(occurrenceId) != null) {
            return Result.failure(IllegalStateException("${habit.title} is already completed today."))
        }

        var message = ""
        db.withTransaction {
            val inserted = occurrenceDao.insertIgnore(
                HabitOccurrenceEntity(
                    occurrenceId = occurrenceId,
                    habitId = habit.habitId,
                    habitTitle = habit.title,
                    habitType = HabitType.GOOD.code,
                    date = today,
                    note = note.trim().take(140),
                    scoreDelta = habit.scoreImpact,
                    expDelta = habit.expReward,
                    penaltyPoints = 0,
                    appliedPenaltyId = "",
                    timestampEpochMs = nowMs
                )
            )
            if (inserted <= 0L) return@withTransaction

            // Sync Overall Progress points (non-duplicate deterministic ID)
            overallDao.insertIgnore(
                OverallProgressEventEntity(
                    eventId = "ovr_$occurrenceId",
                    date = today,
                    category = OverallProgressCategory.HABITS.code,
                    points = habit.scoreImpact,
                    title = "Good Habit: ${habit.title}",
                    description = "Completed daily good habit (+${habit.scoreImpact} Growth, +${habit.expReward} EXP).",
                    timestampEpochMs = nowMs
                )
            )

            // Sync Daily Mission habit status
            syncDailyLogHabitStatus(today)
            message = "Completed ${habit.title}! +${habit.scoreImpact} Growth Score & +${habit.expReward} EXP."
        }

        if (message.isEmpty()) {
            return Result.failure(IllegalStateException("${habit.title} was already completed today."))
        }
        return Result.success(HabitActionResult(message = message))
    }

    suspend fun recordBadHabit(
        habitId: String,
        note: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): Result<HabitActionResult> {
        val habit = habitDao.getByIdOnce(habitId)
            ?: return Result.failure(IllegalStateException("Habit not found."))
        val habitType = HabitType.fromCode(habit.type)
        if (habitType == HabitType.GOOD) {
            return Result.failure(IllegalArgumentException("Use Complete for Good Habits."))
        }

        val today = DateUtils.todayKey(nowMs)
        val todayLog = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        val isProtected = todayLog.isRecoveryDay || todayLog.isPenaltyProtected
        val txKey = "bad_${habit.habitId}_${nowMs}_${UUID.randomUUID().toString().take(6)}"
        val penalties = mutableListOf<AdvancedPenaltyEntity>()
        var lockUntilMs = 0L

        db.withTransaction {
            val protectionLabel = when {
                todayLog.isRecoveryDay -> "Recovery Day active"
                todayLog.isPenaltyProtected -> "One Day No Penalty active"
                else -> ""
            }

            if (isProtected) {
                val protectedPenalty = AdvancedPenaltyEntity(
                    penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                    sourceEventKey = "${txKey}_protected",
                    title = "${habit.title} (Protected)",
                    category = if (habitType == HabitType.BAD_HIGH) {
                        AdvancedPenaltyCategory.STORE_LOCK.code
                    } else {
                        AdvancedPenaltyCategory.GROWTH_SCORE.code
                    },
                    triggerType = habitType.code,
                    triggerSummary = "Recorded ${habitType.label}: ${habit.title}",
                    reason = "Bad Habit occurrence logged, shielded by $protectionLabel.",
                    appliedDate = today,
                    durationMinutes = 0,
                    expiresAtEpochMs = 0L,
                    affectedSystem = "Protection Shield",
                    deductionAmount = 0,
                    beforeValue = 0,
                    afterValue = 0,
                    status = AdvancedPenaltyStatus.PROTECTED.code,
                    createdAtEpochMs = nowMs,
                    resolvedAtEpochMs = nowMs
                )
                advancedPenaltyDao.insertIgnore(protectedPenalty)
                penalties.add(protectedPenalty)
            } else {
                // Growth Score deduction (both Normal and High)
                val currentGrowth = overallDao.getTotalPointsOnce().coerceAtLeast(0)
                val requestedGrowth = habit.scoreImpact.coerceAtLeast(1)
                val (actualGrowthDed, afterGrowth) = Phase2Rules.clampDeduction(currentGrowth, requestedGrowth)
                if (actualGrowthDed > 0) {
                    overallDao.insertIgnore(
                        OverallProgressEventEntity(
                            eventId = "ovr_$txKey",
                            date = today,
                            category = OverallProgressCategory.HABITS.code,
                            points = -actualGrowthDed,
                            title = "${habitType.label}: ${habit.title}",
                            description = "Deducted -$actualGrowthDed Growth Score.",
                            timestampEpochMs = nowMs
                        )
                    )
                }
                val growthPenalty = AdvancedPenaltyEntity(
                    penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                    sourceEventKey = "${txKey}_growth",
                    title = "Growth Penalty: ${habit.title}",
                    category = AdvancedPenaltyCategory.GROWTH_SCORE.code,
                    triggerType = habitType.code,
                    triggerSummary = "Recorded ${habitType.label}: ${habit.title}",
                    reason = "Growth Score reduction from recorded ${habitType.label.lowercase()}.",
                    appliedDate = today,
                    durationMinutes = 0,
                    expiresAtEpochMs = 0L,
                    affectedSystem = "Overall Growth Score",
                    deductionAmount = actualGrowthDed,
                    beforeValue = currentGrowth,
                    afterValue = afterGrowth,
                    status = AdvancedPenaltyStatus.ACTIVE.code,
                    createdAtEpochMs = nowMs
                )
                advancedPenaltyDao.insertIgnore(growthPenalty)
                penalties.add(growthPenalty)

                // Activity Score penalty entry
                val activityDeduction = if (habitType == HabitType.BAD_HIGH) {
                    Phase2Rules.DEFAULT_HIGH_BAD_ACTIVITY_DEDUCTION
                } else {
                    Phase2Rules.DEFAULT_NORMAL_BAD_ACTIVITY_DEDUCTION
                }
                val activityPenalty = AdvancedPenaltyEntity(
                    penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                    sourceEventKey = "${txKey}_activity",
                    title = "Activity Penalty: ${habit.title}",
                    category = AdvancedPenaltyCategory.ACTIVITY.code,
                    triggerType = habitType.code,
                    triggerSummary = "Recorded ${habitType.label}: ${habit.title}",
                    reason = "Discipline streak & daily activity impact from ${habitType.label.lowercase()}.",
                    appliedDate = today,
                    durationMinutes = 0,
                    expiresAtEpochMs = 0L,
                    affectedSystem = "Activity History",
                    deductionAmount = activityDeduction,
                    beforeValue = 100,
                    afterValue = (100 - activityDeduction).coerceAtLeast(0),
                    status = AdvancedPenaltyStatus.ACTIVE.code,
                    createdAtEpochMs = nowMs
                )
                advancedPenaltyDao.insertIgnore(activityPenalty)
                penalties.add(activityPenalty)

                // High Bad Habit: 6h Store Lock + Level Progress EXP clamp + Body Progress deduction
                if (habitType == HabitType.BAD_HIGH) {
                    val mState = marketStateDao.getStateOnce() ?: MarketPriceStateEntity()
                    val baseLockStart = maxOf(nowMs, mState.storeLockUntilEpochMs)
                    lockUntilMs = baseLockStart + Phase2Rules.STORE_LOCK_DURATION_MS
                    val totalDurationMins = ((lockUntilMs - nowMs) / 60_000L).toInt().coerceAtLeast(1)

                    marketStateDao.upsert(
                        mState.copy(
                            storeLockUntilEpochMs = lockUntilMs,
                            storeLockReason = "High Bad Habit: ${habit.title}"
                        )
                    )
                    val storeLockPenalty = AdvancedPenaltyEntity(
                        penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                        sourceEventKey = "${txKey}_store_lock",
                        title = "Store Lock (${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h)",
                        category = AdvancedPenaltyCategory.STORE_LOCK.code,
                        triggerType = habitType.code,
                        triggerSummary = "High Bad Habit: ${habit.title}",
                        reason = "Purchasing temporarily locked for ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD} hours. Browsing and Details remain open.",
                        appliedDate = today,
                        durationMinutes = totalDurationMins,
                        expiresAtEpochMs = lockUntilMs,
                        affectedSystem = "Store Purchases",
                        deductionAmount = Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD,
                        beforeValue = 0,
                        afterValue = totalDurationMins,
                        status = AdvancedPenaltyStatus.ACTIVE.code,
                        createdAtEpochMs = nowMs
                    )
                    advancedPenaltyDao.insertIgnore(storeLockPenalty)
                    penalties.add(storeLockPenalty)

                    // Level Progress EXP penalty (clamped to currentExp; never demotes player level!)
                    val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                    val (actualExpDed, afterExp) = Phase2Rules.clampDeduction(
                        profile.currentExp,
                        Phase2Rules.DEFAULT_HIGH_BAD_EXP_DEDUCTION
                    )
                    if (actualExpDed > 0) {
                        profileDao.upsertProfile(profile.copy(currentExp = afterExp))
                    }
                    val expPenalty = AdvancedPenaltyEntity(
                        penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                        sourceEventKey = "${txKey}_exp",
                        title = "EXP Progress Penalty",
                        category = AdvancedPenaltyCategory.LEVEL_PROGRESS.code,
                        triggerType = habitType.code,
                        triggerSummary = "High Bad Habit: ${habit.title}",
                        reason = "Current level EXP deducted safely without lowering your Hunter Level.",
                        appliedDate = today,
                        durationMinutes = 0,
                        expiresAtEpochMs = 0L,
                        affectedSystem = "Level Progress (Lv.${profile.level})",
                        deductionAmount = actualExpDed,
                        beforeValue = profile.currentExp,
                        afterValue = afterExp,
                        status = AdvancedPenaltyStatus.ACTIVE.code,
                        createdAtEpochMs = nowMs
                    )
                    advancedPenaltyDao.insertIgnore(expPenalty)
                    penalties.add(expPenalty)

                    // Body Progress deduction (Core/Abs region clamped 0..100 + logged event)
                    val targetRegion = BodyRegion.CORE_ABS
                    val bodyState = bodyStateDao.getByRegionOnce(targetRegion.code)
                    if (bodyState != null) {
                        val beforeBody = bodyState.currentScore
                        val (actualBodyDed, afterBody) = Phase2Rules.clampDeduction(
                            beforeBody,
                            Phase2Rules.DEFAULT_HIGH_BAD_BODY_DEDUCTION
                        )
                        if (actualBodyDed > 0) {
                            bodyStateDao.upsert(
                                bodyState.copy(
                                    previousScore = beforeBody,
                                    currentScore = afterBody,
                                    lastScoreDelta = -actualBodyDed,
                                    hasHistory = true,
                                    lastUpdatedDate = today,
                                    lastProtectionNote = "High Bad Habit Penalty"
                                )
                            )
                            bodyEventDao.insertIgnore(
                                BodyProgressEventEntity(
                                    eventId = "bp_$txKey",
                                    date = today,
                                    regionCode = targetRegion.code,
                                    exerciseKey = "bad_habit_penalty",
                                    exerciseName = habit.title,
                                    scoreDelta = -actualBodyDed,
                                    expEarned = 0,
                                    isMissed = true,
                                    protectionNote = "",
                                    reason = "High Bad Habit Penalty (-$actualBodyDed)",
                                    timestampEpochMs = nowMs
                                )
                            )
                        }
                        val bodyPenalty = AdvancedPenaltyEntity(
                            penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                            sourceEventKey = "${txKey}_body",
                            title = "Body Progress Penalty",
                            category = AdvancedPenaltyCategory.BODY_PROGRESS.code,
                            triggerType = habitType.code,
                            triggerSummary = "High Bad Habit: ${habit.title}",
                            reason = "Discipline impact applied to ${targetRegion.displayName} score (safe floor 0).",
                            appliedDate = today,
                            durationMinutes = 0,
                            expiresAtEpochMs = 0L,
                            affectedSystem = "Body Progress (${targetRegion.displayName})",
                            deductionAmount = actualBodyDed,
                            beforeValue = beforeBody,
                            afterValue = afterBody,
                            status = AdvancedPenaltyStatus.ACTIVE.code,
                            createdAtEpochMs = nowMs
                        )
                        advancedPenaltyDao.insertIgnore(bodyPenalty)
                        penalties.add(bodyPenalty)
                    }
                }
            }

            // Record occurrence linked to primary penalty
            occurrenceDao.insertIgnore(
                HabitOccurrenceEntity(
                    occurrenceId = txKey,
                    habitId = habit.habitId,
                    habitTitle = habit.title,
                    habitType = habitType.code,
                    date = today,
                    note = note.trim().take(140),
                    scoreDelta = if (isProtected) 0 else -habit.scoreImpact,
                    expDelta = if (!isProtected && habitType == HabitType.BAD_HIGH) -Phase2Rules.DEFAULT_HIGH_BAD_EXP_DEDUCTION else 0,
                    penaltyPoints = if (isProtected) 0 else habit.penaltyPoints,
                    appliedPenaltyId = penalties.firstOrNull()?.penaltyId ?: "",
                    timestampEpochMs = nowMs
                )
            )

            syncDailyLogHabitStatus(today)
        }

        val summaryMessage = when {
            isProtected -> "${habit.title} logged — shielded by active protection! No penalties deducted."
            habitType == HabitType.BAD_HIGH ->
                "${habit.title} logged. Store locked for ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h and penalties applied."
            else -> "${habit.title} logged. Growth Score & Activity penalties recorded."
        }
        return Result.success(
            HabitActionResult(
                message = summaryMessage,
                penaltiesCreated = penalties,
                storeLockedUntilMs = lockUntilMs,
                isProtected = isProtected
            )
        )
    }

    suspend fun logDailyMissionPenaltyMirror(
        dateKey: String,
        title: String,
        reason: String,
        isProtected: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val sourceKey = "daily_miss_$dateKey"
        if (advancedPenaltyDao.getBySourceEventKeyOnce(sourceKey) != null) return
        val status = if (isProtected) {
            AdvancedPenaltyStatus.PROTECTED.code
        } else {
            AdvancedPenaltyStatus.ACTIVE.code
        }
        advancedPenaltyDao.insertIgnore(
            AdvancedPenaltyEntity(
                penaltyId = "ap_${UUID.randomUUID().toString().take(8)}",
                sourceEventKey = sourceKey,
                title = title,
                category = AdvancedPenaltyCategory.ACTIVITY.code,
                triggerType = "DAILY_MISSION",
                triggerSummary = "Daily Mission report for $dateKey",
                reason = reason,
                appliedDate = dateKey,
                durationMinutes = 0,
                expiresAtEpochMs = 0L,
                affectedSystem = "Daily Mission & Activity",
                deductionAmount = if (isProtected) 0 else 1,
                beforeValue = 0,
                afterValue = 0,
                status = status,
                createdAtEpochMs = nowMs,
                resolvedAtEpochMs = if (isProtected) nowMs else 0L
            )
        )
    }

    suspend fun completeAdvancedPenalty(
        penaltyId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> {
        val penalty = advancedPenaltyDao.getByIdOnce(penaltyId)
            ?: return Result.failure(IllegalStateException("Penalty record not found."))
        if (penalty.category == AdvancedPenaltyCategory.STORE_LOCK.code) {
            return Result.failure(IllegalStateException("Store Lock penalties expire automatically when the countdown ends."))
        }
        if (penalty.status != AdvancedPenaltyStatus.ACTIVE.code) {
            return Result.failure(IllegalStateException("Penalty is already resolved."))
        }
        advancedPenaltyDao.upsert(
            penalty.copy(
                status = AdvancedPenaltyStatus.COMPLETED.code,
                resolvedAtEpochMs = nowMs
            )
        )
        return Result.success("Acknowledged and completed: ${penalty.title}.")
    }

    suspend fun updateMarketRules(
        normalRatePercent: Int,
        highRatePercent: Int,
        maxCapPercent: Int
    ): Result<String> {
        val safeNormal = normalRatePercent.coerceIn(0, 50)
        val safeHigh = highRatePercent.coerceIn(0, 50)
        val safeCap = maxCapPercent.coerceIn(0, 200)
        val state = marketStateDao.getStateOnce() ?: MarketPriceStateEntity()
        marketStateDao.upsert(
            state.copy(
                normalBadHabitRatePercent = safeNormal,
                highBadHabitRatePercent = safeHigh,
                maxCapPercent = safeCap,
                currentIncreasePercent = state.currentIncreasePercent.coerceAtMost(safeCap)
            )
        )
        return Result.success("Market rules updated: +$safeNormal% Normal / +$safeHigh% High, max +$safeCap% cap.")
    }

    private suspend fun syncDailyLogHabitStatus(dateKey: String) {
        val occurrences = occurrenceDao.getForDateOnce(dateKey)
        if (occurrences.isEmpty()) return
        val hasGood = occurrences.any { it.habitType == HabitType.GOOD.code }
        val hasBad = occurrences.any { it.habitType != HabitType.GOOD.code }
        val derivedStatus = when {
            hasGood && !hasBad -> "COMPLETED"
            hasGood && hasBad -> "MIXED"
            hasBad -> "MISSED"
            else -> "UNRECORDED"
        }
        val existing = logDao.getLogForDateOnce(dateKey) ?: DailyLogEntity(date = dateKey)
        val summaryNote = occurrences.take(3).joinToString(", ") { it.habitTitle }
        logDao.upsert(
            existing.copy(
                habitStatus = derivedStatus,
                habitNote = if (existing.habitNote.isBlank()) summaryNote else existing.habitNote
            )
        )
    }
}
