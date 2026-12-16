package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SystemSound
import com.example.audio.SystemSoundEngine
import com.example.data.LevelUpCelebrationEvent
import com.example.data.SystemNotificationEvent
import com.example.data.SystemRepository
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
import com.example.domain.ShopProduct
import com.example.util.DateUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SellOfferState(
    val item: InventoryItemEntity,
    val offeredPrice: Int
)

data class HunterSystemUiState(
    val isLoaded: Boolean = false,
    val todayDateKey: String = DateUtils.todayKey(),
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val expRequiredForNextLevel: Int = 100,
    val hunterRank: String = "E-RANK AWAKENED",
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
    val activeNotification: SystemNotificationEvent? = null,
    val pendingRandomMission: RandomMissionTemplate? = null,
    val pendingPurchase: ShopProduct? = null,
    val pendingSellOffer: SellOfferState? = null,
    val pendingSubmitConfirm: Boolean = false,
    val levelUpCelebration: LevelUpCelebrationEvent? = null,
    val showSettingsDialog: Boolean = false
) {
    val activePenaltyCount: Int get() = penalties.count { !it.isCompleted }
    val pendingRandomMissionCount: Int get() = activeMissions.count { !it.isCompleted }
}

private data class CoreFlowsSnapshot(
    val profile: PlayerProfileEntity,
    val exercises: List<DailyExerciseEntity>,
    val todayLog: DailyLogEntity,
    val penalties: List<PenaltyEntity>,
    val inventory: List<InventoryItemEntity>
)

private data class SecondaryFlowsSnapshot(
    val activeMissions: List<ActiveMissionEntity>,
    val unlockedExtras: List<UnlockedExtraExerciseEntity>,
    val rewards: List<RewardHistoryEntity>,
    val purchases: List<ShopPurchaseEntity>,
    val history: List<DailyLogEntity>
)

private data class EphemeralUiState(
    val restRemainingSeconds: Int = 0,
    val activeNotification: SystemNotificationEvent? = null,
    val pendingRandomMission: RandomMissionTemplate? = null,
    val pendingPurchase: ShopProduct? = null,
    val pendingSellOffer: SellOfferState? = null,
    val pendingSubmitConfirm: Boolean = false,
    val levelUpCelebration: LevelUpCelebrationEvent? = null,
    val showSettingsDialog: Boolean = false,
    val isInitialized: Boolean = false
)

class HunterSystemViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SystemRepository(SystemDatabase.getInstance(application))
    private val soundEngine = SystemSoundEngine()

    private val ephemeralState = MutableStateFlow(EphemeralUiState())
    private val todayKey = DateUtils.todayKey()

    private val coreSnapshotFlow = combine(
        repository.observeProfile(),
        repository.observeTodayExercises(todayKey),
        repository.observeTodayLog(todayKey),
        repository.observeAllPenalties(),
        repository.observeInventory()
    ) { profile, exercises, todayLog, penalties, inventory ->
        CoreFlowsSnapshot(profile, exercises, todayLog, penalties, inventory)
    }

    private val secondarySnapshotFlow = combine(
        repository.observeActiveMissions(),
        repository.observeUnlockedExtras(),
        repository.observeRewardHistory(),
        repository.observeShopPurchases(),
        repository.observeRecent15DaysHistory()
    ) { missions, extras, rewards, purchases, history ->
        SecondaryFlowsSnapshot(missions, extras, rewards, purchases, history)
    }

    val uiState: StateFlow<HunterSystemUiState> = combine(
        coreSnapshotFlow,
        secondarySnapshotFlow,
        ephemeralState
    ) { core, secondary, ephemeral ->
        soundEngine.soundEnabled = core.profile.soundEnabled
        HunterSystemUiState(
            isLoaded = ephemeral.isInitialized,
            todayDateKey = todayKey,
            profile = core.profile,
            expRequiredForNextLevel = RpgCalculations.expRequiredForLevel(core.profile.level),
            hunterRank = RpgCalculations.hunterRankForLevel(core.profile.level),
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
            activeNotification = ephemeral.activeNotification,
            pendingRandomMission = ephemeral.pendingRandomMission,
            pendingPurchase = ephemeral.pendingPurchase,
            pendingSellOffer = ephemeral.pendingSellOffer,
            pendingSubmitConfirm = ephemeral.pendingSubmitConfirm,
            levelUpCelebration = ephemeral.levelUpCelebration,
            showSettingsDialog = ephemeral.showSettingsDialog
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
                postNotification(
                    title = "Penalty Generated",
                    message = "24-hour evaluation complete: ${autoPenalties.first().title}",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
        startRestCountdownLoop()
    }

    private fun startRestCountdownLoop() {
        viewModelScope.launch {
            while (true) {
                val endMs = uiState.value.profile.activeRestEndEpochMs
                if (endMs > 0L) {
                    val remaining = ((endMs - System.currentTimeMillis()) / 1000L).toInt()
                    if (remaining > 0) {
                        ephemeralState.value = ephemeralState.value.copy(restRemainingSeconds = remaining)
                    } else {
                        val title = uiState.value.profile.activeRestTitle.ifBlank { "Rest" }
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
                delay(1000L)
            }
        }
    }

    fun playClick() = soundEngine.play(SystemSound.BUTTON_CLICK)
    fun playMenuOpen() = soundEngine.play(SystemSound.MENU_OPEN)
    fun playMenuClose() = soundEngine.play(SystemSound.MENU_CLOSE)

    fun refreshDailyEvaluation() {
        viewModelScope.launch {
            repository.ensureInitializedAndEvaluate()
        }
    }

    fun toggleExercise(exerciseId: String) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch {
            repository.toggleExerciseCompleted(exerciseId)
        }
    }

    fun adjustWaterIntake(deltaMl: Int) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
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
        soundEngine.play(SystemSound.BUTTON_CLICK)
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

            if (summary.levelUps.isNotEmpty()) {
                val topLevel = summary.levelUps.last()
                soundEngine.play(SystemSound.LEVEL_UP)
                ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = topLevel)
            } else if (summary.penaltyGenerated != null) {
                postNotification(
                    title = "Penalty Generated",
                    message = "${summary.penaltyGenerated.title} (+${summary.expEarned} EXP, +${summary.coinsEarned} Coins)",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            } else {
                postNotification(
                    title = "Workout Completed",
                    message = "Daily Report cleared! +${summary.expEarned} EXP & +${summary.coinsEarned} SL Coins acquired.",
                    sound = SystemSound.MISSION_COMPLETED
                )
            }
        }
    }

    fun completePenalty(penaltyId: String) {
        viewModelScope.launch {
            val result = repository.completePenalty(penaltyId) ?: return@launch
            val (penalty, levelUps) = result
            if (levelUps.isNotEmpty()) {
                soundEngine.play(SystemSound.LEVEL_UP)
                ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = levelUps.last())
            } else {
                postNotification(
                    title = "EXP Acquired",
                    message = "Cleared '${penalty.title}'! +${penalty.expReward} EXP & +10 SL Coins.",
                    sound = SystemSound.MISSION_COMPLETED
                )
            }
        }
    }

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
            val (mission, levelUps) = result
            if (levelUps.isNotEmpty()) {
                soundEngine.play(SystemSound.LEVEL_UP)
                ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = levelUps.last())
            } else {
                postNotification(
                    title = "SL Coins Received",
                    message = "'${mission.title}' completed! +${mission.coinReward} SL Coins & +${mission.expReward} EXP.",
                    sound = SystemSound.REWARD_RECEIVED
                )
            }
        }
    }

    fun requestPurchase(product: ShopProduct) {
        if (uiState.value.profile.slCoins < product.price) {
            postNotification(
                title = "Insufficient SL Coins",
                message = "${product.name} requires ${product.price} SL Coins.",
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
        val product = ephemeralState.value.pendingPurchase ?: return
        ephemeralState.value = ephemeralState.value.copy(pendingPurchase = null)
        viewModelScope.launch {
            val res = repository.purchaseProduct(product)
            res.onSuccess { msg ->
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
        }
    }

    fun stopRestTimerEarly() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        viewModelScope.launch {
            repository.clearRestTimer()
        }
    }

    fun toggleEquipItem(item: InventoryItemEntity) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch {
            repository.toggleEquipItem(item.itemId).onSuccess { msg ->
                postNotification(
                    title = "Inventory Updated",
                    message = msg,
                    sound = SystemSound.REWARD_RECEIVED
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

    fun useInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.useItem(item.itemId).onSuccess { (msg, levelUps) ->
                if (levelUps.isNotEmpty()) {
                    soundEngine.play(SystemSound.LEVEL_UP)
                    ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = levelUps.last())
                } else {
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
        if (item.isEquipped) {
            postNotification(
                title = "Item Equipped",
                message = "Unequip ${item.name} before selling.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        if (item.isLocked || !item.isSellable) {
            postNotification(
                title = "Item Locked",
                message = "${item.name} cannot be sold.",
                isPenalty = true,
                sound = SystemSound.PENALTY_NOTIFICATION
            )
            return
        }
        soundEngine.play(SystemSound.MENU_OPEN)
        val offer = RpgCalculations.generateSellOffer(item.minSellPrice, item.maxSellPrice)
        ephemeralState.value = ephemeralState.value.copy(
            pendingSellOffer = SellOfferState(item = item, offeredPrice = offer)
        )
    }

    fun dismissSellDialog() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(pendingSellOffer = null)
    }

    fun confirmSellItem() {
        val offer = ephemeralState.value.pendingSellOffer ?: return
        ephemeralState.value = ephemeralState.value.copy(pendingSellOffer = null)
        viewModelScope.launch {
            repository.sellItem(offer.item.itemId, offer.offeredPrice).onSuccess { msg ->
                postNotification(
                    title = "SL Coins Received",
                    message = msg,
                    sound = SystemSound.ITEM_PURCHASE
                )
            }.onFailure { err ->
                postNotification(
                    title = "Sale Cancelled",
                    message = err.message ?: "Could not sell item.",
                    isPenalty = true,
                    sound = SystemSound.PENALTY_NOTIFICATION
                )
            }
        }
    }

    fun dismissNotification() {
        ephemeralState.value = ephemeralState.value.copy(activeNotification = null)
    }

    fun dismissLevelUpCelebration() {
        soundEngine.play(SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(levelUpCelebration = null)
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        soundEngine.play(if (visible) SystemSound.MENU_OPEN else SystemSound.MENU_CLOSE)
        ephemeralState.value = ephemeralState.value.copy(showSettingsDialog = visible)
    }

    fun updatePlayerName(newName: String) {
        soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch {
            repository.updatePlayerName(newName)
            postNotification(
                title = "Status Updated",
                message = "Hunter name updated to ${newName.trim().take(24)}.",
                sound = SystemSound.BUTTON_CLICK
            )
        }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        soundEngine.soundEnabled = enabled
        if (enabled) soundEngine.play(SystemSound.BUTTON_CLICK)
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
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

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
