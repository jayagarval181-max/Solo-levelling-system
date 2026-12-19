package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface DailyExerciseDao {
    @Query("SELECT * FROM daily_exercises WHERE date = :date ORDER BY isExtra ASC, sortOrder ASC")
    fun observeExercisesForDate(date: String): Flow<List<DailyExerciseEntity>>

    @Query("SELECT * FROM daily_exercises WHERE date = :date ORDER BY isExtra ASC, sortOrder ASC")
    suspend fun getExercisesForDateOnce(date: String): List<DailyExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<DailyExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DailyExerciseEntity)

    @Query("DELETE FROM daily_exercises WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM daily_exercises WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs WHERE date = :date")
    fun observeLogForDate(date: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    suspend fun getLogForDateOnce(date: String): DailyLogEntity?

    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT 15")
    fun observeRecent15Days(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs WHERE isSubmitted = 0 ORDER BY date ASC")
    suspend fun getUnsubmittedLogsOnce(): List<DailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLogEntity)

    @Query("DELETE FROM daily_logs WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

@Dao
interface PenaltyDao {
    @Query("SELECT * FROM penalties ORDER BY isCompleted ASC, createdAtEpochMs DESC")
    fun observeAllPenalties(): Flow<List<PenaltyEntity>>

    @Query("SELECT * FROM penalties WHERE isCompleted = 0 ORDER BY createdAtEpochMs DESC")
    fun observeActivePenalties(): Flow<List<PenaltyEntity>>

    @Query("SELECT * FROM penalties WHERE dateReceived = :date")
    suspend fun getPenaltiesForDateOnce(date: String): List<PenaltyEntity>

    @Query("SELECT * FROM penalties WHERE id = :id")
    suspend fun getByIdOnce(id: String): PenaltyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(penalty: PenaltyEntity)

    @Query("DELETE FROM penalties WHERE dateReceived < :cutoffDate AND isCompleted = 1")
    suspend fun deleteCompletedOlderThan(cutoffDate: String)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items WHERE quantity > 0 ORDER BY isEquipped DESC, rarity DESC, name ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE quantity > 0")
    suspend fun getAllItemsOnce(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId")
    suspend fun getItemOnce(itemId: String): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items WHERE equipSlot = :slot AND isEquipped = 1")
    suspend fun getEquippedInSlot(slot: String): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE itemId = :itemId")
    suspend fun deleteById(itemId: String)
}

@Dao
interface ActiveMissionDao {
    @Query("SELECT * FROM active_missions ORDER BY isCompleted ASC, createdAtEpochMs DESC")
    fun observeMissions(): Flow<List<ActiveMissionEntity>>

    @Query("SELECT * FROM active_missions WHERE id = :id")
    suspend fun getMissionOnce(id: String): ActiveMissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mission: ActiveMissionEntity)

    @Query("DELETE FROM active_missions WHERE createdDate < :cutoffDate AND isCompleted = 1")
    suspend fun deleteCompletedOlderThan(cutoffDate: String)
}

@Dao
interface UnlockedExtraExerciseDao {
    @Query("SELECT * FROM unlocked_extra_exercises ORDER BY purchasedAtEpochMs ASC")
    fun observeUnlocked(): Flow<List<UnlockedExtraExerciseEntity>>

    @Query("SELECT * FROM unlocked_extra_exercises ORDER BY purchasedAtEpochMs ASC")
    suspend fun getUnlockedOnce(): List<UnlockedExtraExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: UnlockedExtraExerciseEntity)
}

@Dao
interface RewardHistoryDao {
    @Query("SELECT * FROM reward_history ORDER BY timestampEpochMs DESC")
    fun observeRewards(): Flow<List<RewardHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reward: RewardHistoryEntity)
}

@Dao
interface ShopPurchaseDao {
    @Query("SELECT * FROM shop_purchases ORDER BY timestampEpochMs DESC LIMIT 50")
    fun observePurchases(): Flow<List<ShopPurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: ShopPurchaseEntity)
}

@Dao
interface DailyLoginClaimDao {
    @Query("SELECT * FROM daily_login_claims WHERE cycleNumber = :cycleNumber ORDER BY dayNumber ASC")
    fun observeClaimsForCycle(cycleNumber: Int): Flow<List<DailyLoginClaimEntity>>

    @Query("SELECT * FROM daily_login_claims WHERE claimedDate = :date LIMIT 1")
    suspend fun getClaimForDateOnce(date: String): DailyLoginClaimEntity?

    @Query("SELECT * FROM daily_login_claims WHERE cycleNumber = :cycleNumber ORDER BY dayNumber ASC")
    suspend fun getClaimsForCycleOnce(cycleNumber: Int): List<DailyLoginClaimEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(claim: DailyLoginClaimEntity)
}

