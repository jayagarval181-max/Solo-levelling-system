package com.example.data

import com.example.data.local.ActiveMissionEntity
import com.example.data.local.DailyExerciseEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.PenaltyEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RewardHistoryEntity
import com.example.data.local.ShopPurchaseEntity
import com.example.data.local.SystemDatabase
import com.example.data.local.UnlockedExtraExerciseEntity
import com.example.domain.RandomMissionTemplate
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import com.example.domain.ShopCategory
import com.example.domain.ShopProduct
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

data class DailySubmitSummary(
    val expEarned: Int,
    val coinsEarned: Int,
    val penaltyGenerated: PenaltyEntity?,
    val levelUps: List<LevelUpCelebrationEvent>,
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

    suspend fun ensureInitializedAndEvaluate(nowMs: Long = System.currentTimeMillis()): List<PenaltyEntity> {
        val today = DateUtils.todayKey(nowMs)

        // 1. Seed player profile & starter inventory on first launch
        var profile = profileDao.getProfileOnce()
        if (profile == null) {
            profile = PlayerProfileEntity()
            profileDao.upsertProfile(profile)
            RpgCatalog.starterInventory.forEach { inventoryDao.upsert(it) }
        }

        // 2. Seed today's log if missing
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

        // 3. Seed today's 5 core exercises + any unlocked extras (INSERT IGNORE preserves completion)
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

        // 4. Auto-evaluate unsubmitted logs older than 24 hours
        val autoGeneratedPenalties = mutableListOf<PenaltyEntity>()
        val unsubmitted = logDao.getUnsubmittedLogsOnce()
        for (oldLog in unsubmitted) {
            if (oldLog.date < today && DateUtils.hasElapsedHours(oldLog.createdAtEpochMs, 24, nowMs)) {
                val exercises = exerciseDao.getExercisesForDateOnce(oldLog.date)
                val eval = RpgCalculations.evaluateDailyReport(oldLog.date, exercises, oldLog, nowMs)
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
            }
        }

        // 5. Prune history older than 15 days WITHOUT touching inventory, profile, or rewards
        val cutoff = DateUtils.daysAgoKey(15, nowMs)
        logDao.deleteOlderThan(cutoff)
        exerciseDao.deleteOlderThan(cutoff)
        penaltyDao.deleteCompletedOlderThan(cutoff)
        missionDao.deleteCompletedOlderThan(cutoff)

        return autoGeneratedPenalties
    }

    suspend fun toggleExerciseCompleted(exerciseId: String, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today)
        if (log?.isSubmitted == true) return
        val list = exerciseDao.getExercisesForDateOnce(today)
        val target = list.firstOrNull { it.id == exerciseId } ?: return
        exerciseDao.upsert(target.copy(isCompleted = !target.isCompleted))
    }

    suspend fun addWater(deltaMl: Int, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return
        val updated = (log.waterIntakeMl + deltaMl).coerceIn(0, 6000)
        logDao.upsert(log.copy(waterIntakeMl = updated))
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
            logDao.upsert(log.copy(waterTargetMl = safeTarget))
        }
    }

    suspend fun updateHabitStatus(status: String, note: String, nowMs: Long = System.currentTimeMillis()) {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return
        logDao.upsert(log.copy(habitStatus = status, habitNote = note))
    }

    suspend fun submitDailyMission(nowMs: Long = System.currentTimeMillis()): DailySubmitSummary? {
        val today = DateUtils.todayKey(nowMs)
        val log = logDao.getLogForDateOnce(today) ?: DailyLogEntity(date = today)
        if (log.isSubmitted) return null

        val exercises = exerciseDao.getExercisesForDateOnce(today)
        val eval = RpgCalculations.evaluateDailyReport(today, exercises, log, nowMs)

        val levelUps = grantExpAndCoins(
            addedExp = eval.expEarned,
            addedCoins = eval.coinsEarned,
            dateKey = today,
            nowMs = nowMs,
            incrementStreak = eval.allRequirementsMet
        )

        val rewardsSummary = levelUps.joinToString(", ") { "Lv.${it.newLevel}: ${it.rewardName}" }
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
        }

        return DailySubmitSummary(
            expEarned = eval.expEarned,
            coinsEarned = eval.coinsEarned,
            penaltyGenerated = eval.penalty,
            levelUps = levelUps,
            allRequirementsMet = eval.allRequirementsMet
        )
    }

    suspend fun completePenalty(penaltyId: String, nowMs: Long = System.currentTimeMillis()): Pair<PenaltyEntity, List<LevelUpCelebrationEvent>>? {
        val penalty = penaltyDao.getByIdOnce(penaltyId) ?: return null
        if (penalty.isCompleted) return null
        val today = DateUtils.todayKey(nowMs)
        val completed = penalty.copy(isCompleted = true, completedDate = today)
        penaltyDao.upsert(completed)

        val levelUps = grantExpAndCoins(
            addedExp = penalty.expReward,
            addedCoins = 10,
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
                dailyCoinsEarned = log.dailyCoinsEarned + 10,
                penaltiesCompletedSummary = combinedCompleted
            )
        )
        return completed to levelUps
    }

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

    suspend fun completeActiveMission(missionId: String, nowMs: Long = System.currentTimeMillis()): Pair<ActiveMissionEntity, List<LevelUpCelebrationEvent>>? {
        val mission = missionDao.getMissionOnce(missionId) ?: return null
        if (mission.isCompleted) return null
        val done = mission.copy(isCompleted = true)
        missionDao.upsert(done)

        val today = DateUtils.todayKey(nowMs)
        val levelUps = grantExpAndCoins(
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
        return done to levelUps
    }

    suspend fun purchaseProduct(product: ShopProduct, nowMs: Long = System.currentTimeMillis()): Result<String> {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        if (profile.slCoins < product.price) {
            return Result.failure(IllegalStateException("Insufficient SL Coins. Need ${product.price}, have ${profile.slCoins}."))
        }

        if (product.category == ShopCategory.EXTRA_EXERCISE && product.extraExerciseKey != null) {
            val existingExtras = unlockedDao.getUnlockedOnce()
            if (existingExtras.any { it.exerciseKey == product.extraExerciseKey }) {
                return Result.failure(IllegalStateException("${product.name} is already unlocked."))
            }
        }

        val updatedCoins = profile.slCoins - product.price
        var updatedProfile = profile.copy(slCoins = updatedCoins)
        val today = DateUtils.todayKey(nowMs)

        val resultMessage = when (product.category) {
            ShopCategory.REST -> {
                val endMs = nowMs + product.durationMinutes * 60_000L
                updatedProfile = updatedProfile.copy(
                    activeRestEndEpochMs = endMs,
                    activeRestTitle = product.name
                )
                "${product.name} activated. Rest timer started."
            }
            ShopCategory.EXTRA_EXERCISE -> {
                val key = product.extraExerciseKey!!
                val details = product.extraExerciseDetails ?: "3 sets • Controlled form"
                unlockedDao.insertIgnore(
                    UnlockedExtraExerciseEntity(
                        exerciseKey = key,
                        name = product.name,
                        details = details,
                        expReward = product.extraExerciseExp,
                        purchasedAtEpochMs = nowMs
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
                "${product.name} unlocked and added to today's Daily Mission."
            }
            ShopCategory.FOOD_DRINK, ShopCategory.SPECIAL -> {
                val template = product.rewardItemTemplate
                if (template != null) {
                    addItemToInventory(template)
                }
                "${product.name} stored in your Inventory."
            }
            ShopCategory.SELL -> ""
        }

        profileDao.upsertProfile(updatedProfile)
        purchaseDao.insert(
            ShopPurchaseEntity(
                id = "shop_${UUID.randomUUID()}",
                productId = product.id,
                productName = product.name,
                category = product.category.name,
                pricePaid = product.price,
                purchasedDate = today,
                timestampEpochMs = nowMs
            )
        )
        return Result.success(resultMessage)
    }

    suspend fun clearRestTimer() {
        val profile = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(profile.copy(activeRestEndEpochMs = 0L, activeRestTitle = ""))
    }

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

    suspend fun useItem(itemId: String, nowMs: Long = System.currentTimeMillis()): Result<Pair<String, List<LevelUpCelebrationEvent>>> {
        val item = inventoryDao.getItemOnce(itemId)
            ?: return Result.failure(IllegalStateException("Item not found."))
        if (!item.isUsable || item.quantity <= 0) {
            return Result.failure(IllegalStateException("Item cannot be used."))
        }

        val today = DateUtils.todayKey(nowMs)
        var message: String
        var levelUps = emptyList<LevelUpCelebrationEvent>()

        when (item.effectTag) {
            "GRANT_EXP_25" -> {
                levelUps = grantExpAndCoins(25, 0, today, nowMs)
                message = "Consumed ${item.name}. Gained +25 EXP!"
            }
            "GRANT_EXP_50" -> {
                levelUps = grantExpAndCoins(50, 0, today, nowMs)
                message = "Absorbed ${item.name}. Gained +50 EXP!"
            }
            "MYSTERY_BOX" -> {
                val bonusCoins = Random.nextInt(40, 101)
                grantExpAndCoins(15, bonusCoins, today, nowMs)
                message = "Mystery Crystal shattered! Received $bonusCoins SL Coins & +15 EXP."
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
                        isShortened = true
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
            "TEA_TREAT", "SWEET_TREAT", "BREW_TREAT" -> {
                message = "Redeemed ${item.name}! Enjoy your well-earned break."
            }
            else -> {
                message = "Used ${item.name}."
            }
        }

        decrementOrRemoveItem(item)
        return Result.success(message to levelUps)
    }

    suspend fun sellItem(itemId: String, offeredPrice: Int): Result<String> {
        val item = inventoryDao.getItemOnce(itemId)
            ?: return Result.failure(IllegalStateException("Item not found."))
        if (item.isEquipped) {
            return Result.failure(IllegalStateException("Unequip ${item.name} before selling."))
        }
        if (item.isLocked || !item.isSellable) {
            return Result.failure(IllegalStateException("${item.name} is locked and cannot be sold."))
        }

        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(slCoins = profile.slCoins + offeredPrice))
        decrementOrRemoveItem(item)
        return Result.success("Sold ${item.name} for $offeredPrice SL Coins.")
    }

    suspend fun updatePlayerName(name: String) {
        val trimmed = name.trim().take(24)
        if (trimmed.isEmpty()) return
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(playerName = trimmed))
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsertProfile(profile.copy(soundEnabled = enabled))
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
    ): List<LevelUpCelebrationEvent> {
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

        profileDao.upsertProfile(
            profile.copy(
                level = progress.newLevel,
                currentExp = progress.remainingExp,
                slCoins = profile.slCoins + addedCoins + extraCoinsFromLevelUp,
                activeStreakDays = if (incrementStreak) profile.activeStreakDays + 1 else profile.activeStreakDays,
                totalMissionsCompleted = if (incrementMissionCount) profile.totalMissionsCompleted + 1 else profile.totalMissionsCompleted
            )
        )
        return celebrations
    }
}
