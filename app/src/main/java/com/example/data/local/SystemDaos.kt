package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
