package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        DailyExerciseEntity::class,
        DailyLogEntity::class,
        PenaltyEntity::class,
        InventoryItemEntity::class,
        ActiveMissionEntity::class,
        UnlockedExtraExerciseEntity::class,
        RewardHistoryEntity::class,
        ShopPurchaseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SystemDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun dailyExerciseDao(): DailyExerciseDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun penaltyDao(): PenaltyDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun activeMissionDao(): ActiveMissionDao
    abstract fun unlockedExtraExerciseDao(): UnlockedExtraExerciseDao
    abstract fun rewardHistoryDao(): RewardHistoryDao
    abstract fun shopPurchaseDao(): ShopPurchaseDao

    companion object {
        @Volatile
        private var INSTANCE: SystemDatabase? = null

        fun getInstance(context: Context): SystemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SystemDatabase::class.java,
                    "hunter_system.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