@Dao
interface RankHistoryDao {
    @Query("SELECT * FROM rank_history ORDER BY timestampEpochMs DESC")
    fun observeRankHistory(): Flow<List<RankHistoryEntity>>

    @Query("SELECT * FROM rank_history WHERE rankCode = :rankCode LIMIT 1")
    suspend fun getByRankCodeOnce(rankCode: String): RankHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entry: RankHistoryEntity)
}

@Dao
interface RankThresholdDao {
    @Query("SELECT * FROM rank_thresholds ORDER BY sortOrder ASC")
    fun observeThresholds(): Flow<List<RankThresholdEntity>>

    @Query("SELECT * FROM rank_thresholds ORDER BY sortOrder ASC")
    suspend fun getThresholdsOnce(): List<RankThresholdEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<RankThresholdEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RankThresholdEntity)
}

// --- V3 Body Progress Module DAOs ---

@Dao
interface BodyPartStateDao {
    @Query("SELECT * FROM body_part_states")
    fun observeAllStates(): Flow<List<BodyPartStateEntity>>

    @Query("SELECT * FROM body_part_states")
    suspend fun getAllStatesOnce(): List<BodyPartStateEntity>

    @Query("SELECT * FROM body_part_states WHERE regionCode = :regionCode LIMIT 1")
    suspend fun getByRegionOnce(regionCode: String): BodyPartStateEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<BodyPartStateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BodyPartStateEntity)
}

@Dao
interface WorkoutRegionMappingDao {
    @Query("SELECT * FROM workout_region_mappings ORDER BY isExtra ASC, exerciseName ASC")
    fun observeAllMappings(): Flow<List<WorkoutRegionMappingEntity>>

    @Query("SELECT * FROM workout_region_mappings ORDER BY isExtra ASC, exerciseName ASC")
    suspend fun getAllMappingsOnce(): List<WorkoutRegionMappingEntity>

    @Query("SELECT * FROM workout_region_mappings WHERE exerciseKey = :key LIMIT 1")
    suspend fun getByKeyOnce(key: String): WorkoutRegionMappingEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<WorkoutRegionMappingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WorkoutRegionMappingEntity)
}

@Dao
interface BodyProgressEventDao {
    @Query("SELECT * FROM body_progress_events ORDER BY timestampEpochMs DESC LIMIT 120")
    fun observeRecentEvents(): Flow<List<BodyProgressEventEntity>>

    @Query("SELECT * FROM body_progress_events WHERE eventId = :eventId LIMIT 1")
    suspend fun getByIdOnce(eventId: String): BodyProgressEventEntity?

    @Query("SELECT * FROM body_progress_events WHERE date = :date")
    suspend fun getEventsForDateOnce(date: String): List<BodyProgressEventEntity>

    @Query("SELECT * FROM body_progress_events WHERE date = :date AND exerciseKey = :exerciseKey AND isMissed = 0")
    suspend fun getCompletedEventsForExerciseOnce(date: String, exerciseKey: String): List<BodyProgressEventEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(event: BodyProgressEventEntity): Long

    @Query("DELETE FROM body_progress_events WHERE eventId = :eventId")
    suspend fun deleteById(eventId: String)

