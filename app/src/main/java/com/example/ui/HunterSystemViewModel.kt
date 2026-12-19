package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SystemSound
import com.example.audio.SystemSoundEngine
import com.example.data.LevelUpCelebrationEvent
import com.example.data.ProgressionResult
import com.example.data.RankUpCelebrationEvent
import com.example.data.SystemNotificationEvent
import com.example.data.SystemRepository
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
import com.example.domain.BodyViewSide
import com.example.domain.HabitType
import com.example.domain.HunterRankSpec
import com.example.domain.LootBoxOutcome
import com.example.domain.Phase2Rules
import com.example.domain.RandomMissionTemplate
import com.example.domain.RpgCalculations
import com.example.domain.RpgCatalog
import com.example.domain.ShopProduct
import com.example.ui.components.ActionEffectEvent
import com.example.ui.components.ActionEffectType
import com.example.util.DateUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SellOfferState(
    val item: InventoryItemEntity,
    val offeredPrice: Int
)

data class PenaltyConfirmState(
    val penalty: PenaltyEntity,
    val useAlternativeTask: Boolean
)

data class HunterSystemUiState(
    val isLoaded: Boolean = false,
    val todayDateKey: String = DateUtils.todayKey(),
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val expRequiredForNextLevel: Int = 100,
    val currentRankSpec: HunterRankSpec = RpgCatalog.hunterRanks.first(),
    val nextRankSpec: HunterRankSpec? = RpgCatalog.hunterRanks.getOrNull(1),
    val rankThresholds: List<RankThresholdEntity> = RpgCatalog.defaultRankThresholds(),
    val rankHistory: List<RankHistoryEntity> = emptyList(),
    val loginClaimsCurrentCycle: List<DailyLoginClaimEntity> = emptyList(),
    val canClaimDailyLoginToday: Boolean = true,
    val todayExercises: List<DailyExerciseEntity> = emptyList(),
    val todayLog: DailyLogEntity = DailyLogEntity(date = DateUtils.todayKey()),
    val penalties: List<PenaltyEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val activeMissions: List<ActiveMissionEntity> = emptyList(),
    val unlockedExtras: List<UnlockedExtraExerciseEntity> = emptyList(),
    val rewardHistory: List<RewardHistoryEntity> = emptyList(),
    val shopPurchases: List<ShopPurchaseEntity> = emptyList(),
    val activityHistory15Days: List<DailyLogEntity> = emptyList(),
    val restRemainingSeconds: Int = 0,
    val mobileTimeRemainingSeconds: Int = 0,
    val activeNotification: SystemNotificationEvent? = null,
    val pendingRandomMission: RandomMissionTemplate? = null,
    val pendingPurchase: ShopProduct? = null,
    val pendingSellOffer: SellOfferState? = null,
    val pendingPenaltyConfirm: PenaltyConfirmState? = null,
    val pendingSubmitConfirm: Boolean = false,
    val levelUpCelebration: LevelUpCelebrationEvent? = null,
    val rankUpCelebration: RankUpCelebrationEvent? = null,
    val lootBoxReveal: LootBoxOutcome? = null,
    val showAwakeningAnimation: Boolean = false,
    val showLootBoxProbabilities: Boolean = false,
    val activeActionEffect: ActionEffectEvent? = null,
    // V3 Body Progress Module State
    val bodyPartStates: List<BodyPartStateEntity> = emptyList(),
    val workoutMappings: List<WorkoutRegionMappingEntity> = emptyList(),
    val bodyProgressEvents: List<BodyProgressEventEntity> = emptyList(),
    val body30DaySnapshots: List<BodyDailySnapshotEntity> = emptyList(),
    val overallProgressEvents: List<OverallProgressEventEntity> = emptyList(),
    val bodyMilestones: List<BodyMilestoneEntity> = emptyList(),
    val selectedBodyRegion: BodyRegion = BodyRegion.CHEST,
    val bodyViewSide: BodyViewSide = BodyViewSide.FRONT,
    val bodyProgressError: String? = null,
    // V4.0 Economy Transaction Lock
    val isEconomyBusy: Boolean = false,
    // V4.0 Phase 2 State
    val customWorkouts: List<CustomWorkoutItemEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitOccurrences: List<HabitOccurrenceEntity> = emptyList(),
    val marketPriceState: MarketPriceStateEntity = MarketPriceStateEntity(),
    val marketPriceHistory: List<MarketPriceHistoryEntity> = emptyList(),
    val advancedPenalties: List<AdvancedPenaltyEntity> = emptyList(),
    val storeLockRemainingMs: Long = 0L
) {
    val activePenaltyCount: Int
        get() = penalties.count { !it.isCompleted } + advancedPenalties.count { it.status == "ACTIVE" }
    val pendingRandomMissionCount: Int get() = activeMissions.count { !it.isCompleted }
    val overallHunterPoints: Int get() = overallProgressEvents.sumOf { it.points }
    val unclaimedBodyMilestonesCount: Int get() = bodyMilestones.count { !it.isClaimed }
    val displayFullName: String
        get() = if (profile.firstName.isNotBlank() && profile.surname.isNotBlank()) {
            "${profile.firstName} ${profile.surname}"
        } else {
            profile.playerName
        }
}

private data class CoreSnapshot(
    val profile: PlayerProfileEntity,
    val exercises: List<DailyExerciseEntity>,
    val todayLog: DailyLogEntity,
    val penalties: List<PenaltyEntity>,
    val inventory: List<InventoryItemEntity>
)

private data class SecondarySnapshot(
    val activeMissions: List<ActiveMissionEntity>,
    val unlockedExtras: List<UnlockedExtraExerciseEntity>,
    val rewards: List<RewardHistoryEntity>,
    val purchases: List<ShopPurchaseEntity>,
    val history: List<DailyLogEntity>
)

private data class V2Snapshot(
    val rankThresholds: List<RankThresholdEntity>,
    val rankHistory: List<RankHistoryEntity>,
    val loginClaims: List<DailyLoginClaimEntity>
)

private data class BodyMapSubSnapshot(
    val partStates: List<BodyPartStateEntity>,
    val mappings: List<WorkoutRegionMappingEntity>,
    val events: List<BodyProgressEventEntity>
)

private data class BodyOverallSubSnapshot(
    val snapshots: List<BodyDailySnapshotEntity>,
    val overallEvents: List<OverallProgressEventEntity>,
    val milestones: List<BodyMilestoneEntity>,
    val error: String?
)

