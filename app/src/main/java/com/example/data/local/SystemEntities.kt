package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Hunter Jin",
    val level: Int = 1,
    val currentExp: Int = 0,
    val slCoins: Int = 100,
    val soundEnabled: Boolean = true,
    val waterTargetMl: Int = 3000,
    val activeRestEndEpochMs: Long = 0L,
    val activeRestTitle: String = "",
    val activeStreakDays: Int = 0,
    val totalMissionsCompleted: Int = 0
)

@Entity(tableName = "daily_exercises")
data class DailyExerciseEntity(
    @PrimaryKey val id: String,
    val date: String,
    val exerciseKey: String,
    val name: String,
    val details: String,
    val isCompleted: Boolean = false,
    val isExtra: Boolean = false,
    val expReward: Int = 20,
    val sortOrder: Int = 0
)

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val date: String,
    val waterIntakeMl: Int = 0,
    val waterTargetMl: Int = 3000,
    val habitStatus: String = "UNRECORDED",
    val habitNote: String = "",
    val isSubmitted: Boolean = false,
    val submittedAtEpochMs: Long = 0L,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val isRecoveryDay: Boolean = false,
    val isPenaltyProtected: Boolean = false,
    val completedWorkoutsCount: Int = 0,
    val incompleteWorkoutsCount: Int = 0,
    val dailyExpEarned: Int = 0,
    val dailyCoinsEarned: Int = 0,
    val penaltiesReceivedSummary: String = "",
    val penaltiesCompletedSummary: String = "",
    val rewardsReceivedSummary: String = "",
    val autoEvaluated: Boolean = false
)

@Entity(tableName = "penalties")
data class PenaltyEntity(
    @PrimaryKey val id: String,
    val dateReceived: String,
    val situationCode: String,
    val title: String,
    val description: String,
    val expReward: Int,
    val isCompleted: Boolean = false,
    val isShortened: Boolean = false,
    val completedDate: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val itemId: String,
    val name: String,
    val description: String,
    val category: String,
    val rarity: String,
    val quantity: Int,
    val baseValue: Int,
    val minSellPrice: Int,
    val maxSellPrice: Int,
    val equipSlot: String? = null,
    val isEquipped: Boolean = false,
    val isLocked: Boolean = false,
    val isUsable: Boolean = false,
    val isSellable: Boolean = true,
    val effectTag: String = "",
    val iconKey: String = "CRYSTAL"
)

@Entity(tableName = "active_missions")
data class ActiveMissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val missionType: String,
    val coinReward: Int,
    val expReward: Int,
    val isCompleted: Boolean = false,
    val createdDate: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "unlocked_extra_exercises")
data class UnlockedExtraExerciseEntity(
    @PrimaryKey val exerciseKey: String,
    val name: String,
    val details: String,
    val expReward: Int,
    val purchasedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "reward_history")
data class RewardHistoryEntity(
    @PrimaryKey val id: String,
    val levelReached: Int,
    val rewardName: String,
    val rarity: String,
    val description: String,
    val valueText: String,
    val receivedDate: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_purchases")
data class ShopPurchaseEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val category: String,
    val pricePaid: Int,
    val purchasedDate: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)
