package com.example.data

import androidx.room.withTransaction
import com.example.data.local.ActiveMissionEntity
import com.example.data.local.AdvancedPenaltyEntity
import com.example.data.local.BodyDailySnapshotEntity
import com.example.data.local.BodyMilestoneEntity
import com.example.data.local.BodyPartStateEntity
import com.example.data.local.BodyProgressEventEntity
import com.example.data.local.CustomWorkoutItemEntity
import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.DailyLoginClaimEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitOccurrenceEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.MarketPriceHistoryEntity
import com.example.data.local.MarketPriceStateEntity
import com.example.data.local.OverallProgressEventEntity
import com.example.data.local.PenaltyEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RankHistoryEntity
import com.example.data.local.RankThresholdEntity
import com.example.data.local.RewardHistoryEntity
import com.example.data.local.ShopPurchaseEntity
import com.example.data.local.SystemDatabase
import com.example.data.local.UnlockedExtraExerciseEntity
import com.example.data.local.WorkoutRegionMappingEntity
import com.example.domain.BodyRegion
import com.example.domain.HabitType
import com.example.domain.LootBoxOutcome
import com.example.domain.Phase2Rules
import com.example.domain.RandomMissionTemplate
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import com.example.domain.ShopProduct
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import kotlin.random.Random

data class SystemNotificationEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val isPenalty: Boolean = false,
    val isLevelUp: Boolean = false
)

data class LevelUpCelebrationEvent(
    val newLevel: Int,
    val rewardName: String,
    val rewardRarity: String,
    val rewardDescription: String,
    val valueText: String
)

data class RankUpCelebrationEvent(
    val newRankCode: String,
    val newRankTitle: String,
    val rewardName: String
)

data class ProgressionResult(
    val levelUps: List<LevelUpCelebrationEvent>,
    val rankUps: List<RankUpCelebrationEvent>
)

data class DailySubmitSummary(
    val expEarned: Int,
    val coinsEarned: Int,
    val penaltyGenerated: PenaltyEntity?,
    val levelUps: List<LevelUpCelebrationEvent>,
    val rankUps: List<RankUpCelebrationEvent>,
    val allRequirementsMet: Boolean
)

class SystemRepository(private val db: SystemDatabase) {

    private val profileDao = db.playerProfileDao()
    private val exerciseDao = db.dailyExerciseDao()
    private val logDao = db.dailyLogDao()
    private val penaltyDao = db.penaltyDao()
    private val inventoryDao = db.inventoryDao()
    private val missionDao = db.activeMissionDao()
    private val unlockedDao = db.unlockedExtraExerciseDao()
    private val rewardDao = db.rewardHistoryDao()
    private val purchaseDao = db.shopPurchaseDao()
    private val loginClaimDao = db.dailyLoginClaimDao()
    private val rankHistoryDao = db.rankHistoryDao()
    private val rankThresholdDao = db.rankThresholdDao()
    private val bodyProgress = BodyProgressEngine(db)
    private val phase2 = Phase2Engine(db)
    private val economyMutex = Mutex()

    private val _pendingBodyMilestones = MutableStateFlow<List<BodyMilestoneEntity>>(emptyList())
    val pendingBodyMilestones: StateFlow<List<BodyMilestoneEntity>> = _pendingBodyMilestones.asStateFlow()

    private val _bodyProgressError = MutableStateFlow<String?>(null)
    val bodyProgressError: StateFlow<String?> = _bodyProgressError.asStateFlow()

    private val _lastMarketAdjustmentEvent = MutableStateFlow<MarketPriceHistoryEntity?>(null)
    val lastMarketAdjustmentEvent: StateFlow<MarketPriceHistoryEntity?> = _lastMarketAdjustmentEvent.asStateFlow()

    fun consumeMarketAdjustmentEvent() {
        _lastMarketAdjustmentEvent.value = null
    }

    fun consumeNextBodyMilestone(): BodyMilestoneEntity? {
        val current = _pendingBodyMilestones.value
        if (current.isEmpty()) return null
        val first = current.first()
        _pendingBodyMilestones.value = current.drop(1)
        return first
    }

    fun clearBodyProgressError() {
        _bodyProgressError.value = null
    }

    fun observeProfile(): Flow<PlayerProfileEntity> =
        profileDao.observeProfile().map { it ?: PlayerProfileEntity() }

    fun observeTodayExercises(dateKey: String = DateUtils.todayKey()): Flow<List<DailyExerciseEntity>> =
        exerciseDao.observeExercisesForDate(dateKey)

    fun observeTodayLog(dateKey: String = DateUtils.todayKey()): Flow<DailyLogEntity> =
        logDao.observeLogForDate(dateKey).map { it ?: DailyLogEntity(date = dateKey) }

    fun observeRecent15DaysHistory(): Flow<List<DailyLogEntity>> =
        logDao.observeRecent15Days()

    fun observeAllPenalties(): Flow<List<PenaltyEntity>> =
        penaltyDao.observeAllPenalties()

    fun observeInventory(): Flow<List<InventoryItemEntity>> =
        inventoryDao.observeInventory()

    fun observeActiveMissions(): Flow<List<ActiveMissionEntity>> =
        missionDao.observeMissions()

    fun observeUnlockedExtras(): Flow<List<UnlockedExtraExerciseEntity>> =
        unlockedDao.observeUnlocked()

    fun observeRewardHistory(): Flow<List<RewardHistoryEntity>> =
        rewardDao.observeRewards()

    fun observeShopPurchases(): Flow<List<ShopPurchaseEntity>> =
        purchaseDao.observePurchases()

    fun observeLoginClaimsForCycle(cycleNumber: Int): Flow<List<DailyLoginClaimEntity>> =
        loginClaimDao.observeClaimsForCycle(cycleNumber)

    fun observeRankHistory(): Flow<List<RankHistoryEntity>> =
        rankHistoryDao.observeRankHistory()

    fun observeRankThresholds(): Flow<List<RankThresholdEntity>> =
        rankThresholdDao.observeThresholds()

    // V3 Body Progress Streams
    fun observeBodyPartStates(): Flow<List<BodyPartStateEntity>> = bodyProgress.observeBodyPartStates()
    fun observeWorkoutMappings(): Flow<List<WorkoutRegionMappingEntity>> = bodyProgress.observeMappings()
    fun observeBodyProgressEvents(): Flow<List<BodyProgressEventEntity>> = bodyProgress.observeRecentBodyEvents()
    fun observeBody30DaySnapshots(): Flow<List<BodyDailySnapshotEntity>> = bodyProgress.observe30DaySnapshots()
    fun observeOverallProgressEvents(): Flow<List<OverallProgressEventEntity>> = bodyProgress.observeOverallEvents()
    fun observeBodyMilestones(): Flow<List<BodyMilestoneEntity>> = bodyProgress.observeMilestones()

    // V4.0 Phase 2 Streams
    fun observeCustomWorkouts(): Flow<List<CustomWorkoutItemEntity>> = phase2.observeCustomWorkouts()
    fun observeHabits(): Flow<List<HabitEntity>> = phase2.observeHabits()
    fun observeHabitOccurrences(): Flow<List<HabitOccurrenceEntity>> = phase2.observeHabitOccurrences()
    fun observeMarketPriceState(): Flow<MarketPriceStateEntity> = phase2.observeMarketPriceState()
    fun observeMarketPriceHistory(): Flow<List<MarketPriceHistoryEntity>> = phase2.observeMarketPriceHistory()
    fun observeAdvancedPenalties(): Flow<List<AdvancedPenaltyEntity>> = phase2.observeAdvancedPenalties()