private data class BodyProgressSnapshot(
    val partStates: List<BodyPartStateEntity>,
    val mappings: List<WorkoutRegionMappingEntity>,
    val events: List<BodyProgressEventEntity>,
    val snapshots: List<BodyDailySnapshotEntity>,
    val overallEvents: List<OverallProgressEventEntity>,
    val milestones: List<BodyMilestoneEntity>,
    val error: String?
)

private data class Phase2Snapshot(
    val customWorkouts: List<CustomWorkoutItemEntity>,
    val habits: List<HabitEntity>,
    val occurrences: List<HabitOccurrenceEntity>,
    val marketState: MarketPriceStateEntity,
    val marketHistory: List<MarketPriceHistoryEntity>,
    val advancedPenalties: List<AdvancedPenaltyEntity>
)

private data class EphemeralUiState(
    val isInitialized: Boolean = false,
    val restRemainingSeconds: Int = 0,
    val mobileTimeRemainingSeconds: Int = 0,
    val storeLockRemainingMs: Long = 0L,
    val activeNotification: SystemNotificationEvent? = null,
    val pendingRandomMission: RandomMissionTemplate? = null,
    val pendingPurchase: ShopProduct? = null,
    val pendingSellOffer: SellOfferState? = null,
    val pendingPenaltyConfirm: PenaltyConfirmState? = null,
    val pendingSubmitConfirm: Boolean = false,
    val levelUpCelebration: LevelUpCelebrationEvent? = null,
    val rankUpCelebration: RankUpCelebrationEvent? = null,
    val lootBoxReveal: LootBoxOutcome? = null,
    val showAwakeningAnimation: Boolean = false,
    val showLootBoxProbabilities: Boolean = false,
    val activeActionEffect: ActionEffectEvent? = null,
    val selectedBodyRegion: BodyRegion = BodyRegion.CHEST,
    val bodyViewSide: BodyViewSide = BodyViewSide.FRONT,
    val isEconomyBusy: Boolean = false
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HunterSystemViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SystemRepository(SystemDatabase.getInstance(application))
    private val soundEngine = SystemSoundEngine()

    private val ephemeralState = MutableStateFlow(EphemeralUiState())
    private val todayKey = DateUtils.todayKey()

    private val profileFlow = repository.observeProfile()

    private val coreSnapshotFlow = combine(
        profileFlow,
        repository.observeTodayExercises(todayKey),
        repository.observeTodayLog(todayKey),
        repository.observeAllPenalties(),
        repository.observeInventory()
    ) { profile, exercises, todayLog, penalties, inventory ->
        CoreSnapshot(profile, exercises, todayLog, penalties, inventory)
    }

    private val secondarySnapshotFlow = combine(
        repository.observeActiveMissions(),
        repository.observeUnlockedExtras(),
        repository.observeRewardHistory(),
        repository.observeShopPurchases(),
        repository.observeRecent15DaysHistory()
    ) { missions, extras, rewards, purchases, history ->
        SecondarySnapshot(missions, extras, rewards, purchases, history)
    }

    private val loginClaimsFlow = profileFlow.flatMapLatest { profile ->
        repository.observeLoginClaimsForCycle(profile.loginCycleNumber)
    }

    private val v2SnapshotFlow = combine(
        repository.observeRankThresholds(),
        repository.observeRankHistory(),
        loginClaimsFlow
    ) { thresholds, rankHistory, claims ->
        V2Snapshot(thresholds, rankHistory, claims)
    }

    private val bodyMapSubFlow = combine(
        repository.observeBodyPartStates(),
        repository.observeWorkoutMappings(),
        repository.observeBodyProgressEvents()
    ) { partStates, mappings, events ->
        BodyMapSubSnapshot(partStates, mappings, events)
    }

    private val bodyOverallSubFlow = combine(
        repository.observeBody30DaySnapshots(),
        repository.observeOverallProgressEvents(),
        repository.observeBodyMilestones(),
        repository.bodyProgressError
    ) { snapshots, overallEvents, milestones, error ->
        BodyOverallSubSnapshot(snapshots, overallEvents, milestones, error)
    }

    private val bodyProgressSnapshotFlow = combine(
        bodyMapSubFlow,
        bodyOverallSubFlow
    ) { mapSub, overallSub ->
        BodyProgressSnapshot(
            partStates = mapSub.partStates,
            mappings = mapSub.mappings,
            events = mapSub.events,
            snapshots = overallSub.snapshots,
            overallEvents = overallSub.overallEvents,
            milestones = overallSub.milestones,
            error = overallSub.error
        )
    }

    private val phase2HabitSubFlow = combine(
        repository.observeCustomWorkouts(),
        repository.observeHabits(),
        repository.observeHabitOccurrences()
    ) { customWorkouts, habits, occurrences ->
        Triple(customWorkouts, habits, occurrences)
    }

    private val phase2MarketSubFlow = combine(
        repository.observeMarketPriceState(),
        repository.observeMarketPriceHistory(),
        repository.observeAdvancedPenalties()
    ) { marketState, marketHistory, advPenalties ->
        Triple(marketState, marketHistory, advPenalties)
    }

    private val phase2SnapshotFlow = combine(
        phase2HabitSubFlow,
        phase2MarketSubFlow
    ) { habitSub, marketSub ->
        Phase2Snapshot(
            customWorkouts = habitSub.first,
            habits = habitSub.second,
            occurrences = habitSub.third,
            marketState = marketSub.first,
            marketHistory = marketSub.second,
            advancedPenalties = marketSub.third
        )
    }

    private val bodyAndPhase2Flow = combine(
        bodyProgressSnapshotFlow,
        phase2SnapshotFlow
    ) { body, p2 -> body to p2 }

    val uiState: StateFlow<HunterSystemUiState> = combine(
        coreSnapshotFlow,
        secondarySnapshotFlow,
        v2SnapshotFlow,
        bodyAndPhase2Flow,
        ephemeralState
    ) { core, secondary, v2, bodyAndP2, ephemeral ->
        val (body, p2) = bodyAndP2
        soundEngine.soundEnabled = core.profile.soundEnabled
        val rankSpec = RpgCatalog.rankSpecForCode(core.profile.currentRankCode)
        val nextRank = RpgCatalog.hunterRanks.firstOrNull { it.sortOrder == rankSpec.sortOrder + 1 }
        val today = DateUtils.todayKey()
        val canClaim = core.profile.lastLoginRewardDate != today &&
            v2.loginClaims.none { it.claimedDate == today }

        HunterSystemUiState(
            isLoaded = ephemeral.isInitialized,
            todayDateKey = today,
            profile = core.profile,
            expRequiredForNextLevel = RpgCalculations.expRequiredForLevel(core.profile.level),
            currentRankSpec = rankSpec,
            nextRankSpec = nextRank,
            rankThresholds = v2.rankThresholds.ifEmpty { RpgCatalog.defaultRankThresholds() },
            rankHistory = v2.rankHistory,
            loginClaimsCurrentCycle = v2.loginClaims,
            canClaimDailyLoginToday = canClaim,
            todayExercises = core.exercises,
            todayLog = core.todayLog,
            penalties = core.penalties,
            inventory = core.inventory,
            activeMissions = secondary.activeMissions,
            unlockedExtras = secondary.unlockedExtras,
            rewardHistory = secondary.rewards,
            shopPurchases = secondary.purchases,
            activityHistory15Days = secondary.history,
            restRemainingSeconds = ephemeral.restRemainingSeconds,
            mobileTimeRemainingSeconds = ephemeral.mobileTimeRemainingSeconds,
            activeNotification = ephemeral.activeNotification,
            pendingRandomMission = ephemeral.pendingRandomMission,
            pendingPurchase = ephemeral.pendingPurchase,
            pendingSellOffer = ephemeral.pendingSellOffer,
            pendingPenaltyConfirm = ephemeral.pendingPenaltyConfirm,
            pendingSubmitConfirm = ephemeral.pendingSubmitConfirm,
            levelUpCelebration = ephemeral.levelUpCelebration,
            rankUpCelebration = ephemeral.rankUpCelebration,
            lootBoxReveal = ephemeral.lootBoxReveal,
            showAwakeningAnimation = ephemeral.showAwakeningAnimation,
            showLootBoxProbabilities = ephemeral.showLootBoxProbabilities,
            activeActionEffect = ephemeral.activeActionEffect,
            bodyPartStates = body.partStates,
            workoutMappings = body.mappings,
            bodyProgressEvents = body.events,
            body30DaySnapshots = body.snapshots,
            overallProgressEvents = body.overallEvents,
            bodyMilestones = body.milestones,
            selectedBodyRegion = ephemeral.selectedBodyRegion,
            bodyViewSide = ephemeral.bodyViewSide,
            bodyProgressError = body.error,
            isEconomyBusy = ephemeral.isEconomyBusy,
            customWorkouts = p2.customWorkouts,
            habits = p2.habits,
            habitOccurrences = p2.occurrences,
            marketPriceState = p2.marketState,
            marketPriceHistory = p2.marketHistory,
            advancedPenalties = p2.advancedPenalties,
            storeLockRemainingMs = ephemeral.storeLockRemainingMs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HunterSystemUiState()
    )

    init {
        viewModelScope.launch {
            val autoPenalties = repository.ensureInitializedAndEvaluate()
            ephemeralState.value = ephemeralState.value.copy(isInitialized = true)
            if (autoPenalties.isNotEmpty()) {
                triggerActionEffect(
                    type = ActionEffectType.PENALTY_RECEIVED,
                    headline = "PENALTY GENERATED",
                    subline = autoPenalties.first().title,
                    badgeText = "AUTO-EVAL"
                )
                postNotification(
                    title = "Penalty Generated",
                    message = "Auto-evaluation complete: ${autoPenalties.first().title}",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
        viewModelScope.launch {
            repository.pendingBodyMilestones.collect { list ->
                if (list.isNotEmpty()) {
                    val milestone = repository.consumeNextBodyMilestone()
                    if (milestone != null) {
                        triggerActionEffect(
                            type = ActionEffectType.MILESTONE_OTHER,
                            headline = "MILESTONE UNLOCKED",
                            subline = milestone.title,
                            badgeText = "${milestone.milestoneValue} PTS"
                        )
                        postNotification(
                            title = "Milestone Reached: ${milestone.milestoneValue}",
                            message = "${milestone.rewardDescription} ready to claim in Body Progress!",
                            isLevelUp = true,
                            sound = SystemSound.RANK_UP
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.lastMarketAdjustmentEvent.collect { evt ->
                if (evt != null) {
                    repository.consumeMarketAdjustmentEvent()
                    postNotification(
                        title = "Market Price Adjusted (+${evt.deltaPercent}%)",
                        message = evt.reason,
                        isPenalty = true,
                        sound = SystemSound.PENALTY_NOTIFICATION
                    )
                }
            }
        }
        startTimersLoop()
    }

    private fun startTimersLoop() {
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                val profile = uiState.value.profile

                // Rest timer countdown
                val restEnd = profile.activeRestEndEpochMs
                if (restEnd > 0L) {
                    val rem = ((restEnd - now) / 1000L).toInt()
                    if (rem > 0) {
                        ephemeralState.value = ephemeralState.value.copy(restRemainingSeconds = rem)
                    } else {
                        val title = profile.activeRestTitle.ifBlank { "Rest" }
                        ephemeralState.value = ephemeralState.value.copy(restRemainingSeconds = 0)
                        repository.clearRestTimer()
                        postNotification(
                            title = "Rest Complete",
                            message = "$title timer finished. Ready to resume training.",
                            sound = SystemSound.MISSION_COMPLETED
                        )
                    }
                } else if (ephemeralState.value.restRemainingSeconds != 0) {
                    ephemeralState.value = ephemeralState.value.copy(restRemainingSeconds = 0)
                }

                // Mobile Time timer countdown
                val mobileEnd = profile.activeMobileEndEpochMs
                if (mobileEnd > 0L) {
                    val rem = ((mobileEnd - now) / 1000L).toInt()
                    if (rem > 0) {
                        ephemeralState.value = ephemeralState.value.copy(mobileTimeRemainingSeconds = rem)
                    } else {
                        ephemeralState.value = ephemeralState.value.copy(mobileTimeRemainingSeconds = 0)
                        repository.clearMobileTimer()
                        postNotification(
                            title = "Mobile Time Ended",
                            message = "Your Mobile Time allowance session has finished.",
                            sound = SystemSound.MENU_CLOSE
                        )
                    }
                } else if (ephemeralState.value.mobileTimeRemainingSeconds != 0) {
                    ephemeralState.value = ephemeralState.value.copy(mobileTimeRemainingSeconds = 0)
                }

                // Store Lock Penalty countdown & automatic expiry
                val lockEnd = uiState.value.marketPriceState.storeLockUntilEpochMs
                if (lockEnd > 0L) {
                    val remMs = lockEnd - now
                    if (remMs > 0L) {
                        ephemeralState.value = ephemeralState.value.copy(storeLockRemainingMs = remMs)
                    } else {
                        ephemeralState.value = ephemeralState.value.copy(storeLockRemainingMs = 0L)
                        val expired = repository.expireElapsedStoreLocks(now)
                        if (expired > 0) {
                            postNotification(
                                title = "Store Unlocked",
                                message = "Your temporary Store Lock penalty has expired. Purchasing is re-enabled.",
                                sound = SystemSound.MISSION_COMPLETED
                            )
                        }
                    }
                } else if (ephemeralState.value.storeLockRemainingMs != 0L) {
                    ephemeralState.value = ephemeralState.value.copy(storeLockRemainingMs = 0L)
                }

                delay(1000L)
            }
        }
    }

    fun playClick() = soundEngine.play(SystemSound.BUTTON_CLICK)
    fun playMenuOpen() = soundEngine.play(SystemSound.MENU_OPEN)
    fun playMenuClose() = soundEngine.play(SystemSound.MENU_CLOSE)

    // --- Part 2: Registration & Auth ---
    fun registerAndAwaken(firstName: String, surname: String, dob: String) {
        viewModelScope.launch {
            repository.registerPlayer(firstName, surname, dob).onSuccess {
                soundEngine.play(SystemSound.AWAKENING)
                ephemeralState.value = ephemeralState.value.copy(showAwakeningAnimation = true)
            }.onFailure { err ->
                postNotification(
                    title = "Registration Error",
                    message = err.message ?: "Please complete all fields.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun loginSavedPlayer() {
        viewModelScope.launch {
            repository.loginExistingProfile().onSuccess {
                soundEngine.play(SystemSound.AWAKENING)
                ephemeralState.value = ephemeralState.value.copy(showAwakeningAnimation = true)
            }.onFailure { err ->
                postNotification(
                    title = "Login Error",
                    message = err.message ?: "Could not log in.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun dismissAwakeningAnimation() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(showAwakeningAnimation = false)
    }

    fun logout() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        viewModelScope.launch {
            repository.logoutProfile()
        }
    }

    // --- Part 3: Daily Login Reward ---
    fun claimDailyLoginReward() {
        viewModelScope.launch {
            repository.claimDailyLoginReward().onSuccess { msg ->
                triggerActionEffect(
                    type = ActionEffectType.DAILY_LOGIN_CLAIM,
                    headline = "DAILY LOGIN CLAIMED",
                    subline = msg,
                    badgeText = "CHECK-IN"
                )
                postNotification(
                    title = "Daily Reward Claimed",
                    message = msg,
                    sound = SystemSound.DAILY_LOGIN_CLAIM
                )
            }.onFailure { err ->
                postNotification(
                    title = "Reward Unavailable",
                    message = err.message ?: "Already claimed today.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    // --- Daily Mission ---
    fun toggleExercise(exerciseId: String) {
        val targetEx = uiState.value.todayExercises.firstOrNull { it.id == exerciseId }
        if (targetEx != null && !targetEx.isCompleted) {
            soundEngine.play(SystemSound.WORKOUT_TICK)
            triggerActionEffect(
                type = ActionEffectType.WORKOUT_CHECK,
                headline = "EXERCISE COMPLETED",
                subline = targetEx.name,
                badgeText = "+${targetEx.expReward} EXP"
            )
        } else {
            soundEngine.play(SystemSound.BUTTON_CLICK)
        }
        viewModelScope.launch {
            repository.toggleExerciseCompleted(exerciseId)
        }
    }

    fun adjustWaterIntake(deltaMl: Int) {
        val oldIntake = uiState.value.todayLog.waterIntakeMl
        val target = uiState.value.profile.waterTargetMl
        val newIntake = (oldIntake + deltaMl).coerceAtLeast(0)
        if (oldIntake < target && newIntake >= target) {
            soundEngine.play(SystemSound.HYDRATION_COMPLETE)
            triggerActionEffect(
                type = ActionEffectType.HYDRATION_GOAL,
                headline = "HYDRATION TARGET REACHED",
                subline = "${newIntake} / ${target} ml logged",
                badgeText = "GOAL CLEAR"
            )
        } else {
            soundEngine.play(SystemSound.BUTTON_CLICK)
        }
        viewModelScope.launch {
            repository.addWater(deltaMl)
        }
    }

    fun adjustWaterTarget(deltaMl: Int) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        val current = uiState.value.profile.waterTargetMl
        viewModelScope.launch {
            repository.updateWaterTarget(current + deltaMl)
        }
    }

    fun updateHabit(status: String, note: String) {
        val prevStatus = uiState.value.todayLog.habitStatus
        soundEngine.play(SystemSound.BUTTON_CLICK)
        if (status != prevStatus && status != "UNRECORDED") {
            triggerActionEffect(
                type = ActionEffectType.HABIT_RECORDED,
                headline = "HABIT LOGGED",
                subline = if (note.isNotBlank()) note else "Daily habit record updated",
                badgeText = status
            )
        }
        viewModelScope.launch {
            repository.updateHabitStatus(status, note)
        }
    }

    fun requestSubmitDailyMission() {
        soundEngine.play(SystemSound.MENU_OPEN)
        ephemeralState.value = ephemeralState.value.copy(pendingSubmitConfirm = true)
    }

    fun dismissSubmitConfirm() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingSubmitConfirm = false)
    }

    fun confirmSubmitDailyMission() {
        ephemeralState.value = ephemeralState.value.copy(pendingSubmitConfirm = false)
        viewModelScope.launch {
            val summary = repository.submitDailyMission()
            if (summary == null) {
                postNotification(
                    title = "Daily Report Locked",
                    message = "Today's Daily Mission has already been submitted.",
                    sound = SystemSound.BUTTON_CLICK
                )
                return@launch
            }

            handleProgressionEvents(ProgressionResult(summary.levelUps, summary.rankUps))

            if (summary.penaltyGenerated != null) {
                triggerActionEffect(
                    type = ActionEffectType.PENALTY_RECEIVED,
                    headline = "PENALTY RECEIVED",
                    subline = summary.penaltyGenerated.title,
                    badgeText = "PENALTY"
                )
                postNotification(
                    title = "Penalty Generated",
                    message = "${summary.penaltyGenerated.title} (+${summary.expEarned} EXP, +${summary.coinsEarned} Coins)",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            } else {
                triggerActionEffect(
                    type = ActionEffectType.DAILY_WORKOUT_CLEAR,
                    headline = "WORKOUT COMPLETED",
                    subline = "Daily mission report cleared",
                    badgeText = "+${summary.expEarned} EXP • +${summary.coinsEarned} SL"
                )
                if (summary.levelUps.isEmpty() && summary.rankUps.isEmpty()) {
                    postNotification(
                        title = "Workout Completed",
                        message = "Daily Report cleared! +${summary.expEarned} EXP & +${summary.coinsEarned} SL Coins acquired.",
                        sound = SystemSound.MISSION_COMPLETED
                    )
                }
            }
        }
    }

    // --- Part 6: Penalty V2 ---
    fun requestCompletePenalty(penalty: PenaltyEntity, useAlternativeTask: Boolean = false) {
        if (penalty.penaltyType == "TASK" || useAlternativeTask) {
            executeCompletePenalty(penalty.id, useAlternativeTask)
        } else {
            soundEngine.play(SystemSound.MENU_OPEN)
            ephemeralState.value = ephemeralState.value.copy(
                pendingPenaltyConfirm = PenaltyConfirmState(penalty, useAlternativeTask)
            )
        }
    }

    fun dismissPenaltyConfirm() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingPenaltyConfirm = null)
    }

    fun confirmPenaltyAction() {
        val state = ephemeralState.value.pendingPenaltyConfirm ?: return
        ephemeralState.value = ephemeralState.value.copy(pendingPenaltyConfirm = null)
        executeCompletePenalty(state.penalty.id, state.useAlternativeTask)
    }

    private fun executeCompletePenalty(penaltyId: String, useAlternativeTask: Boolean) {
        viewModelScope.launch {
            repository.completePenalty(penaltyId, useAlternativeTask).onSuccess { (penalty, progression) ->
                triggerActionEffect(
                    type = ActionEffectType.PENALTY_CLEARED,
                    headline = "PENALTY CLEARED",
                    subline = penalty.title,
                    badgeText = "+${penalty.expReward} EXP"
                )
                handleProgressionEvents(progression)
                if (progression.levelUps.isEmpty() && progression.rankUps.isEmpty()) {
                    postNotification(
                        title = "Penalty Cleared",
                        message = "Resolved '${penalty.title}'! +${penalty.expReward} EXP acquired.",
                        sound = SystemSound.PENALTY_CLEARED
                    )
                }
            }.onFailure { err ->
                postNotification(
                    title = "Cannot Resolve Penalty",
                    message = err.message ?: "Requirement missing.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    // --- Random Missions ---
    fun openRandomMissionGenerator() {
        soundEngine.play(SystemSound.MENU_OPEN)
        val pool = RpgCatalog.randomMissions
        val mission = pool[Random.nextInt(pool.size)]
        ephemeralState.value = ephemeralState.value.copy(pendingRandomMission = mission)
    }

    fun rejectRandomMission() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingRandomMission = null)
    }

    fun acceptRandomMission() {
        val template = ephemeralState.value.pendingRandomMission ?: return
        ephemeralState.value = ephemeralState.value.copy(pendingRandomMission = null)
        viewModelScope.launch {
            repository.acceptRandomMission(template)
            triggerActionEffect(
                type = ActionEffectType.MILESTONE_OTHER,
                headline = "MISSION ACCEPTED",
                subline = template.title,
                badgeText = "+${template.coinReward} SL"
            )
            postNotification(
                title = "Daily Mission Accepted",
                message = "${template.title} added to Active Missions (+${template.coinReward} SL Coins).",
                sound = SystemSound.MISSION_ACCEPTED
            )
        }
    }

    fun completeActiveMission(missionId: String) {
        viewModelScope.launch {
            val result = repository.completeActiveMission(missionId) ?: return@launch
            val (mission, progression) = result
            triggerActionEffect(
                type = ActionEffectType.MISSION_COMPLETE,
                headline = "MISSION COMPLETED",
                subline = mission.title,
                badgeText = "+${mission.coinReward} SL • +${mission.expReward} EXP"
            )
            handleProgressionEvents(progression)
            if (progression.levelUps.isEmpty() && progression.rankUps.isEmpty()) {
                postNotification(
                    title = "SL Coins Received",
                    message = "'${mission.title}' completed! +${mission.coinReward} SL Coins & +${mission.expReward} EXP.",
                    sound = SystemSound.MISSION_COMPLETED
                )
            }
        }
    }

    // --- Shop & Mobile Time ---
    fun requestPurchase(product: ShopProduct) {
        if (ephemeralState.value.isEconomyBusy) return
        val lockRem = uiState.value.storeLockRemainingMs
        if (lockRem > 0L) {
            postNotification(
                title = "Store Temporarily Locked",
                message = "Purchasing locked (${Phase2Rules.formatRemainingDuration(lockRem)} remaining). Browsing & Details remain open.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        if (product.category == com.example.domain.ShopCategory.EXTRA_EXERCISE &&
            product.extraExerciseKey != null &&
            uiState.value.unlockedExtras.any { it.exerciseKey == product.extraExerciseKey }
        ) {
            postNotification(
                title = "Already Unlocked",
                message = "${product.name} is already unlocked in your Daily Mission.",
                sound = SystemSound.BUTTON_CLICK
            )
            return
        }
        val mState = uiState.value.marketPriceState
        val effectivePrice = Phase2Rules.computeAdjustedPrice(
            basePrice = product.price,
            increasePercent = mState.currentIncreasePercent,
            maxCapPercent = mState.maxCapPercent
        )
        val currentCoins = uiState.value.profile.slCoins
        if (currentCoins < effectivePrice) {
            postNotification(
                title = "Insufficient SL Coins",
                message = "${product.name} costs $effectivePrice SL Coins (you have $currentCoins). Need ${effectivePrice - currentCoins} more.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        soundEngine.play(SystemSound.MENU_OPEN)
        ephemeralState.value = ephemeralState.value.copy(pendingPurchase = product)
    }

    fun dismissPurchaseDialog() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingPurchase = null)
    }

    fun confirmPurchase() {
        if (ephemeralState.value.isEconomyBusy) return
        val product = ephemeralState.value.pendingPurchase ?: return
        val mState = uiState.value.marketPriceState
        val effectivePrice = Phase2Rules.computeAdjustedPrice(
            basePrice = product.price,
            increasePercent = mState.currentIncreasePercent,
            maxCapPercent = mState.maxCapPercent
        )
        ephemeralState.value = ephemeralState.value.copy(
            pendingPurchase = null,
            isEconomyBusy = true
        )
        viewModelScope.launch {
            try {
                repository.purchaseProduct(product).onSuccess { msg ->
                    triggerActionEffect(
                        type = ActionEffectType.PURCHASE,
                        headline = "ITEM PURCHASED",
                        subline = product.name,
                        badgeText = "-$effectivePrice SL"
                    )
                    postNotification(
                        title = "Item Successfully Purchased",
                        message = msg,
                        sound = SystemSound.ITEM_PURCHASE
                    )
                }.onFailure { err ->
                    postNotification(
                        title = "Transaction Declined",
                        message = err.message ?: "Unable to complete purchase.",
                        isPenalty = true,
                        sound = SystemSound.PENALTY_NOTIFICATION
                    )
                }
            } finally {
                ephemeralState.value = ephemeralState.value.copy(isEconomyBusy = false)
            }
        }
    }

    fun stopRestTimerEarly() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        viewModelScope.launch { repository.clearRestTimer() }
    }

    fun startMobileTimeSession(minutes: Int) {
        viewModelScope.launch {
            repository.startMobileTime(minutes).onSuccess { started ->
                postNotification(
                    title = "Mobile Time Started",
                    message = "$started-minute personal Mobile Time timer is active.",
                    sound = SystemSound.MISSION_ACCEPTED
                )
            }.onFailure { err ->
                postNotification(
                    title = "Mobile Time Unavailable",
                    message = err.message ?: "Purchase Mobile Time in the Shop first.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun stopMobileTimeEarly() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        viewModelScope.launch { repository.clearMobileTimer() }
    }

    // --- Inventory & Loot Boxes ---
    fun toggleEquipItem(item: InventoryItemEntity) {
        val willEquip = !item.isEquipped
        viewModelScope.launch {
            repository.toggleEquipItem(item.itemId).onSuccess { msg ->
                triggerActionEffect(
                    type = ActionEffectType.ITEM_EQUIPPED,
                    headline = if (willEquip) "GEAR EQUIPPED" else "GEAR UNEQUIPPED",
                    subline = item.name,
                    badgeText = if (willEquip) "ACTIVE" else "STORED"
                )
                postNotification(
                    title = "Inventory Updated",
                    message = msg,
                    sound = SystemSound.EQUIP_GEAR
                )
            }.onFailure { err ->
                postNotification(
                    title = "Action Unavailable",
                    message = err.message ?: "Cannot equip item.",
                    sound = SystemSound.BUTTON_CLICK
                )
            }
        }
    }

    fun openLootBox(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.openLootBox(item.itemId).onSuccess { (outcome, progression) ->
                soundEngine.play(SystemSound.LOOT_BOX_OPEN)
                ephemeralState.value = ephemeralState.value.copy(lootBoxReveal = outcome)
                handleProgressionEvents(progression, playSound = false)
            }.onFailure { err ->
                postNotification(
                    title = "Cannot Open Loot Box",
                    message = err.message ?: "Failed to open box.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun dismissLootBoxReveal() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(lootBoxReveal = null)
    }

    fun setLootBoxProbabilitiesVisible(visible: Boolean) {
        soundEngine.play(if (visible) SystemSound.MENU_OPEN else SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(showLootBoxProbabilities = visible)
    }

    fun useInventoryItem(item: InventoryItemEntity) {
        if (item.category == "LOOT_BOX") {
            openLootBox(item)
            return
        }
        viewModelScope.launch {
            repository.useItem(item.itemId).onSuccess { (msg, progression) ->
                triggerActionEffect(
                    type = ActionEffectType.ITEM_USED,
                    headline = "ITEM ACTIVATED",
                    subline = item.name,
                    badgeText = item.rarity
                )
                handleProgressionEvents(progression)
                if (progression.levelUps.isEmpty() && progression.rankUps.isEmpty()) {
                    postNotification(
                        title = "Inventory Updated",
                        message = msg,
                        sound = SystemSound.REWARD_RECEIVED
                    )
                }
            }.onFailure { err ->
                postNotification(
                    title = "Cannot Use Item",
                    message = err.message ?: "Condition not met.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun requestSellItem(item: InventoryItemEntity) {
        if (ephemeralState.value.isEconomyBusy) return
        val liveItem = uiState.value.inventory.firstOrNull { it.itemId == item.itemId }
        if (liveItem == null || liveItem.quantity <= 0) {
            postNotification(
                title = "Item Not Owned",
                message = "You do not currently own ${item.name}.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        if (liveItem.isEquipped) {
            postNotification(
                title = "Item Equipped",
                message = "Unequip ${liveItem.name} before selling.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        if (liveItem.isLocked || !liveItem.isSellable) {
            postNotification(
                title = "Item Restricted",
                message = "${liveItem.name} cannot be sold.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        soundEngine.play(SystemSound.MENU_OPEN)
        val fixedPrice = RpgCalculations.fixedSellPrice(liveItem.minSellPrice, liveItem.maxSellPrice)
        ephemeralState.value = ephemeralState.value.copy(
            pendingSellOffer = SellOfferState(item = liveItem, offeredPrice = fixedPrice)
        )
    }

    fun dismissSellDialog() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingSellOffer = null)
    }

    fun confirmSellItem() {
        if (ephemeralState.value.isEconomyBusy) return
        val offer = ephemeralState.value.pendingSellOffer ?: return
        ephemeralState.value = ephemeralState.value.copy(
            pendingSellOffer = null,
            isEconomyBusy = true
        )
        viewModelScope.launch {
            try {
                repository.sellItemFixed(offer.item.itemId).onSuccess { (msg, payout) ->
                    triggerActionEffect(
                        type = ActionEffectType.SELL,
                        headline = "ITEM SOLD",
                        subline = offer.item.name,
                        badgeText = "+$payout SL"
                    )
                    postNotification(
                        title = "SL Coins Received",
                        message = msg,
                        sound = SystemSound.SELL_ITEM
                    )
                }.onFailure { err ->
                    postNotification(
                        title = "Sale Cancelled",
                        message = err.message ?: "Could not sell item.",
                        isPenalty = true,
                        sound = SystemSound.PENALTY_NOTIFICATION
                    )
                }
            } finally {
                ephemeralState.value = ephemeralState.value.copy(isEconomyBusy = false)
            }
        }
    }

    // --- Rank Threshold Configuration & Settings ---
    fun updateRankThreshold(threshold: RankThresholdEntity) {
        viewModelScope.launch {
            repository.updateRankThreshold(threshold)
            triggerActionEffect(
                type = ActionEffectType.MILESTONE_OTHER,
                headline = "THRESHOLD CALIBRATED",
                subline = "Rank ${threshold.rankCode} unlock parameters saved",
                badgeText = "${threshold.rankCode}-RANK"
            )
            postNotification(
                title = "Rank Threshold Updated",
                message = "Rank ${threshold.rankCode} requirements updated.",
                sound = SystemSound.BUTTON_CLICK
            )
        }
    }

    fun resetRankThresholds() {
        viewModelScope.launch {
            repository.resetDefaultRankThresholds()
            triggerActionEffect(
                type = ActionEffectType.MILESTONE_OTHER,
                headline = "THRESHOLDS RESTORED",
                subline = "Default Hunter Rank progression active",
                badgeText = "RESET"
            )
            postNotification(
                title = "Thresholds Reset",
                message = "All 10 Hunter Rank thresholds restored to defaults.",
                sound = SystemSound.BUTTON_CLICK
            )
        }
    }

    fun updateProfileNames(firstName: String, surname: String) {
        viewModelScope.launch {
            repository.updateProfileIdentity(firstName, surname)
            triggerActionEffect(
                type = ActionEffectType.MILESTONE_OTHER,
                headline = "HUNTER IDENTITY SAVED",
                subline = "${firstName.trim()} ${surname.trim()}",
                badgeText = "SYNCED"
            )
            postNotification(
                title = "Profile Updated",
                message = "Hunter identity updated to ${firstName.trim()} ${surname.trim()}.",
                sound = SystemSound.BUTTON_CLICK
            )
        }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        soundEngine.soundEnabled = enabled
        if (enabled) soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun toggleNotificationsEnabled(enabled: Boolean) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setThemeAccent(themeKey: String) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        triggerActionEffect(
            type = ActionEffectType.MILESTONE_OTHER,
            headline = "SYSTEM THEME CALIBRATED",
            subline = "Holographic spectrum updated",
            badgeText = themeKey
        )
        viewModelScope.launch { repository.setThemeAccent(themeKey) }
    }

    fun toggleDobPrivacyMasked(masked: Boolean) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch { repository.setDobPrivacyMasked(masked) }
    }

    fun setAutoEvalHours(hours: Int) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch { repository.setAutoEvalHours(hours) }
    }

    fun dismissNotification() {
        ephemeralState.value = ephemeralState.value.copy(activeNotification = null)
    }

    fun dismissLevelUpCelebration() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = null)
    }

    fun dismissRankUpCelebration() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(rankUpCelebration = null)
    }

    // --- V3 Body Progress Actions ---
    fun selectBodyRegion(region: BodyRegion) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        val currentSide = ephemeralState.value.bodyViewSide
        val nextSide = when (region) {
            BodyRegion.BACK -> BodyViewSide.BACK
            BodyRegion.CHEST, BodyRegion.CORE_ABS -> BodyViewSide.FRONT
            else -> currentSide
        }
        ephemeralState.value = ephemeralState.value.copy(
            selectedBodyRegion = region,
            bodyViewSide = nextSide
        )
    }

    fun toggleBodyViewSide(side: BodyViewSide) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        ephemeralState.value = ephemeralState.value.copy(bodyViewSide = side)
    }

    fun updateWorkoutRegionMapping(exerciseKey: String, selectedRegions: Set<BodyRegion>) {
        viewModelScope.launch {
            repository.updateExerciseMapping(exerciseKey, selectedRegions).onSuccess { msg ->
                triggerActionEffect(
                    type = ActionEffectType.MILESTONE_OTHER,
                    headline = "MAPPING UPDATED",
                    subline = msg,
                    badgeText = "${selectedRegions.size} ZONES"
                )
                postNotification(
                    title = "Body Map Updated",
                    message = msg,
                    sound = SystemSound.BUTTON_CLICK
                )
            }.onFailure { err ->
                postNotification(
                    title = "Mapping Error",
                    message = err.message ?: "Select at least one body region.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun claimBodyProgressMilestone(milestoneValue: Int) {
        viewModelScope.launch {
            repository.claimBodyMilestone(milestoneValue).onSuccess { milestone ->
                triggerActionEffect(
                    type = ActionEffectType.MILESTONE_OTHER,
                    headline = "MILESTONE CLAIMED",
                    subline = milestone.title,
                    badgeText = "+${milestone.rewardCoins} SL"
                )
                postNotification(
                    title = "Milestone Reward Claimed",
                    message = "${milestone.title}: ${milestone.rewardDescription}",
                    isLevelUp = true,
                    sound = SystemSound.REWARD_RECEIVED
                )
            }.onFailure { err ->
                postNotification(
                    title = "Milestone Unavailable",
                    message = err.message ?: "Unable to claim milestone reward.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun dismissBodyProgressError() {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        repository.clearBodyProgressError()
    }

    // --- V4.0 Phase 2 Actions ---
    fun saveCustomWorkout(items: List<CustomWorkoutItemEntity>, applyToday: Boolean) {
        viewModelScope.launch {
            repository.saveCustomWorkout(items, applyToday).onSuccess { msg ->
                triggerActionEffect(
                    type = ActionEffectType.MILESTONE_OTHER,
                    headline = "WORKOUT SAVED",
                    subline = if (applyToday) "Applied to today's mission" else "Scheduled for tomorrow",
                    badgeText = "${items.size} EX"
                )
                postNotification(
                    title = "Custom Workout Saved",
                    message = msg,
                    sound = SystemSound.MISSION_ACCEPTED
                )
            }.onFailure { err ->
                postNotification(
                    title = "Cannot Save Workout",
                    message = err.message ?: "Invalid configuration.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun resetCustomWorkoutToDefault(applyToday: Boolean) {
        viewModelScope.launch {
            repository.resetCustomWorkoutToDefault(applyToday).onSuccess { msg ->
                postNotification(
                    title = "Workout Reset",
                    message = msg,
                    sound = SystemSound.BUTTON_CLICK
                )
            }.onFailure { err ->
                postNotification(
                    title = "Reset Failed",
                    message = err.message ?: "Unable to reset workout.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun saveHabit(
        habitId: String?,
        title: String,
        description: String,
        type: HabitType,
        scoreImpact: Int,
        expReward: Int,
        penaltyPoints: Int
    ) {
        viewModelScope.launch {
            repository.saveHabit(habitId, title, description, type, scoreImpact, expReward, penaltyPoints)
                .onSuccess {
                    postNotification(
                        title = if (habitId == null) "Habit Added" else "Habit Updated",
                        message = "${it.title} (${type.label}) saved.",
                        sound = SystemSound.BUTTON_CLICK
                    )
                }.onFailure { err ->
                    postNotification(
                        title = "Habit Error",
                        message = err.message ?: "Could not save habit.",
                        isPenalty = true,
                        sound = SystemSound.PENALTY_NOTIFICATION
                    )
                }
        }
    }

    fun archiveHabit(habitId: String) {
        viewModelScope.launch {
            repository.archiveHabit(habitId).onSuccess { msg ->
                postNotification(
                    title = "Habit Removed",
                    message = msg,
                    sound = SystemSound.MENU_CLOSE
                )
            }
        }
    }

    fun completeGoodHabit(habitId: String, note: String = "") {
        viewModelScope.launch {
            repository.completeGoodHabit(habitId, note).onSuccess { (action, progression) ->
                triggerActionEffect(
                    type = ActionEffectType.HABIT_RECORDED,
                    headline = "GOOD HABIT COMPLETED",
                    subline = action.message,
                    badgeText = "DISCIPLINE"
                )
                handleProgressionEvents(progression)
                if (progression.levelUps.isEmpty() && progression.rankUps.isEmpty()) {
                    postNotification(
                        title = "Good Habit Logged",
                        message = action.message,
                        sound = SystemSound.WORKOUT_TICK
                    )
                }
            }.onFailure { err ->
                postNotification(
                    title = "Already Logged",
                    message = err.message ?: "Unable to complete habit.",
                    sound = SystemSound.BUTTON_CLICK
                )
            }
        }
    }

    fun recordBadHabit(habitId: String, note: String = "") {
        viewModelScope.launch {
            repository.recordBadHabit(habitId, note).onSuccess { action ->
                triggerActionEffect(
                    type = if (action.isProtected) ActionEffectType.MILESTONE_OTHER else ActionEffectType.PENALTY_RECEIVED,
                    headline = if (action.isProtected) "PROTECTED" else "BAD HABIT LOGGED",
                    subline = action.message,
                    badgeText = if (action.storeLockedUntilMs > 0L) "STORE LOCK" else "RECORDED"
                )
                postNotification(
                    title = if (action.isProtected) "Shield Activated" else "Penalty Applied",
                    message = action.message,
                    isPenalty = !action.isProtected,
                    sound = if (action.isProtected) SystemSound.BUTTON_CLICK else SystemSound.PENALTY_NOTIFICATION
                )
            }.onFailure { err ->
                postNotification(
                    title = "Action Failed",
                    message = err.message ?: "Unable to record bad habit.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun updateMarketRules(normalRatePercent: Int, highRatePercent: Int, maxCapPercent: Int) {
        viewModelScope.launch {
            repository.updateMarketRules(normalRatePercent, highRatePercent, maxCapPercent).onSuccess { msg ->
                postNotification(
                    title = "Market Rules Updated",
                    message = msg,
                    sound = SystemSound.BUTTON_CLICK
                )
            }
        }
    }

    fun completeAdvancedPenalty(penaltyId: String) {
        viewModelScope.launch {
            repository.completeAdvancedPenalty(penaltyId).onSuccess { msg ->
                triggerActionEffect(
                    type = ActionEffectType.PENALTY_CLEARED,
                    headline = "PENALTY RESOLVED",
                    subline = msg,
                    badgeText = "CLEARED"
                )
                postNotification(
                    title = "Penalty Completed",
                    message = msg,
                    sound = SystemSound.PENALTY_CLEARED
                )
            }.onFailure { err ->
                postNotification(
                    title = "Cannot Resolve Penalty",
                    message = err.message ?: "Check penalty status.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    private fun handleProgressionEvents(result: ProgressionResult, playSound: Boolean = true) {
        if (result.rankUps.isNotEmpty()) {
            if (playSound) soundEngine.play(SystemSound.RANK_UP)
            ephemeralState.value = ephemeralState.value.copy(
                rankUpCelebration = result.rankUps.last(),
                levelUpCelebration = result.levelUps.lastOrNull()
            )
        } else if (result.levelUps.isNotEmpty()) {
            if (playSound) soundEngine.play(SystemSound.LEVEL_UP)
            ephemeralState.value = ephemeralState.value.copy(
                levelUpCelebration = result.levelUps.last()
            )
        }
    }

    private fun postNotification(
        title: String,
        message: String,
        isPenalty: Boolean = false,
        isLevelUp: Boolean = false,
        sound: SystemSound
    ) {
        soundEngine.play(sound)
        if (!uiState.value.profile.notificationsEnabled && !isPenalty) return
        val event = SystemNotificationEvent(
            title = title,
            message = message,
            isPenalty = isPenalty,
            isLevelUp = isLevelUp
        )
        ephemeralState.value = ephemeralState.value.copy(activeNotification = event)
        viewModelScope.launch {
            delay(3600L)
            if (ephemeralState.value.activeNotification?.id == event.id) {
                ephemeralState.value = ephemeralState.value.copy(activeNotification = null)
            }
        }
    }

    private fun triggerActionEffect(
        type: ActionEffectType,
        headline: String,
        subline: String = "",
        badgeText: String = ""
    ) {
        val event = ActionEffectEvent(
            type = type,
            headline = headline,
            subline = subline,
            badgeText = badgeText
        )
        ephemeralState.value = ephemeralState.value.copy(activeActionEffect = event)
        viewModelScope.launch {
            delay(1650L)
            if (ephemeralState.value.activeActionEffect?.id == event.id) {
                ephemeralState.value = ephemeralState.value.copy(activeActionEffect = null)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
