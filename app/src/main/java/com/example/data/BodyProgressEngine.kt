package com.example.data

import com.example.data.local.ActiveMissionEntity
import com.example.data.local.BodyDailySnapshotEntity
import com.example.data.local.BodyMilestoneEntity
import com.example.data.local.BodyPartStateEntity
import com.example.data.local.BodyProgressEventEntity
import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.OverallProgressEventEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RewardHistoryEntity
import com.example.data.local.SystemDatabase
import com.example.data.local.WorkoutRegionMappingEntity
import com.example.domain.BodyProgressCalculations
import com.example.domain.BodyRegion
import com.example.domain.OverallProgressCategory
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class BodyProgressEngine(private val db: SystemDatabase) {

    private val bodyStateDao = db.bodyPartStateDao()
    private val mappingDao = db.workoutRegionMappingDao()
    private val bodyEventDao = db.bodyProgressEventDao()
    private val snapshotDao = db.bodyDailySnapshotDao()
    private val overallDao = db.overallProgressEventDao()
    private val milestoneDao = db.bodyMilestoneDao()
    private val profileDao = db.playerProfileDao()
    private val inventoryDao = db.inventoryDao()
    private val rewardDao = db.rewardHistoryDao()
    private val unlockedDao = db.unlockedExtraExerciseDao()
    private val logDao = db.dailyLogDao()

    fun observeBodyPartStates(): Flow<List<BodyPartStateEntity>> = bodyStateDao.observeAllStates()
    fun observeMappings(): Flow<List<WorkoutRegionMappingEntity>> = mappingDao.observeAllMappings()
    fun observeRecentBodyEvents(): Flow<List<BodyProgressEventEntity>> = bodyEventDao.observeRecentEvents()
    fun observe30DaySnapshots(): Flow<List<BodyDailySnapshotEntity>> = snapshotDao.observeRecent30Days()
    fun observeOverallEvents(): Flow<List<OverallProgressEventEntity>> = overallDao.observeAllEvents()
    fun observeMilestones(): Flow<List<BodyMilestoneEntity>> = milestoneDao.observeAllMilestones()

    suspend fun ensureSeededAndPruned(
        today: String,
        todayExercises: List<DailyExerciseEntity>,
        todayLog: DailyLogEntity?,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        // 1. Seed all 8 body part rows once
        val stateSeeds = BodyRegion.ordered.map { region ->
            BodyPartStateEntity(regionCode = region.code)
        }
        bodyStateDao.insertAllIgnore(stateSeeds)

        // 2. Seed workout-to-region mappings for core & unlocked extra exercises
        val mappingSeeds = mutableListOf<WorkoutRegionMappingEntity>()
        RpgCatalog.coreDailyExercises.forEach { core ->
            val regions = BodyProgressCalculations.defaultRegionsForExercise(core.key, core.name)
            mappingSeeds.add(
                WorkoutRegionMappingEntity(
                    exerciseKey = core.key,
                    exerciseName = core.name,
                    isExtra = false,
                    mappedRegionsCsv = BodyProgressCalculations.encodeRegions(regions),
                    updatedAtEpochMs = nowMs
                )
            )
        }
        unlockedDao.getUnlockedOnce().forEach { extra ->
            val regions = BodyProgressCalculations.defaultRegionsForExercise(
                exerciseKey = extra.exerciseKey,
                exerciseName = extra.name,
                categoryHint = extra.category
            )
            mappingSeeds.add(
                WorkoutRegionMappingEntity(
                    exerciseKey = extra.exerciseKey,
                    exerciseName = extra.name,
                    isExtra = true,
                    mappedRegionsCsv = BodyProgressCalculations.encodeRegions(regions),
                    updatedAtEpochMs = nowMs
                )
            )
        }
        mappingDao.insertAllIgnore(mappingSeeds)

        // 3. Idempotently sync any already-completed exercises/water/habits from today
        if (todayExercises.any { it.isCompleted }) {
            todayExercises.filter { it.isCompleted }.forEach { ex ->
                syncExerciseChecked(today, ex, nowMs)
            }
        }
        if (todayLog != null) {
            syncHydration(today, todayLog, nowMs)
            syncHabit(today, todayLog, nowMs)
            if (todayLog.isSubmitted) {
                refreshDailySnapshot(today, todayLog, nowMs)
            }
        }

        // 4. Prune ONLY rolling 30-day snapshots & events (NEVER touch body_milestones or overall ledger)
        val cutoff30 = DateUtils.daysAgoKey(BodyProgressCalculations.ROLLING_HISTORY_DAYS, nowMs)
        snapshotDao.deleteOlderThan(cutoff30)
        bodyEventDao.deleteOlderThan(cutoff30)

        return checkAndRecordNewMilestones(today, nowMs)
    }

    suspend fun ensureMappingForExtraExercise(
        exerciseKey: String,
        exerciseName: String,
        categoryHint: String,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val regions = BodyProgressCalculations.defaultRegionsForExercise(
            exerciseKey = exerciseKey,
            exerciseName = exerciseName,
            categoryHint = categoryHint
        )
        mappingDao.insertAllIgnore(
            listOf(
                WorkoutRegionMappingEntity(
                    exerciseKey = exerciseKey,
                    exerciseName = exerciseName,
                    isExtra = true,
                    mappedRegionsCsv = BodyProgressCalculations.encodeRegions(regions),
                    updatedAtEpochMs = nowMs
                )
            )
        )
    }

    suspend fun updateExerciseMapping(
        exerciseKey: String,
        selectedRegions: Set<BodyRegion>,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> {
        val existing = mappingDao.getByKeyOnce(exerciseKey)
            ?: return Result.failure(IllegalArgumentException("Exercise mapping not found."))
        val distinctRegions = selectedRegions.distinct().toSet()
        mappingDao.upsert(
            existing.copy(
                mappedRegionsCsv = BodyProgressCalculations.encodeRegions(distinctRegions),
                updatedAtEpochMs = nowMs
            )
        )
        val names = if (distinctRegions.isEmpty()) "None" else distinctRegions.joinToString(", ") { it.displayName }
        return Result.success("${existing.exerciseName} mapped to: $names")
    }

    suspend fun onExerciseToggled(
        date: String,
        exercise: DailyExerciseEntity,
        nowCompleted: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        if (nowCompleted) {
            syncExerciseChecked(date, exercise, nowMs)
        } else {
            revertExerciseChecked(date, exercise, nowMs)
        }
        val log = logDao.getLogForDateOnce(date) ?: DailyLogEntity(date = date)
        refreshDailySnapshot(date, log, nowMs)
        return checkAndRecordNewMilestones(date, nowMs)
    }

    private suspend fun syncExerciseChecked(
        date: String,
        exercise: DailyExerciseEntity,
        nowMs: Long
    ) {
        val regions = resolveRegionsForExercise(exercise)
        for (region in regions) {
            val eventId = "bp_done_${date}_${exercise.exerciseKey}_${region.code}"
            if (bodyEventDao.getByIdOnce(eventId) != null) continue

            val currentState = bodyStateDao.getByRegionOnce(region.code)
                ?: BodyPartStateEntity(regionCode = region.code)
            val oldScore = currentState.currentScore
            val targetScore = BodyProgressCalculations.clampScore(
                oldScore + BodyProgressCalculations.POINTS_PER_COMPLETED_EXERCISE
            )
            val actualDelta = targetScore - oldScore

            val event = BodyProgressEventEntity(
                eventId = eventId,
                date = date,
                regionCode = region.code,
                exerciseKey = exercise.exerciseKey,
                exerciseName = exercise.name,
                scoreDelta = actualDelta,
                expEarned = exercise.expReward,
                isMissed = false,
                protectionNote = "",
                reason = "Completed ${exercise.name}",
                timestampEpochMs = nowMs
            )
            val rowId = bodyEventDao.insertIgnore(event)
            if (rowId != -1L) {
                bodyStateDao.upsert(
                    currentState.copy(
                        currentScore = targetScore,
                        previousScore = oldScore,
                        lastScoreDelta = actualDelta,
                        hasHistory = true,
                        completedWorkoutsCount = currentState.completedWorkoutsCount + 1,
                        totalExpFromWorkouts = currentState.totalExpFromWorkouts + exercise.expReward,
                        lastUpdatedDate = date,
                        lastProtectionNote = ""
                    )
                )
            }
        }

        // Sync Overall Hunter Progress Workout event (once per exercise per day)
        val overallId = "ov_ex_${date}_${exercise.exerciseKey}"
        overallDao.insertIgnore(
            OverallProgressEventEntity(
                eventId = overallId,
                date = date,
                category = OverallProgressCategory.WORKOUT.code,
                points = BodyProgressCalculations.OVERALL_POINTS_EXERCISE,
                title = "Completed ${exercise.name}",
                description = "Daily Mission exercise contribution",
                timestampEpochMs = nowMs
            )
        )
    }

    private suspend fun revertExerciseChecked(
        date: String,
        exercise: DailyExerciseEntity,
        nowMs: Long
    ) {
        val recordedEvents = bodyEventDao.getCompletedEventsForExerciseOnce(date, exercise.exerciseKey)
        for (ev in recordedEvents) {
            bodyEventDao.deleteById(ev.eventId)
            val state = bodyStateDao.getByRegionOnce(ev.regionCode) ?: continue
            val revertedScore = BodyProgressCalculations.clampScore(state.currentScore - ev.scoreDelta)
            val nextCompleted = (state.completedWorkoutsCount - 1).coerceAtLeast(0)
            val nextExp = (state.totalExpFromWorkouts - ev.expEarned).coerceAtLeast(0)
            val stillHasHistory = nextCompleted > 0 || state.missedWorkoutsCount > 0 || revertedScore > 0
            bodyStateDao.upsert(
                state.copy(
                    currentScore = revertedScore,
                    previousScore = if (stillHasHistory) state.previousScore else -1,
                    lastScoreDelta = if (stillHasHistory) 0 else 0,
                    hasHistory = stillHasHistory,
                    completedWorkoutsCount = nextCompleted,
                    totalExpFromWorkouts = nextExp,
                    lastUpdatedDate = if (stillHasHistory) date else ""
                )
            )
        }
        overallDao.deleteById("ov_ex_${date}_${exercise.exerciseKey}")
    }

    suspend fun onHydrationUpdated(
        date: String,
        log: DailyLogEntity,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        syncHydration(date, log, nowMs)
        return checkAndRecordNewMilestones(date, nowMs)
    }

    private suspend fun syncHydration(date: String, log: DailyLogEntity, nowMs: Long) {
        val overallId = "ov_water_${date}"
        if (log.waterIntakeMl >= log.waterTargetMl && log.waterTargetMl > 0) {
            overallDao.insertIgnore(
                OverallProgressEventEntity(
                    eventId = overallId,
                    date = date,
                    category = OverallProgressCategory.HYDRATION.code,
                    points = BodyProgressCalculations.OVERALL_POINTS_WATER_TARGET,
                    title = "Hydration Target Reached",
                    description = "Logged ${log.waterIntakeMl} / ${log.waterTargetMl} ml",
                    timestampEpochMs = nowMs
                )
            )
        } else {
            overallDao.deleteById(overallId)
        }
    }

    suspend fun onHabitUpdated(
        date: String,
        log: DailyLogEntity,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        syncHabit(date, log, nowMs)
        return checkAndRecordNewMilestones(date, nowMs)
    }

    private suspend fun syncHabit(date: String, log: DailyLogEntity, nowMs: Long) {
        val overallId = "ov_habit_${date}"
        when (log.habitStatus) {
            "GOOD" -> overallDao.upsert(
                OverallProgressEventEntity(
                    eventId = overallId,
                    date = date,
                    category = OverallProgressCategory.HABITS.code,
                    points = BodyProgressCalculations.OVERALL_POINTS_HABIT_GOOD,
                    title = "Daily Habit: GOOD",
                    description = log.habitNote.ifBlank { "Maintained daily discipline & habits" },
                    timestampEpochMs = nowMs
                )
            )
            "MIXED" -> overallDao.upsert(
                OverallProgressEventEntity(
                    eventId = overallId,
                    date = date,
                    category = OverallProgressCategory.HABITS.code,
                    points = BodyProgressCalculations.OVERALL_POINTS_HABIT_MIXED,
                    title = "Daily Habit: MIXED",
                    description = log.habitNote.ifBlank { "Partial daily habit consistency logged" },
                    timestampEpochMs = nowMs
                )
            )
            else -> overallDao.deleteById(overallId)
        }
    }

    suspend fun onDailyFinalized(
        date: String,
        exercises: List<DailyExerciseEntity>,
        log: DailyLogEntity,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        // Ensure completed exercises, hydration, and habits are synced idempotently
        exercises.filter { it.isCompleted }.forEach { syncExerciseChecked(date, it, nowMs) }
        syncHydration(date, log, nowMs)
        syncHabit(date, log, nowMs)

        // Evaluate missed core exercises ONLY (optional Extra exercises are never marked missed)
        val coreExercises = exercises.filter { !it.isExtra }
        val uncompletedCore = coreExercises.filter { !it.isCompleted }
        val requiredCore = RpgCalculations.requiredCoreWorkouts(coreExercises.size, log.workoutReducedBy)
        val waivedCount = (coreExercises.size - requiredCore).coerceAtLeast(0)

        val protectionLabel = when {
            log.isRecoveryDay -> "Recovery Day Active — missed-workout deductions waived"
            log.isPenaltyProtected -> "One Day No Penalty Shield — deductions waived"
            log.isWorkoutProtected -> "Workout Protection Active — deductions waived"
            else -> ""
        }

        val isFullyProtected = log.isRecoveryDay || log.isPenaltyProtected || log.isWorkoutProtected

        if (isFullyProtected && uncompletedCore.isNotEmpty()) {
            // Record protection note on affected regions without deducting points
            val protectedRegions = uncompletedCore.flatMap { resolveRegionsForExercise(it) }.distinct()
            protectedRegions.forEach { region ->
                val state = bodyStateDao.getByRegionOnce(region.code) ?: BodyPartStateEntity(regionCode = region.code)
                bodyStateDao.upsert(
                    state.copy(
                        lastUpdatedDate = date,
                        lastProtectionNote = protectionLabel
                    )
                )
            }
        } else {
            uncompletedCore.forEachIndexed { index, missedEx ->
                val regions = resolveRegionsForExercise(missedEx)
                if (index < waivedCount) {
                    // Waived by Workout Reduction Pass
                    regions.forEach { region ->
                        val state = bodyStateDao.getByRegionOnce(region.code) ?: BodyPartStateEntity(regionCode = region.code)
                        bodyStateDao.upsert(
                            state.copy(
                                lastUpdatedDate = date,
                                lastProtectionNote = "Waived by Workout Reduction Pass"
                            )
                        )
                    }
                } else {
                    // Genuinely missed assigned unprotected core exercise -> apply small deduction once
                    for (region in regions) {
                        val missId = "bp_miss_${date}_${missedEx.exerciseKey}_${region.code}"
                        if (bodyEventDao.getByIdOnce(missId) != null) continue

                        val state = bodyStateDao.getByRegionOnce(region.code)
                            ?: BodyPartStateEntity(regionCode = region.code)
                        val oldScore = state.currentScore
                        val newScore = BodyProgressCalculations.clampScore(
                            oldScore - BodyProgressCalculations.POINTS_DEDUCTED_MISSED_CORE
                        )
                        val actualDelta = newScore - oldScore // <= 0

                        val event = BodyProgressEventEntity(
                            eventId = missId,
                            date = date,
                            regionCode = region.code,
                            exerciseKey = missedEx.exerciseKey,
                            exerciseName = missedEx.name,
                            scoreDelta = actualDelta,
                            expEarned = 0,
                            isMissed = true,
                            protectionNote = "",
                            reason = "Missed assigned core workout: ${missedEx.name}",
                            timestampEpochMs = nowMs
                        )
                        val rowId = bodyEventDao.insertIgnore(event)
                        if (rowId != -1L) {
                            bodyStateDao.upsert(
                                state.copy(
                                    currentScore = newScore,
                                    previousScore = oldScore,
                                    lastScoreDelta = actualDelta,
                                    hasHistory = true,
                                    missedWorkoutsCount = state.missedWorkoutsCount + 1,
                                    lastUpdatedDate = date,
                                    lastProtectionNote = ""
                                )
                            )
                        }
                    }
                }
            }
        }

        // Overall Daily Clear / Recovery Bonus
        val completedCoreCount = coreExercises.count { it.isCompleted }
        val workoutCleared = coreExercises.isNotEmpty() && (completedCoreCount >= requiredCore || log.isWorkoutProtected)
        val hydrationCleared = log.waterIntakeMl >= log.waterTargetMl
        val habitCleared = log.habitStatus == "GOOD" || log.habitStatus == "MIXED"
        if (log.isRecoveryDay) {
            overallDao.insertIgnore(
                OverallProgressEventEntity(
                    eventId = "ov_submit_${date}",
                    date = date,
                    category = OverallProgressCategory.WORKOUT.code,
                    points = BodyProgressCalculations.OVERALL_POINTS_RECOVERY_DAY,
                    title = "Recovery Day Completed",
                    description = "Restorative recovery day logged cleanly",
                    timestampEpochMs = nowMs
                )
            )
        } else if (workoutCleared && hydrationCleared && habitCleared) {
            overallDao.insertIgnore(
                OverallProgressEventEntity(
                    eventId = "ov_submit_${date}",
                    date = date,
                    category = OverallProgressCategory.WORKOUT.code,
                    points = BodyProgressCalculations.OVERALL_POINTS_DAILY_CLEAR_BONUS,
                    title = "Full Daily Mission Clear",
                    description = "All daily requirements completed",
                    timestampEpochMs = nowMs
                )
            )
        }

        refreshDailySnapshot(date, log, nowMs, protectionLabel)
        return checkAndRecordNewMilestones(date, nowMs)
    }

    suspend fun onRandomMissionCompleted(
        mission: ActiveMissionEntity,
        date: String,
        nowMs: Long = System.currentTimeMillis()
    ): List<BodyMilestoneEntity> {
        overallDao.insertIgnore(
            OverallProgressEventEntity(
                eventId = "ov_rm_${mission.id}",
                date = date,
                category = OverallProgressCategory.MISSIONS.code,
                points = BodyProgressCalculations.OVERALL_POINTS_RANDOM_MISSION,
                title = mission.title,
                description = "Bonus Hunter mission cleared",
                timestampEpochMs = nowMs
            )
        )
        return checkAndRecordNewMilestones(date, nowMs)
    }

    suspend fun claimMilestone(
        milestoneValue: Int,
        today: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<BodyMilestoneEntity> {
        val existing = milestoneDao.getByValueOnce(milestoneValue)
            ?: return Result.failure(IllegalStateException("Milestone not found."))
        if (existing.isClaimed) {
            return Result.failure(IllegalStateException("Milestone $milestoneValue reward has already been claimed."))
        }

        val rewardSpec = BodyProgressCalculations.milestoneRewardFor(milestoneValue)
        val claimed = existing.copy(isClaimed = true, claimedDate = today)
        milestoneDao.upsert(claimed)

        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(slCoins = profile.slCoins + rewardSpec.rewardCoins))

        addItemToInventory(rewardSpec.rewardItem)

        rewardDao.insert(
            RewardHistoryEntity(
                id = "bp_ms_${milestoneValue}_${UUID.randomUUID()}",
                levelReached = profile.level,
                rewardName = "Progress Milestone $milestoneValue: ${rewardSpec.rewardItem.name}",
                rarity = rewardSpec.rewardItem.rarity,
                description = "Claimed Overall Hunter Progress milestone reward (+${rewardSpec.rewardCoins} SL Coins & ${rewardSpec.rewardItem.name}).",
                valueText = rewardSpec.rewardSummary,
                receivedDate = today,
                timestampEpochMs = nowMs
            )
        )

        return Result.success(claimed)
    }

    private suspend fun checkAndRecordNewMilestones(date: String, nowMs: Long): List<BodyMilestoneEntity> {
        val totalPoints = overallDao.getTotalPointsOnce()
        if (totalPoints < BodyProgressCalculations.FIRST_MILESTONE) return emptyList()

        val newlyUnlocked = mutableListOf<BodyMilestoneEntity>()
        var target = BodyProgressCalculations.FIRST_MILESTONE
        while (target <= totalPoints) {
            if (milestoneDao.getByValueOnce(target) == null) {
                val spec = BodyProgressCalculations.milestoneRewardFor(target)
                val entity = BodyMilestoneEntity(
                    milestoneValue = target,
                    title = spec.title,
                    achievedDate = date,
                    achievedAtEpochMs = nowMs,
                    rewardCoins = spec.rewardCoins,
                    rewardItemId = spec.rewardItem.itemId,
                    rewardItemName = spec.rewardItem.name,
                    rewardDescription = spec.rewardSummary,
                    isClaimed = false,
                    claimedDate = ""
                )
                val rowId = milestoneDao.insertIgnore(entity)
                if (rowId != -1L) {
                    newlyUnlocked.add(entity)
                }
            }
            target += BodyProgressCalculations.MILESTONE_STEP
        }
        return newlyUnlocked
    }

    private suspend fun refreshDailySnapshot(
        date: String,
        log: DailyLogEntity,
        nowMs: Long,
        explicitProtectionNote: String = ""
    ) {
        val states = bodyStateDao.getAllStatesOnce().associateBy { it.regionCode }
        val eventsForDay = bodyEventDao.getEventsForDateOnce(date)

        val scoresMap = BodyRegion.ordered.associate { region ->
            region.code to (states[region.code]?.currentScore ?: 0)
        }
        val deltasMap = BodyRegion.ordered.associate { region ->
            region.code to eventsForDay.filter { it.regionCode == region.code }.sumOf { it.scoreDelta }
        }
        val completedKeysCount = eventsForDay.filter { !it.isMissed }.map { it.exerciseKey }.distinct().size
        val missedKeysCount = eventsForDay.filter { it.isMissed }.map { it.exerciseKey }.distinct().size
        val expGained = eventsForDay.filter { !it.isMissed }
            .distinctBy { it.exerciseKey }
            .sumOf { it.expEarned }

        val protectionNote = explicitProtectionNote.ifBlank {
            when {
                log.isRecoveryDay -> "Recovery Day"
                log.isPenaltyProtected -> "No Penalty Shield"
                log.isWorkoutProtected -> "Workout Protection"
                log.workoutReducedBy > 0 -> "Workout Reduction (-${log.workoutReducedBy})"
                else -> ""
            }
        }

        snapshotDao.upsert(
            BodyDailySnapshotEntity(
                date = date,
                regionScoresCsv = BodyProgressCalculations.serializeDailyScores(scoresMap),
                regionDeltasCsv = BodyProgressCalculations.serializeDailyDeltas(deltasMap),
                completedRelevantWorkouts = completedKeysCount,
                missedRelevantWorkouts = missedKeysCount,
                expGained = expGained,
                protectionSummary = protectionNote,
                updatedAtEpochMs = nowMs
            )
        )
    }

    private suspend fun resolveRegionsForExercise(exercise: DailyExerciseEntity): Set<BodyRegion> {
        val saved = mappingDao.getByKeyOnce(exercise.exerciseKey)
        if (saved != null) {
            return BodyProgressCalculations.decodeRegions(saved.mappedRegionsCsv)
        }
        return BodyProgressCalculations.defaultRegionsForExercise(
            exerciseKey = exercise.exerciseKey,
            exerciseName = exercise.name
        )
    }

    private suspend fun addItemToInventory(template: InventoryItemEntity) {
        val existing = inventoryDao.getItemOnce(template.itemId)
        if (existing != null) {
            inventoryDao.upsert(existing.copy(quantity = existing.quantity + template.quantity))
        } else {
            inventoryDao.upsert(template)
        }
    }
}