    suspend fun saveCustomWorkout(
        items: List<CustomWorkoutItemEntity>,
        applyToday: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> = phase2.saveCustomWorkout(items, applyToday, nowMs)

    suspend fun resetCustomWorkoutToDefault(
        applyToday: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> = phase2.resetCustomWorkoutToDefault(applyToday, nowMs)

    suspend fun saveHabit(
        habitId: String?,
        title: String,
        description: String,
        type: HabitType,
        scoreImpact: Int,
        expReward: Int,
        penaltyPoints: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Result<HabitEntity> = phase2.saveHabit(habitId, title, description, type, scoreImpact, expReward, penaltyPoints, nowMs)

    suspend fun archiveHabit(habitId: String): Result<String> = phase2.archiveHabit(habitId)

    suspend fun completeGoodHabit(
        habitId: String,
        note: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): Result<Pair<HabitActionResult, ProgressionResult>> {
        val result = phase2.completeGoodHabit(habitId, note, nowMs)
        return result.map { action ->
            val habit = db.habitDao().getByIdOnce(habitId)
            val expToGrant = habit?.expReward ?: 0
            val today = DateUtils.todayKey(nowMs)
            val prog = if (expToGrant > 0) {
                grantExpAndCoins(expToGrant, 0, today, nowMs)
            } else {
                ProgressionResult(emptyList(), emptyList())
            }
            val latestLog = logDao.getLogForDateOnce(today)
            if (latestLog != null) {
                syncBodyProgressSafe { bodyProgress.onHabitUpdated(today, latestLog, nowMs) }
            }
            action to prog
        }
    }

    suspend fun recordBadHabit(
        habitId: String,
        note: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): Result<HabitActionResult> {
        val res = phase2.recordBadHabit(habitId, note, nowMs)
        res.onSuccess {
            val today = DateUtils.todayKey(nowMs)
            val latestLog = logDao.getLogForDateOnce(today)
            if (latestLog != null) {
                syncBodyProgressSafe { bodyProgress.onHabitUpdated(today, latestLog, nowMs) }
            }
        }
        return res
    }

    suspend fun updateMarketRules(
        normalRatePercent: Int,
        highRatePercent: Int,
        maxCapPercent: Int
    ): Result<String> = phase2.updateMarketRules(normalRatePercent, highRatePercent, maxCapPercent)

    suspend fun completeAdvancedPenalty(
        penaltyId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> = phase2.completeAdvancedPenalty(penaltyId, nowMs)

    suspend fun expireElapsedStoreLocks(nowMs: Long = System.currentTimeMillis()): Int =
        phase2.expireElapsedStoreLocks(nowMs)

    suspend fun updateExerciseMapping(
        exerciseKey: String,
        selectedRegions: Set<BodyRegion>,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> {
        return runCatching {
            bodyProgress.updateExerciseMapping(exerciseKey, selectedRegions, nowMs).getOrThrow()
        }.onFailure { err ->
            _bodyProgressError.value = err.message ?: "Failed to update workout mapping."
        }
    }

    suspend fun claimBodyMilestone(
        milestoneValue: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Result<BodyMilestoneEntity> {
        val today = DateUtils.todayKey(nowMs)
        return runCatching {
            bodyProgress.claimMilestone(milestoneValue, today, nowMs).getOrThrow()
        }.onFailure { err ->
            _bodyProgressError.value = err.message ?: "Unable to claim milestone reward."
        }
    }

    suspend fun ensureInitializedAndEvaluate(nowMs: Long = System.currentTimeMillis()): List<PenaltyEntity> {
        val today = DateUtils.todayKey(nowMs)

        // 1. Seed Rank Thresholds if absent
        if (rankThresholdDao.getThresholdsOnce().isEmpty()) {
            rankThresholdDao.insertAllIgnore(RpgCatalog.defaultRankThresholds())
        }

        // 2. Seed or preserve PlayerProfile (V1 -> V2 safe)
        var profile = profileDao.getProfileOnce()
        if (profile == null) {
            profile = PlayerProfileEntity(
                playerUid = UUID.randomUUID().toString().take(12).uppercase(),
                currentRankCode = "E"
            )
            profileDao.upsertProfile(profile)
            RpgCatalog.starterInventory.forEach { inventoryDao.upsert(it) }
        } else {
            // Backfill totalExpEarned / playerUid for migrated V1 profiles without resetting stats
            var updated = profile
            var dirty = false
            if (updated.playerUid.isBlank()) {
                updated = updated.copy(playerUid = UUID.randomUUID().toString().take(12).uppercase())
                dirty = true
            }
            if (updated.totalExpEarned == 0 && (updated.level > 1 || updated.currentExp > 0)) {
                var cumulative = updated.currentExp
                for (lvl in 1 until updated.level) {
                    cumulative += RpgCalculations.expRequiredForLevel(lvl)
                }
                updated = updated.copy(totalExpEarned = cumulative)
                dirty = true
            }
            if (dirty) {
                profile = updated
                profileDao.upsertProfile(profile)
            }
        }

        // 3. Seed today's log if missing
        val existingLog = logDao.getLogForDateOnce(today)
        if (existingLog == null) {
            logDao.upsert(
                DailyLogEntity(
                    date = today,
                    waterTargetMl = profile.waterTargetMl,
                    createdAtEpochMs = nowMs
                )
            )
        }

        // 4. Seed today's 5 core exercises + unlocked extras
        val todaySeeds = RpgCatalog.coreDailyExercises.map { tmpl ->
            DailyExerciseEntity(
                id = "${today}_${tmpl.key}",
                date = today,
                exerciseKey = tmpl.key,
                name = tmpl.name,
                details = tmpl.details,
                isCompleted = false,
                isExtra = false,
                expReward = tmpl.expReward,
                sortOrder = tmpl.sortOrder
            )
        } + unlockedDao.getUnlockedOnce().mapIndexed { idx, extra ->
            DailyExerciseEntity(
                id = "${today}_extra_${extra.exerciseKey}",
                date = today,
                exerciseKey = extra.exerciseKey,
                name = extra.name,
                details = extra.details,
                isCompleted = false,
                isExtra = true,
                expReward = extra.expReward,
                sortOrder = 100 + idx
            )
        }
        exerciseDao.insertAllIgnore(todaySeeds)

        // 5. Auto-evaluate unsubmitted logs older than configured hours (default 24h)
        val autoGeneratedPenalties = mutableListOf<PenaltyEntity>()
        val unsubmitted = logDao.getUnsubmittedLogsOnce()
        val autoHours = profile.dailyMissionAutoEvalHours.coerceIn(12, 48)
        for (oldLog in unsubmitted) {
            if (oldLog.date < today && DateUtils.hasElapsedHours(oldLog.createdAtEpochMs, autoHours, nowMs)) {
                val latestProfile = profileDao.getProfileOnce() ?: profile
                val exercises = exerciseDao.getExercisesForDateOnce(oldLog.date)
                val eligibleItem = inventoryDao.getAllItemsOnce()
                    .firstOrNull { !it.isEquipped && !it.isLocked && it.isSellable && it.category != "LOOT_BOX" }
                val eval = RpgCalculations.evaluateDailyReport(
                    date = oldLog.date,
                    exercises = exercises,
                    log = oldLog,
                    availableSlCoins = latestProfile.slCoins,
                    eligiblePenaltyItem = eligibleItem,
                    nowMs = nowMs
                )
                val updatedLog = oldLog.copy(
                    isSubmitted = true,
                    submittedAtEpochMs = nowMs,
                    autoEvaluated = true,
                    completedWorkoutsCount = eval.completedWorkouts,
                    incompleteWorkoutsCount = eval.incompleteWorkouts,
                    dailyExpEarned = oldLog.dailyExpEarned + eval.expEarned,
                    dailyCoinsEarned = oldLog.dailyCoinsEarned + eval.coinsEarned,
                    penaltiesReceivedSummary = eval.penalty?.title ?: oldLog.penaltiesReceivedSummary
                )
                logDao.upsert(updatedLog)
                grantExpAndCoins(
                    addedExp = eval.expEarned,
                    addedCoins = eval.coinsEarned,
                    dateKey = oldLog.date,
                    nowMs = nowMs
                )
                if (eval.penalty != null && penaltyDao.getPenaltiesForDateOnce(oldLog.date).isEmpty()) {
                    penaltyDao.upsert(eval.penalty)
                    autoGeneratedPenalties.add(eval.penalty)
                }
                syncBodyProgressSafe {
                    bodyProgress.onDailyFinalized(oldLog.date, exercises, updatedLog, nowMs)
                }
            }
        }

        // 6. Prune history older than 15 days WITHOUT touching inventory, profile, rewards, or ranks
        val cutoff = DateUtils.daysAgoKey(15, nowMs)
        logDao.deleteOlderThan(cutoff)
        exerciseDao.deleteOlderThan(cutoff)
        penaltyDao.deleteCompletedOlderThan(cutoff)
        missionDao.deleteCompletedOlderThan(cutoff)

        // 7. Seed & prune Body Progress module safely without affecting existing 15-day logs or milestones
        syncBodyProgressSafe {
            bodyProgress.ensureSeededAndPruned(
                today = today,
                todayExercises = exerciseDao.getExercisesForDateOnce(today),
                todayLog = logDao.getLogForDateOnce(today),
                nowMs = nowMs
            )
        }

        // 8. Phase 2 seeding, pending custom workout activation, Store Lock expiry & 24h Market Evaluation
        runCatching {
            val p2 = phase2.ensureSeededAndEvaluate(nowMs)
            if (p2.marketAdjustment != null && p2.marketAdjustment.deltaPercent != 0) {
                _lastMarketAdjustmentEvent.value = p2.marketAdjustment
            }
        }

        return autoGeneratedPenalties
    }

    private suspend fun syncBodyProgressSafe(block: suspend () -> List<BodyMilestoneEntity>) {
        runCatching { block() }
            .onSuccess { unlocked ->
                if (unlocked.isNotEmpty()) {
                    _pendingBodyMilestones.value = _pendingBodyMilestones.value + unlocked
                }
            }
            .onFailure { err ->
                _bodyProgressError.value = err.message ?: "Body Progress synchronization error."
            }
    }

    // --- Part 2: Registration / Login / Logout ---
    suspend fun registerPlayer(
        firstName: String,
        surname: String,
        dateOfBirth: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<PlayerProfileEntity> {
        val cleanFirst = firstName.trim().take(24)
        val cleanSurname = surname.trim().take(24)
        val cleanDob = dateOfBirth.trim()
        if (cleanFirst.isEmpty() || cleanSurname.isEmpty()) {
            return Result.failure(IllegalArgumentException("First name and surname are required."))
        }
        if (cleanDob.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter or select a valid date of birth."))
        }

        val current = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        if (current.isRegistered && current.isLoggedIn) {
            return Result.failure(IllegalStateException("Player is already registered and logged in."))
        }

        val uid = current.playerUid.ifBlank { UUID.randomUUID().toString().take(12).uppercase() }
        val updated = current.copy(
            playerUid = uid,
            firstName = cleanFirst,
            surname = cleanSurname,
            dateOfBirth = cleanDob,
            playerName = "$cleanFirst $cleanSurname",
            isRegistered = true,
            isLoggedIn = true
        )
        profileDao.upsertProfile(updated)

        rankHistoryDao.insertIgnore(
            RankHistoryEntity(
                id = "rank_E",
                rankCode = "E",
                rankTitle = RpgCatalog.rankSpecForCode("E").title,
                rewardName = "Awakened as a Hunter",
                achievedDate = DateUtils.todayKey(nowMs),
                timestampEpochMs = nowMs
            )
        )
        return Result.success(updated)
    }

    suspend fun loginExistingProfile(): Result<PlayerProfileEntity> {
        val current = profileDao.getProfileOnce()
            ?: return Result.failure(IllegalStateException("No registered profile found."))
        if (!current.isRegistered) {
            return Result.failure(IllegalStateException("Profile not registered yet."))
        }
        val updated = current.copy(isLoggedIn = true)
        profileDao.upsertProfile(updated)
        return Result.success(updated)
    }

    suspend fun logoutProfile() {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(current.copy(isLoggedIn = false))
    }

    suspend fun updateProfileIdentity(firstName: String, surname: String) {
        val f = firstName.trim().take(24)
        val s = surname.trim().take(24)
        if (f.isEmpty() || s.isEmpty()) return
        val current = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(
            current.copy(
                firstName = f,
                surname = s,
                playerName = "$f $s"
            )
        )
    }

    // --- Part 3: Daily Login Reward Calendar ---
    suspend fun claimDailyLoginReward(nowMs: Long = System.currentTimeMillis()): Result<String> {
        val today = DateUtils.todayKey(nowMs)
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        if (profile.lastLoginRewardDate == today || loginClaimDao.getClaimForDateOnce(today) != null) {
            return Result.failure(IllegalStateException("Today's Daily Login Reward has already been collected."))
        }

        val dayIndex = profile.loginCycleDayIndex.coerceIn(1, 7)
        val scheduleItem = RpgCatalog.weeklyLoginRewards.first { it.dayNumber == dayIndex }

        var addedCoins = 0
        if (scheduleItem.isLootBox && scheduleItem.lootBoxItem != null) {
            addItemToInventory(scheduleItem.lootBoxItem)
        } else {
            addedCoins = scheduleItem.coinReward
        }

        loginClaimDao.insert(
            DailyLoginClaimEntity(
                id = "login_c${profile.loginCycleNumber}_d$dayIndex",
                cycleNumber = profile.loginCycleNumber,
                dayNumber = dayIndex,
                claimedDate = today,
                rewardTitle = scheduleItem.title,
                timestampEpochMs = nowMs
            )
        )

        val nextDay = if (dayIndex >= 7) 1 else dayIndex + 1
        val nextCycle = if (dayIndex >= 7) profile.loginCycleNumber + 1 else profile.loginCycleNumber

        profileDao.upsertProfile(
            profile.copy(
                slCoins = profile.slCoins + addedCoins,
                lastLoginRewardDate = today,
                loginCycleDayIndex = nextDay,
                loginCycleNumber = nextCycle
            )
        )

        return Result.success("Day $dayIndex Reward Collected: ${scheduleItem.title}!")
    }

    // --- Daily Mission & Water & Habit ---
    suspend fun toggleExerciseCompleted(exerciseId: String, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today)
        if (log?.isSubmitted == true) return
        val list = exerciseDao.getExercisesForDateOnce(today)
        val target = list.firstOrNull { it.id == exerciseId } ?: return
        val updated = target.copy(isCompleted = !target.isCompleted)
        exerciseDao.upsert(updated)
        syncBodyProgressSafe {
            bodyProgress.onExerciseToggled(today, updated, updated.isCompleted, nowMs)
        }
    }

    suspend fun addWater(deltaMl: Int, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return
        val updatedAmount = (log.waterIntakeMl + deltaMl).coerceIn(0, 6000)
        val updatedLog = log.copy(waterIntakeMl = updatedAmount)
        logDao.upsert(updatedLog)
        syncBodyProgressSafe {
            bodyProgress.onHydrationUpdated(today, updatedLog, nowMs)
        }
    }

    suspend fun updateWaterTarget(newTargetMl: Int, nowMs: Long = System.currentTimeMillis()) {
        val safeTarget = newTargetMl.coerceIn(
            RpgCalculations.MIN_WATER_TARGET_ML,
            RpgCalculations.MAX_WATER_TARGET_ML
        )
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(waterTargetMl = safeTarget))
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (!log.isSubmitted) {
            val updatedLog = log.copy(waterTargetMl = safeTarget)
            logDao.upsert(updatedLog)
            syncBodyProgressSafe {
                bodyProgress.onHydrationUpdated(today, updatedLog, nowMs)
            }
        }
    }

    suspend fun updateHabitStatus(status: String, note: String, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return
        val updatedLog = log.copy(habitStatus = status, habitNote = note)
        logDao.upsert(updatedLog)
        syncBodyProgressSafe {
            bodyProgress.onHabitUpdated(today, updatedLog, nowMs)
        }
    }

    suspend fun submitDailyMission(nowMs: Long = System.currentTimeMillis()): DailySubmitSummary? {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return null

        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        val exercises = exerciseDao.getExercisesForDateOnce(today)
        val eligiblePenaltyItem = inventoryDao.getAllItemsOnce()
            .firstOrNull { !it.isEquipped && !it.isLocked && it.isSellable && it.category != "LOOT_BOX" }

        val eval = RpgCalculations.evaluateDailyReport(
            date = today,
            exercises = exercises,
            log = log,
            availableSlCoins = profile.slCoins,
            eligiblePenaltyItem = eligiblePenaltyItem,
            nowMs = nowMs
        )

        val progression = grantExpAndCoins(
            addedExp = eval.expEarned,
            addedCoins = eval.coinsEarned,
            dateKey = today,
            nowMs = nowMs,
            incrementStreak = eval.allRequirementsMet,
            incrementMissionCount = eval.allRequirementsMet
        )

        val rewardsSummary = (progression.levelUps.map { "Lv.${it.newLevel}: ${it.rewardName}" } +
            progression.rankUps.map { "Rank ${it.newRankCode}: ${it.rewardName}" }).joinToString(", ")

        val updatedLog = log.copy(
            isSubmitted = true,
            submittedAtEpochMs = nowMs,
            completedWorkoutsCount = eval.completedWorkouts,
            incompleteWorkoutsCount = eval.incompleteWorkouts,
            dailyExpEarned = log.dailyExpEarned + eval.expEarned,
            dailyCoinsEarned = log.dailyCoinsEarned + eval.coinsEarned,
            penaltiesReceivedSummary = eval.penalty?.title ?: "",
            rewardsReceivedSummary = listOf(log.rewardsReceivedSummary, rewardsSummary)
                .filter { it.isNotBlank() }
                .joinToString(", ")
        )
        logDao.upsert(updatedLog)

        if (eval.penalty != null && penaltyDao.getPenaltiesForDateOnce(today).isEmpty()) {
            penaltyDao.upsert(eval.penalty)
            runCatching {
                phase2.logDailyMissionPenaltyMirror(
                    dateKey = today,
                    title = eval.penalty.title,
                    reason = eval.penalty.description,
                    isProtected = false,
                    nowMs = nowMs
                )
            }
        } else if (!eval.allRequirementsMet && (log.isRecoveryDay || log.isPenaltyProtected)) {
            runCatching {
                phase2.logDailyMissionPenaltyMirror(
                    dateKey = today,
                    title = "Daily Mission Shortfall (Protected)",
                    reason = if (log.isRecoveryDay) "Protected by active Recovery Day." else "Protected by One Day No Penalty.",
                    isProtected = true,
                    nowMs = nowMs
                )
            }
        }

        syncBodyProgressSafe {
            bodyProgress.onDailyFinalized(today, exercises, updatedLog, nowMs)
        }

        return DailySubmitSummary(
            expEarned = eval.expEarned,
            coinsEarned = eval.coinsEarned,
            penaltyGenerated = eval.penalty,
            levelUps = progression.levelUps,
            rankUps = progression.rankUps,
            allRequirementsMet = eval.allRequirementsMet
        )
    }

    // --- Part 6: Penalty System V2.0 (Coins, Items, Safe Tasks) ---
    suspend fun completePenalty(
        penaltyId: String,
        useAlternativeTaskFallback: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): Result<Pair<PenaltyEntity, ProgressionResult>> {
        val penalty = penaltyDao.getByIdOnce(penaltyId)
            ?: return Result.failure(IllegalStateException("Penalty record not found."))
        if (penalty.isCompleted) {
            return Result.failure(IllegalStateException("Penalty is already completed."))
        }

        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        val today = DateUtils.todayKey(nowMs)

        if (!useAlternativeTaskFallback) {
            when (penalty.penaltyType) {
                "COINS" -> {
                    if (profile.slCoins < penalty.coinCost) {
                        return Result.failure(
                            IllegalStateException("Need ${penalty.coinCost} SL Coins (you have ${profile.slCoins}). You can complete the Safe Alternative Task instead.")
                        )
                    }
                    profileDao.upsertProfile(profile.copy(slCoins = profile.slCoins - penalty.coinCost))
                }
                "ITEM" -> {
                    val item = inventoryDao.getItemOnce(penalty.requiredItemId)
                    if (item == null || item.quantity <= 0 || item.isEquipped) {
                        return Result.failure(
                            IllegalStateException("${penalty.requiredItemName} is unavailable or equipped. Complete via Safe Alternative Task instead.")
                        )
                    }
                    decrementOrRemoveItem(item)
                }
            }
        }

        val completed = penalty.copy(isCompleted = true, completedDate = today)
        penaltyDao.upsert(completed)

        val coinBonus = if (penalty.penaltyType == "TASK" || useAlternativeTaskFallback) 10 else 0
        val progression = grantExpAndCoins(
            addedExp = penalty.expReward,
            addedCoins = coinBonus,
            dateKey = today,
            nowMs = nowMs
        )

        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        val combinedCompleted = listOf(log.penaltiesCompletedSummary, penalty.title)
            .filter { it.isNotBlank() }
            .joinToString(", ")
        logDao.upsert(
            log.copy(
                dailyExpEarned = log.dailyExpEarned + penalty.expReward,
                dailyCoinsEarned = log.dailyCoinsEarned + coinBonus,
                penaltiesCompletedSummary = combinedCompleted
            )
        )
        return Result.success(completed to progression)
    }

    // --- Random Missions ---
    suspend fun acceptRandomMission(template: RandomMissionTemplate, nowMs: Long = System.currentTimeMillis()): ActiveMissionEntity {
        val mission = ActiveMissionEntity(
            id = "rm_${UUID.randomUUID()}",
            title = template.title,
            description = template.description,
            missionType = "RANDOM",
            coinReward = template.coinReward,
            expReward = template.expReward,
            isCompleted = false,
            createdDate = DateUtils.todayKey(nowMs),
            createdAtEpochMs = nowMs
        )
        missionDao.upsert(mission)
        return mission
    }

    suspend fun completeActiveMission(missionId: String, nowMs: Long = System.currentTimeMillis()): Pair<ActiveMissionEntity, ProgressionResult>? {
        val mission = missionDao.getMissionOnce(missionId) ?: return null
        if (mission.isCompleted) return null
        val done = mission.copy(isCompleted = true)
        missionDao.upsert(done)

        val today = DateUtils.todayKey(nowMs)
        val progression = grantExpAndCoins(
            addedExp = mission.expReward,
            addedCoins = mission.coinReward,
            dateKey = today,
            nowMs = nowMs,
            incrementMissionCount = true
        )
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        logDao.upsert(
            log.copy(
                dailyExpEarned = log.dailyExpEarned + mission.expReward,
                dailyCoinsEarned = log.dailyCoinsEarned + mission.coinReward
            )
        )
        syncBodyProgressSafe {
            bodyProgress.onRandomMissionCompleted(done, today, nowMs)
        }
        return done to progression
    }

    // --- Part 5: Shop System V2.0 / V4.0 Transactional Economy ---
    suspend fun purchaseProduct(product: ShopProduct, nowMs: Long = System.currentTimeMillis()): Result<String> {
        if (product.category == ShopCategory.SELL) {
            return Result.failure(IllegalStateException("This item cannot be purchased from the Store."))
        }
        if (product.price < 0) {
            return Result.failure(IllegalStateException("Invalid item price."))
        }

        return economyMutex.withLock {
            var transactionError: String? = null
            var resultMessage = ""

            db.withTransaction {
                val marketState = phase2.getMarketStateOnce()
                if (marketState.storeLockUntilEpochMs > nowMs) {
                    val remaining = Phase2Rules.formatRemainingDuration(marketState.storeLockUntilEpochMs - nowMs)
                    val reason = marketState.storeLockReason.ifBlank { "High Bad Habit Penalty" }
                    transactionError = "Store is locked ($remaining remaining) due to $reason. Details remain available."
                    return@withTransaction
                }

                val effectivePrice = Phase2Rules.computeAdjustedPrice(
                    basePrice = product.price,
                    increasePercent = marketState.currentIncreasePercent,
                    maxCapPercent = marketState.maxCapPercent
                )

                val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                if (profile.slCoins < effectivePrice) {
                    transactionError = if (effectivePrice > product.price) {
                        "Insufficient SL Coins. Adjusted price is $effectivePrice (base ${product.price}, +${marketState.currentIncreasePercent}%). You have ${profile.slCoins}."
                    } else {
                        "Insufficient SL Coins. Need $effectivePrice, have ${profile.slCoins}."
                    }
                    return@withTransaction
                }

                if (product.category == ShopCategory.EXTRA_EXERCISE && product.extraExerciseKey != null) {
                    val existingExtras = unlockedDao.getUnlockedOnce()
                    if (existingExtras.any { it.exerciseKey == product.extraExerciseKey }) {
                        transactionError = "${product.name} is already unlocked."
                        return@withTransaction
                    }
                }

                val updatedCoins = (profile.slCoins - effectivePrice).coerceAtLeast(0)
                var updatedProfile = profile.copy(slCoins = updatedCoins)
                val today = DateUtils.todayKey(nowMs)

                resultMessage = when (product.category) {
                    ShopCategory.REST -> {
                        val endMs = nowMs + product.durationMinutes * 60_000L
                        updatedProfile = updatedProfile.copy(
                            activeRestEndEpochMs = endMs,
                            activeRestTitle = product.name
                        )
                        "${product.name} activated. Rest timer started."
                    }
                    ShopCategory.MOBILE_TIME -> {
                        val newBalance = profile.mobileTimeBalanceMinutes + product.mobileMinutes
                        updatedProfile = updatedProfile.copy(mobileTimeBalanceMinutes = newBalance)
                        "Added ${product.mobileMinutes} minutes to your Mobile Time balance (Total: $newBalance min)."
                    }
                    ShopCategory.EXTRA_EXERCISE -> {
                        val key = product.extraExerciseKey!!
                        val target = product.extraExerciseTarget ?: "3 sets × 12 reps"
                        val instr = product.extraExerciseInstructions ?: product.description
                        val cat = product.exerciseCategory?.name ?: "CORE"
                        val details = "$target • $instr"
                        unlockedDao.insertIgnore(
                            UnlockedExtraExerciseEntity(
                                exerciseKey = key,
                                name = product.name,
                                details = details,
                                expReward = product.extraExerciseExp,
                                purchasedAtEpochMs = nowMs,
                                category = cat,
                                instructions = instr,
                                suggestedTarget = target
                            )
                        )
                        exerciseDao.insertAllIgnore(
                            listOf(
                                DailyExerciseEntity(
                                    id = "${today}_extra_$key",
                                    date = today,
                                    exerciseKey = key,
                                    name = product.name,
                                    details = details,
                                    isCompleted = false,
                                    isExtra = true,
                                    expReward = product.extraExerciseExp,
                                    sortOrder = 200
                                )
                            )
                        )
                        runCatching {
                            bodyProgress.ensureMappingForExtraExercise(key, product.name, cat, nowMs)
                        }
                        "${product.name} ($cat) unlocked and added to your Daily Mission."
                    }
                    ShopCategory.FOOD_SHOP,
                    ShopCategory.WORKOUT_REDUCTION,
                    ShopCategory.WORKOUT_PROTECTION,
                    ShopCategory.SPECIAL_ITEMS -> {
                        val template = product.rewardItemTemplate
                        val bonus = product.bonusItemTemplate
                        if (template != null) {
                            addItemToInventory(template.copy(quantity = template.quantity.coerceAtLeast(1)))
                        }
                        if (bonus != null) {
                            addItemToInventory(bonus.copy(quantity = bonus.quantity.coerceAtLeast(1)))
                        }
                        buildString {
                            append(product.name)
                            if (template != null && template.quantity > 1) {
                                append(" (×${template.quantity} ${template.name}")
                                if (bonus != null) {
                                    append(" + ×${bonus.quantity.coerceAtLeast(1)} ${bonus.name}")
                                }
                                append(")")
                            } else if (bonus != null) {
                                append(" (+ ×${bonus.quantity.coerceAtLeast(1)} ${bonus.name})")
                            }
                            append(" stored in your Inventory.")
                        }
                    }
                    ShopCategory.SELL -> ""
                }

                val marketStateForReceipt = phase2.getMarketStateOnce()
                val paidPrice = Phase2Rules.computeAdjustedPrice(
                    basePrice = product.price,
                    increasePercent = marketStateForReceipt.currentIncreasePercent,
                    maxCapPercent = marketStateForReceipt.maxCapPercent
                )
                profileDao.upsertProfile(updatedProfile)
                purchaseDao.insert(
                    ShopPurchaseEntity(
                        id = "shop_${UUID.randomUUID()}",
                        productId = product.id,
                        productName = product.name,
                        category = product.category.name,
                        pricePaid = paidPrice,
                        purchasedDate = today,
                        timestampEpochMs = nowMs
                    )
                )
            }

            if (transactionError != null) {
                Result.failure(IllegalStateException(transactionError))
            } else {
                Result.success(resultMessage)
            }
        }
    }

    suspend fun clearRestTimer() {
        val profile = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(profile.copy(activeRestEndEpochMs = 0L, activeRestTitle = ""))
    }

    suspend fun startMobileTime(minutesToUse: Int, nowMs: Long = System.currentTimeMillis()): Result<Int> {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        if (profile.activeMobileEndEpochMs > nowMs) {
            return Result.failure(IllegalStateException("A Mobile Time session is already running."))
        }
        val actualMinutes = minutesToUse.coerceAtMost(profile.mobileTimeBalanceMinutes)
        if (actualMinutes <= 0) {
            return Result.failure(IllegalStateException("No Mobile Time available. Purchase minutes in the Shop."))
        }
        profileDao.upsertProfile(
            profile.copy(
                mobileTimeBalanceMinutes = profile.mobileTimeBalanceMinutes - actualMinutes,
                activeMobileEndEpochMs = nowMs + actualMinutes * 60_000L
            )
        )
        return Result.success(actualMinutes)
    }

    suspend fun clearMobileTimer() {
        val profile = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(profile.copy(activeMobileEndEpochMs = 0L))
    }

    // --- Inventory: Equip, Use, Loot Box Open, Sell ---
    suspend fun toggleEquipItem(itemId: String): Result<String> {
        val item = inventoryDao.getItemOnce(itemId)
            ?: return Result.failure(IllegalStateException("Item not found."))
        val slot = item.equipSlot
            ?: return Result.failure(IllegalStateException("This item cannot be equipped."))

        return if (item.isEquipped) {
            inventoryDao.upsert(item.copy(isEquipped = false))
            Result.success("${item.name} unequipped.")
        } else {
            val currentlyEquipped = inventoryDao.getEquippedInSlot(slot)
            for (old in currentlyEquipped) {
                inventoryDao.upsert(old.copy(isEquipped = false))
            }
            inventoryDao.upsert(item.copy(isEquipped = true))
            Result.success("${item.name} equipped in $slot slot.")
        }
    }

    suspend fun openLootBox(itemId: String, nowMs: Long = System.currentTimeMillis()): Result<Pair<LootBoxOutcome, ProgressionResult>> {
        val box = inventoryDao.getItemOnce(itemId)
            ?: return Result.failure(IllegalStateException("Loot Box not found in Inventory."))
        if (box.quantity <= 0) {
            return Result.failure(IllegalStateException("No ${box.name} remaining."))
        }
        val isGold = box.itemId == "box_gold" || box.effectTag == "OPEN_GOLD_BOX"
        val outcome = RpgCatalog.rollLootBox(isGoldBox = isGold)

        decrementOrRemoveItem(box)
        outcome.item?.let { addItemToInventory(it) }

        val today = DateUtils.todayKey(nowMs)
        val progression = grantExpAndCoins(
            addedExp = 10,
            addedCoins = outcome.bonusCoins,
            dateKey = today,
            nowMs = nowMs
        )

        rewardDao.insert(
            RewardHistoryEntity(
                id = "loot_${UUID.randomUUID()}",
                levelReached = (profileDao.getProfileOnce()?.level ?: 1),
                rewardName = "${outcome.boxName}: ${outcome.rewardName}",
                rarity = outcome.rarity.name,
                description = outcome.rewardDescription,
                valueText = outcome.item?.let { "${it.baseValue} SL Coins" } ?: "${outcome.bonusCoins} SL Coins",
                receivedDate = today,
                timestampEpochMs = nowMs
            )
        )

        return Result.success(outcome to progression)
    }

    suspend fun useItem(itemId: String, nowMs: Long = System.currentTimeMillis()): Result<Pair<String, ProgressionResult>> {
        val item = inventoryDao.getItemOnce(itemId)
            ?: return Result.failure(IllegalStateException("Item not found."))
        if (!item.isUsable || item.quantity <= 0) {
            return Result.failure(IllegalStateException("Item cannot be used."))
        }

        val today = DateUtils.todayKey(nowMs)
        var message: String
        var progression = ProgressionResult(emptyList(), emptyList())

        when (item.effectTag) {
            "GRANT_EXP_25" -> {
                progression = grantExpAndCoins(25, 0, today, nowMs)
                message = "Consumed ${item.name}. Gained +25 EXP!"
            }
            "GRANT_EXP_50" -> {
                progression = grantExpAndCoins(50, 0, today, nowMs)
                message = "Absorbed ${item.name}. Gained +50 EXP!"
            }
            "CRYSTAL_TOOL_BOOST" -> {
                progression = grantExpAndCoins(40, 15, today, nowMs)
                message = "Crystal Tool activated! Gained +40 EXP & +15 SL Coins."
            }
            "TELEPORT_ESCAPE" -> {
                val activePenalty = penaltyDao.getPenaltiesForDateOnce(today).firstOrNull { !it.isCompleted }
                if (activePenalty != null) {
                    penaltyDao.upsert(activePenalty.copy(isCompleted = true, completedDate = today))
                    progression = grantExpAndCoins(35, 0, today, nowMs)
                    message = "Instant Teleport Stone cleared '${activePenalty.title}' & granted +35 EXP!"
                } else {
                    progression = grantExpAndCoins(35, 10, today, nowMs)
                    message = "Instant Teleport Stone channeled! Gained +35 EXP & +10 SL Coins."
                }
            }
            "KEY_SILVER" -> {
                progression = grantExpAndCoins(20, 45, today, nowMs)
                message = "Silver Key unlocked a vault cache: +45 SL Coins & +20 EXP!"
            }
            "KEY_GOLD" -> {
                progression = grantExpAndCoins(35, 90, today, nowMs)
                message = "Gold Key unlocked a vault cache: +90 SL Coins & +35 EXP!"
            }
            "KEY_DIAMOND" -> {
                progression = grantExpAndCoins(50, 140, today, nowMs)
                message = "Diamond Key unlocked a vault cache: +140 SL Coins & +50 EXP!"
            }
            "KEY_CRYSTAL" -> {
                progression = grantExpAndCoins(80, 220, today, nowMs)
                message = "Crystal Key unlocked a sovereign vault: +220 SL Coins & +80 EXP!"
            }
            "MYSTERY_BOX" -> {
                val bonusCoins = Random.nextInt(40, 101)
                progression = grantExpAndCoins(15, bonusCoins, today, nowMs)
                message = "Mystery Crystal shattered! Received $bonusCoins SL Coins & +15 EXP."
            }
            "WORKOUT_REDUCTION_1",
            "WORKOUT_REDUCTION",
            "WORKOUT_REDUCTION_EXP",
            "WORKOUT_REDUCTION_COIN" -> {
                val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
                val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                if (log.isSubmitted) {
                    return Result.failure(IllegalStateException("Today's mission is already submitted."))
                }
                if (log.workoutReducedBy > 0 || profile.workoutReductionActiveDate == today) {
                    return Result.failure(IllegalStateException("Workout Reduction Pass is already active today."))
                }
                val reductionAmount = if (item.effectTag == "WORKOUT_REDUCTION_1") 1 else 2
                logDao.upsert(log.copy(workoutReducedBy = reductionAmount))
                profileDao.upsertProfile(
                    profile.copy(workoutReductionActiveDate = today, workoutReductionCount = reductionAmount)
                )
                val targetRemaining = (5 - reductionAmount).coerceAtLeast(3)
                message = when (item.effectTag) {
                    "WORKOUT_REDUCTION_1" ->
                        "Light Reduction Pass active! Today's core requirement reduced by 1 (to $targetRemaining/5)."
                    "WORKOUT_REDUCTION_EXP" -> {
                        progression = grantExpAndCoins(15, 0, today, nowMs)
                        "Focus Trim Pass active! Core requirement reduced to $targetRemaining/5 & gained +15 EXP!"
                    }
                    "WORKOUT_REDUCTION_COIN" -> {
                        progression = grantExpAndCoins(0, 25, today, nowMs)
                        "Rebate Reduction Pass active! Core requirement reduced to $targetRemaining/5 & refunded +25 SL Coins!"
                    }
                    else ->
                        "Workout Reduction Pass active! Today's core requirement reduced to $targetRemaining/5."
                }
            }
            "WORKOUT_PROTECTION",
            "WORKOUT_PROTECTION_COIN",
            "WORKOUT_PROTECTION_EXP",
            "WORKOUT_PROTECTION_EXP_40" -> {
                val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
                val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                if (log.isSubmitted) {
                    return Result.failure(IllegalStateException("Today's mission is already submitted."))
                }
                if (log.isWorkoutProtected || profile.workoutProtectionActiveDate == today) {
                    return Result.failure(IllegalStateException("Workout Protection is already active today."))
                }
                logDao.upsert(log.copy(isWorkoutProtected = true))
                profileDao.upsertProfile(profile.copy(workoutProtectionActiveDate = today))
                message = when (item.effectTag) {
                    "WORKOUT_PROTECTION_COIN" -> {
                        progression = grantExpAndCoins(0, 20, today, nowMs)
                        "Safeguard Shield activated! Protected from workout penalties today & refunded +20 SL Coins."
                    }
                    "WORKOUT_PROTECTION_EXP" -> {
                        progression = grantExpAndCoins(25, 0, today, nowMs)
                        "Vitality Shield activated! Protected from workout penalties today & gained +25 EXP."
                    }
                    "WORKOUT_PROTECTION_EXP_40" -> {
                        progression = grantExpAndCoins(40, 0, today, nowMs)
                        "Surge Shield activated! Protected from workout penalties today & gained +40 EXP."
                    }
                    else ->
                        "Workout Protection activated! You are shielded from workout penalties today."
                }
            }
            "NO_PENALTY_TODAY" -> {
                val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
                if (log.isPenaltyProtected) {
                    return Result.failure(IllegalStateException("Today is already protected from penalties."))
                }
                logDao.upsert(log.copy(isPenaltyProtected = true))
                message = "One Day No Penalty activated for today!"
            }
            "SHORT_PENALTY" -> {
                val activePenalties = penaltyDao.getPenaltiesForDateOnce(today).filter { !it.isCompleted && !it.isShortened }
                val target = activePenalties.firstOrNull()
                    ?: return Result.failure(IllegalStateException("No eligible active penalty today to shorten."))
                penaltyDao.upsert(
                    target.copy(
                        title = "Short Reset: ${target.title}",
                        description = "Short Penalty applied: Take 5 calm minutes for light breathing & gentle stretching.",
                        isShortened = true,
                        penaltyType = "TASK",
                        coinCost = 0,
                        requiredItemId = "",
                        requiredItemName = ""
                    )
                )
                message = "Penalty replaced with a 5-minute safe reset."
            }
            "RECOVERY_DAY" -> {
                val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
                if (log.isRecoveryDay) {
                    return Result.failure(IllegalStateException("Today is already designated as a Recovery Day."))
                }
                logDao.upsert(log.copy(isRecoveryDay = true, isPenaltyProtected = true))
                message = "Recovery Day activated! Rest and recover without penalty."
            }
            "MYSTERY_FOOD_TREAT" -> {
                val foodPool = RpgCatalog.shopProducts.mapNotNull { product ->
                    val tpl = product.rewardItemTemplate
                    if (product.category == ShopCategory.FOOD_SHOP && tpl != null && tpl.effectTag != "MYSTERY_FOOD_TREAT") {
                        tpl
                    } else {
                        null
                    }
                }
                val rolled = if (foodPool.isNotEmpty()) {
                    foodPool[Random.nextInt(foodPool.size)]
                } else {
                    null
                }
                if (rolled != null) {
                    addItemToInventory(rolled.copy(quantity = 1))
                }
                progression = grantExpAndCoins(10, 0, today, nowMs)
                message = if (rolled != null) {
                    "Mystery Food Reward unlocked '${rolled.name}' (stored in Inventory) & +10 EXP!"
                } else {
                    "Mystery Food Reward redeemed! Gained +10 EXP."
                }
            }
            "TEA_TREAT",
            "DRINK_TREAT",
            "BREW_TREAT",
            "SNACK_TREAT",
            "SWEET_TREAT",
            "ICE_CREAM_TREAT",
            "JUNK_TREAT",
            "DESSERT_TREAT",
            "BREAKFAST_TREAT",
            "SPECIAL_MEAL_TREAT",
            "PREMIUM_FOOD_TREAT" -> {
                message = "Redeemed ${item.name}! Enjoy your optional well-earned reward."
            }
            else -> {
                message = "Used ${item.name}."
            }
        }

        decrementOrRemoveItem(item)
        return Result.success(message to progression)
    }

    /**
     * Sells 1 unit of an owned item at its deterministic fixed midpoint price inside an atomic transaction.
     */
    suspend fun sellItemFixed(itemId: String): Result<Pair<String, Int>> {
        return economyMutex.withLock {
            var transactionError: String? = null
            var soldName = ""
            var payout = 0

            db.withTransaction {
                val item = inventoryDao.getItemOnce(itemId)
                if (item == null || item.quantity <= 0) {
                    transactionError = "You do not currently own this item."
                    return@withTransaction
                }
                if (item.isEquipped) {
                    transactionError = "Unequip ${item.name} before selling."
                    return@withTransaction
                }
                if (item.isLocked || !item.isSellable) {
                    transactionError = "${item.name} is restricted and cannot be sold."
                    return@withTransaction
                }

                payout = RpgCalculations.fixedSellPrice(item.minSellPrice, item.maxSellPrice)
                soldName = item.name
                val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                profileDao.upsertProfile(profile.copy(slCoins = profile.slCoins + payout))
                decrementOrRemoveItem(item)
            }

            if (transactionError != null) {
                Result.failure(IllegalStateException(transactionError))
            } else {
                Result.success("Sold $soldName for $payout SL Coins." to payout)
            }
        }
    }

    suspend fun sellItem(itemId: String, offeredPrice: Int): Result<String> {
        if (offeredPrice <= 0) {
            return Result.failure(IllegalStateException("Invalid sale price."))
        }
        return economyMutex.withLock {
            var transactionError: String? = null
            var soldName = ""

            db.withTransaction {
                val item = inventoryDao.getItemOnce(itemId)
                if (item == null || item.quantity <= 0) {
                    transactionError = "Item not found."
                    return@withTransaction
                }
                if (item.isEquipped) {
                    transactionError = "Unequip ${item.name} before selling."
                    return@withTransaction
                }
                if (item.isLocked || !item.isSellable) {
                    transactionError = "${item.name} is locked and cannot be sold."
                    return@withTransaction
                }
                val safePrice = offeredPrice.coerceIn(
                    item.minSellPrice.coerceAtLeast(1),
                    item.maxSellPrice.coerceAtLeast(item.minSellPrice.coerceAtLeast(1))
                )
                soldName = item.name
                val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
                profileDao.upsertProfile(profile.copy(slCoins = profile.slCoins + safePrice))
                decrementOrRemoveItem(item)
            }

            if (transactionError != null) {
                Result.failure(IllegalStateException(transactionError))
            } else {
                Result.success("Sold $soldName for $offeredPrice SL Coins.")
            }
        }
    }

    // --- Part 7 & Part 9: Configurable Rank Thresholds & Settings ---
    suspend fun updateRankThreshold(threshold: RankThresholdEntity) {
        rankThresholdDao.upsert(threshold)
        evaluateAndApplyRankUps(DateUtils.todayKey(), System.currentTimeMillis())
    }

    suspend fun resetDefaultRankThresholds() {
        RpgCatalog.defaultRankThresholds().forEach { rankThresholdDao.upsert(it) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(soundEnabled = enabled))
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(notificationsEnabled = enabled))
    }

    suspend fun setThemeAccent(themeKey: String) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(themeAccent = themeKey))
    }

    suspend fun setDobPrivacyMasked(masked: Boolean) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(showDobPrivacyMasked = masked))
    }

