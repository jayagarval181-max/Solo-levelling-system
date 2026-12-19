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
    val totalMissionsCompleted: Int = 0,
    // V2.0 Awakening Update fields
    val playerUid: String = "",
    val firstName: String = "",
    val surname: String = "",
    val dateOfBirth: String = "",
    val isRegistered: Boolean = false,
    val isLoggedIn: Boolean = false,
    val showDobPrivacyMasked: Boolean = true,
    val totalExpEarned: Int = 0,
    val currentRankCode: String = "E",
    val mobileTimeBalanceMinutes: Int = 0,
    val activeMobileEndEpochMs: Long = 0L,
    val workoutReductionActiveDate: String = "",
    val workoutReductionCount: Int = 0,
    val workoutProtectionActiveDate: String = "",
    val notificationsEnabled: Boolean = true,
    val themeAccent: String = "CYAN_OBSIDIAN",
    val dailyMissionAutoEvalHours: Int = 24,
    val loginCycleNumber: Int = 1,
    val loginCycleDayIndex: Int = 1,
    val lastLoginRewardDate: String = ""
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
    val autoEvaluated: Boolean = false,
    // V2.0 additions
    val workoutReducedBy: Int = 0,
    val isWorkoutProtected: Boolean = false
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
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    // V2.0 penalty types: TASK, COINS, ITEM
    val penaltyType: String = "TASK",
    val coinCost: Int = 0,
    val requiredItemId: String = "",
    val requiredItemName: String = ""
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
    val purchasedAtEpochMs: Long = System.currentTimeMillis(),
    // V2.0 additions
    val category: String = "CORE",
    val instructions: String = "",
    val suggestedTarget: String = ""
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

@Entity(tableName = "daily_login_claims")
data class DailyLoginClaimEntity(
    @PrimaryKey val id: String,
    val cycleNumber: Int,
    val dayNumber: Int,
    val claimedDate: String,
    val rewardTitle: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "rank_history")
data class RankHistoryEntity(
    @PrimaryKey val id: String,
    val rankCode: String,
    val rankTitle: String,
    val rewardName: String,
    val achievedDate: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "rank_thresholds")
data class RankThresholdEntity(
    @PrimaryKey val rankCode: String,
    val sortOrder: Int,
    val minLevel: Int,
    val minTotalExp: Int,
    val minMissionsCompleted: Int
)

// --- V3 Body Progress Module Entities ---

@Entity(tableName = "body_part_states")
data class BodyPartStateEntity(
    @PrimaryKey val regionCode: String,
    val currentScore: Int = 0,
    val previousScore: Int = -1,
    val lastScoreDelta: Int = 0,
    val hasHistory: Boolean = false,
    val completedWorkoutsCount: Int = 0,
    val missedWorkoutsCount: Int = 0,
    val totalExpFromWorkouts: Int = 0,
    val lastUpdatedDate: String = "",
    val lastProtectionNote: String = ""
)

@Entity(tableName = "workout_region_mappings")
data class WorkoutRegionMappingEntity(
    @PrimaryKey val exerciseKey: String,
    val exerciseName: String,
    val isExtra: Boolean = false,
    val mappedRegionsCsv: String,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_progress_events")
data class BodyProgressEventEntity(
    @PrimaryKey val eventId: String,
    val date: String,
    val regionCode: String,
    val exerciseKey: String,
    val exerciseName: String,
    val scoreDelta: Int,
    val expEarned: Int = 0,
    val isMissed: Boolean = false,
    val protectionNote: String = "",
    val reason: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_daily_snapshots")
data class BodyDailySnapshotEntity(
    @PrimaryKey val date: String,
    val regionScoresCsv: String,
    val regionDeltasCsv: String,
    val completedRelevantWorkouts: Int = 0,
    val missedRelevantWorkouts: Int = 0,
    val expGained: Int = 0,
    val protectionSummary: String = "",
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "overall_progress_events")
data class OverallProgressEventEntity(
    @PrimaryKey val eventId: String,
    val date: String,
    val category: String,
    val points: Int,
    val title: String,
    val description: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_milestones")
data class BodyMilestoneEntity(
    @PrimaryKey val milestoneValue: Int,
    val title: String,
    val achievedDate: String,
    val achievedAtEpochMs: Long,
    val rewardCoins: Int,
    val rewardItemId: String,
    val rewardItemName: String,
    val rewardDescription: String,
    val isClaimed: Boolean = false,
    val claimedDate: String = ""
)

// --- V4.0 Phase 2 Entities ---

@Entity(tableName = "custom_workout_items")
data class CustomWorkoutItemEntity(
    @PrimaryKey val exerciseKey: String,
    val name: String,
    val category: String,
    val isExtra: Boolean = false,
    val sets: Int = 3,
    val reps: Int = 12,
    val durationSeconds: Int = 0,
    val restSeconds: Int = 45,
    val expReward: Int = 25,
    val instructions: String = "",
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val applyFromDate: String = ""
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val habitId: String,
    val title: String,
    val description: String = "",
    val type: String = "GOOD", // GOOD, BAD_NORMAL, BAD_HIGH
    val scoreImpact: Int = 10,
    val expReward: Int = 12,
    val penaltyPoints: Int = 0,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_occurrences")
data class HabitOccurrenceEntity(
    @PrimaryKey val occurrenceId: String,
    val habitId: String,
    val habitTitle: String,
    val habitType: String, // GOOD, BAD_NORMAL, BAD_HIGH
    val date: String,
    val note: String = "",
    val scoreDelta: Int = 0,
    val expDelta: Int = 0,
    val penaltyPoints: Int = 0,
    val appliedPenaltyId: String = "",
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_price_state")
data class MarketPriceStateEntity(
    @PrimaryKey val id: Int = 1,
    val normalBadHabitRatePercent: Int = 5,
    val highBadHabitRatePercent: Int = 10,
    val maxCapPercent: Int = 50,
    val currentIncreasePercent: Int = 0,
    val lastEvaluationPeriodKey: String = "",
    val lastEvaluatedEpochMs: Long = 0L,
    val lastReason: String = "",
    val storeLockUntilEpochMs: Long = 0L,
    val storeLockReason: String = ""
)

@Entity(tableName = "market_price_history")
data class MarketPriceHistoryEntity(
    @PrimaryKey val periodKey: String,
    val normalBadCount: Int = 0,
    val highBadCount: Int = 0,
    val previousPercent: Int = 0,
    val newPercent: Int = 0,
    val deltaPercent: Int = 0,
    val reason: String = "",
    val evaluatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "advanced_penalties")
data class AdvancedPenaltyEntity(
    @PrimaryKey val penaltyId: String,
    val sourceEventKey: String,
    val title: String,
    val category: String, // STORE_LOCK, GROWTH_SCORE, LEVEL_PROGRESS, BODY_PROGRESS, ACTIVITY
    val triggerType: String,
    val triggerSummary: String,
    val reason: String,
    val appliedDate: String,
    val durationMinutes: Int = 0,
    val expiresAtEpochMs: Long = 0L,
    val affectedSystem: String,
    val deductionAmount: Int = 0,
    val beforeValue: Int = 0,
    val afterValue: Int = 0,
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, EXPIRED, PROTECTED
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val resolvedAtEpochMs: Long = 0L
)