    @Query("DELETE FROM body_progress_events WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

@Dao
interface BodyDailySnapshotDao {
    @Query("SELECT * FROM body_daily_snapshots ORDER BY date DESC LIMIT 30")
    fun observeRecent30Days(): Flow<List<BodyDailySnapshotEntity>>

    @Query("SELECT * FROM body_daily_snapshots ORDER BY date DESC LIMIT 30")
    suspend fun getRecent30DaysOnce(): List<BodyDailySnapshotEntity>

    @Query("SELECT * FROM body_daily_snapshots WHERE date = :date LIMIT 1")
    suspend fun getSnapshotForDateOnce(date: String): BodyDailySnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(snapshot: BodyDailySnapshotEntity)

    @Query("DELETE FROM body_daily_snapshots WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

@Dao
interface OverallProgressEventDao {
    @Query("SELECT * FROM overall_progress_events ORDER BY timestampEpochMs DESC")
    fun observeAllEvents(): Flow<List<OverallProgressEventEntity>>

    @Query("SELECT * FROM overall_progress_events")
    suspend fun getAllEventsOnce(): List<OverallProgressEventEntity>

    @Query("SELECT * FROM overall_progress_events WHERE eventId = :eventId LIMIT 1")
    suspend fun getByIdOnce(eventId: String): OverallProgressEventEntity?

    @Query("SELECT COALESCE(SUM(points), 0) FROM overall_progress_events")
    suspend fun getTotalPointsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: OverallProgressEventEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(event: OverallProgressEventEntity): Long

    @Query("DELETE FROM overall_progress_events WHERE eventId = :eventId")
    suspend fun deleteById(eventId: String)
}

@Dao
interface BodyMilestoneDao {
    @Query("SELECT * FROM body_milestones ORDER BY milestoneValue DESC")
    fun observeAllMilestones(): Flow<List<BodyMilestoneEntity>>

    @Query("SELECT * FROM body_milestones ORDER BY milestoneValue ASC")
    suspend fun getAllMilestonesOnce(): List<BodyMilestoneEntity>

    @Query("SELECT * FROM body_milestones WHERE milestoneValue = :value LIMIT 1")
    suspend fun getByValueOnce(value: Int): BodyMilestoneEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(milestone: BodyMilestoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(milestone: BodyMilestoneEntity)
}

// --- V4.0 Phase 2 DAOs ---

@Dao
interface CustomWorkoutDao {
    @Query("SELECT * FROM custom_workout_items ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CustomWorkoutItemEntity>>

    @Query("SELECT * FROM custom_workout_items ORDER BY sortOrder ASC, name ASC")
    suspend fun getAllOnce(): List<CustomWorkoutItemEntity>

    @Query("SELECT * FROM custom_workout_items WHERE isActive = 1 ORDER BY sortOrder ASC, name ASC")
    suspend fun getActiveOnce(): List<CustomWorkoutItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CustomWorkoutItemEntity>)

    @Query("DELETE FROM custom_workout_items")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY type ASC, title ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY type ASC, title ASC")
    suspend fun getAllOnce(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE habitId = :habitId LIMIT 1")
    suspend fun getByIdOnce(habitId: String): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<HabitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: HabitEntity)
}

@Dao
interface HabitOccurrenceDao {
    @Query("SELECT * FROM habit_occurrences ORDER BY timestampEpochMs DESC LIMIT 200")
    fun observeRecent(): Flow<List<HabitOccurrenceEntity>>

    @Query("SELECT * FROM habit_occurrences WHERE occurrenceId = :id LIMIT 1")
    suspend fun getByIdOnce(id: String): HabitOccurrenceEntity?

    @Query("SELECT * FROM habit_occurrences WHERE date = :date ORDER BY timestampEpochMs DESC")
    suspend fun getForDateOnce(date: String): List<HabitOccurrenceEntity>

    @Query("SELECT * FROM habit_occurrences WHERE timestampEpochMs >= :sinceMs AND timestampEpochMs <= :untilMs ORDER BY timestampEpochMs ASC")
    suspend fun getBetweenOnce(sinceMs: Long, untilMs: Long): List<HabitOccurrenceEntity>

    @Query("SELECT * FROM habit_occurrences WHERE habitId = :habitId ORDER BY date DESC")
    suspend fun getForHabitOnce(habitId: String): List<HabitOccurrenceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(occurrence: HabitOccurrenceEntity): Long
}

@Dao
interface MarketPriceStateDao {
    @Query("SELECT * FROM market_price_state WHERE id = 1")
    fun observeState(): Flow<MarketPriceStateEntity?>

    @Query("SELECT * FROM market_price_state WHERE id = 1")
    suspend fun getStateOnce(): MarketPriceStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: MarketPriceStateEntity)
}

@Dao
interface MarketPriceHistoryDao {
    @Query("SELECT * FROM market_price_history ORDER BY evaluatedAtEpochMs DESC LIMIT 30")
    fun observeHistory(): Flow<List<MarketPriceHistoryEntity>>

    @Query("SELECT * FROM market_price_history WHERE periodKey = :periodKey LIMIT 1")
    suspend fun getByPeriodOnce(periodKey: String): MarketPriceHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entry: MarketPriceHistoryEntity): Long
}

@Dao
interface AdvancedPenaltyDao {
    @Query("SELECT * FROM advanced_penalties ORDER BY CASE status WHEN 'ACTIVE' THEN 0 ELSE 1 END, createdAtEpochMs DESC LIMIT 200")
    fun observeAll(): Flow<List<AdvancedPenaltyEntity>>

    @Query("SELECT * FROM advanced_penalties WHERE status = 'ACTIVE' ORDER BY createdAtEpochMs DESC")
    suspend fun getActiveOnce(): List<AdvancedPenaltyEntity>

    @Query("SELECT * FROM advanced_penalties WHERE penaltyId = :penaltyId LIMIT 1")
    suspend fun getByIdOnce(penaltyId: String): AdvancedPenaltyEntity?

    @Query("SELECT * FROM advanced_penalties WHERE sourceEventKey = :eventKey LIMIT 1")
    suspend fun getBySourceEventKeyOnce(eventKey: String): AdvancedPenaltyEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(penalty: AdvancedPenaltyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(penalty: AdvancedPenaltyEntity)
}