    suspend fun setAutoEvalHours(hours: Int) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(dailyMissionAutoEvalHours = hours.coerceIn(12, 48)))
    }

    private suspend fun addItemToInventory(template: InventoryItemEntity) {
        val existing = inventoryDao.getItemOnce(template.itemId)
        if (existing != null) {
            inventoryDao.upsert(existing.copy(quantity = existing.quantity + template.quantity))
        } else {
            inventoryDao.upsert(template)
        }
    }

    private suspend fun decrementOrRemoveItem(item: InventoryItemEntity) {
        if (item.quantity <= 1) {
            inventoryDao.deleteById(item.itemId)
        } else {
            inventoryDao.upsert(item.copy(quantity = item.quantity - 1))
        }
    }

    private suspend fun grantExpAndCoins(
        addedExp: Int,
        addedCoins: Int,
        dateKey: String,
        nowMs: Long,
        incrementStreak: Boolean = false,
        incrementMissionCount: Boolean = false
    ): ProgressionResult {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        val progress = RpgCalculations.applyExp(profile.level, profile.currentExp, addedExp)
        var extraCoinsFromLevelUp = 0
        val celebrations = mutableListOf<LevelUpCelebrationEvent>()

        for (newLvl in progress.levelsGained) {
            val pool = RpgCatalog.levelUpRewardPool
            val reward = pool[Random.nextInt(pool.size)]
            if (reward.coinBonus > 0) {
                extraCoinsFromLevelUp += reward.coinBonus
            }
            if (reward.itemTemplate != null) {
                addItemToInventory(reward.itemTemplate)
            }
            rewardDao.insert(
                RewardHistoryEntity(
                    id = "rw_${newLvl}_${UUID.randomUUID()}",
                    levelReached = newLvl,
                    rewardName = reward.name,
                    rarity = reward.rarity.name,
                    description = reward.description,
                    valueText = reward.valueText,
                    receivedDate = dateKey,
                    timestampEpochMs = nowMs
                )
            )
            celebrations.add(
                LevelUpCelebrationEvent(
                    newLevel = newLvl,
                    rewardName = reward.name,
                    rewardRarity = reward.rarity.label,
                    rewardDescription = reward.description,
                    valueText = reward.valueText
                )
            )
        }

        val updatedProfile = profile.copy(
            level = progress.newLevel,
            currentExp = progress.remainingExp,
            totalExpEarned = profile.totalExpEarned + addedExp.coerceAtLeast(0),
            slCoins = profile.slCoins + addedCoins + extraCoinsFromLevelUp,
            activeStreakDays = if (incrementStreak) profile.activeStreakDays + 1 else profile.activeStreakDays,
            totalMissionsCompleted = if (incrementMissionCount) profile.totalMissionsCompleted + 1 else profile.totalMissionsCompleted
        )
        profileDao.upsertProfile(updatedProfile)

        val rankUps = evaluateAndApplyRankUps(dateKey, nowMs)
        return ProgressionResult(levelUps = celebrations, rankUps = rankUps)
    }

    private suspend fun evaluateAndApplyRankUps(dateKey: String, nowMs: Long): List<RankUpCelebrationEvent> {
        val profile = profileDao.getProfileOnce() ?: return emptyList()
        val thresholds = rankThresholdDao.getThresholdsOnce().ifEmpty { RpgCatalog.defaultRankThresholds() }
        val targetRankCode = RpgCalculations.evaluateHighestEligibleRank(
            level = profile.level,
            totalExpEarned = profile.totalExpEarned,
            missionsCompleted = profile.totalMissionsCompleted,
            thresholds = thresholds
        )

        val currentOrder = RpgCatalog.rankSpecForCode(profile.currentRankCode).sortOrder
        val targetOrder = RpgCatalog.rankSpecForCode(targetRankCode).sortOrder
        if (targetOrder <= currentOrder) return emptyList()

        val rankUps = mutableListOf<RankUpCelebrationEvent>()
        var bonusCoins = 0
        for (spec in RpgCatalog.hunterRanks) {
            if (spec.sortOrder in (currentOrder + 1)..targetOrder) {
                if (rankHistoryDao.getByRankCodeOnce(spec.code) == null) {
                    if (spec.rewardCoins > 0) bonusCoins += spec.rewardCoins
                    if (spec.rewardItem != null) addItemToInventory(spec.rewardItem)
                    rankHistoryDao.insertIgnore(
                        RankHistoryEntity(
                            id = "rank_${spec.code}",
                            rankCode = spec.code,
                            rankTitle = spec.title,
                            rewardName = spec.rewardName,
                            achievedDate = dateKey,
                            timestampEpochMs = nowMs
                        )
                    )
                    rankUps.add(
                        RankUpCelebrationEvent(
                            newRankCode = spec.code,
                            newRankTitle = spec.title,
                            rewardName = spec.rewardName
                        )
                    )
                }
            }
        }

        val latest = profileDao.getProfileOnce() ?: profile
        profileDao.upsertProfile(
            latest.copy(
                currentRankCode = targetRankCode,
                slCoins = latest.slCoins + bonusCoins
            )
        )
        return rankUps
    }
}
