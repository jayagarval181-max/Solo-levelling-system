package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.SystemRepository
import com.example.data.local.DailyLogEntity
import com.example.data.local.SystemDatabase
import com.example.domain.RpgCatalog
import com.example.util.DateUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SystemRepositoryTest {

    private lateinit var db: SystemDatabase
    private lateinit var repo: SystemRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SystemDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SystemRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `initialization seeds 5 core exercises and prevents duplicate submit`() = runTest {
        val now = System.currentTimeMillis()
        val today = DateUtils.todayKey(now)
        repo.ensureInitializedAndEvaluate(now)

        val exercises = repo.observeTodayExercises(today).first()
        assertEquals(5, exercises.size)

        // Complete all 5 exercises + water + good habit
        exercises.forEach { repo.toggleExerciseCompleted(it.id, now) }
        repo.addWater(3000, now)
        repo.updateHabitStatus("GOOD", "Solid session", now)

        val firstSubmit = repo.submitDailyMission(now)
        assertNotNull(firstSubmit)
        assertTrue(firstSubmit!!.allRequirementsMet)
        assertNull(firstSubmit.penaltyGenerated)

        // Second submission on same day must be blocked
        val duplicateSubmit = repo.submitDailyMission(now)
        assertNull(duplicateSubmit)
    }

    @Test
    fun `registration preserves existing V1 progression and daily login prevents same day duplicates`() = runTest {
        val now = System.currentTimeMillis()
        repo.ensureInitializedAndEvaluate(now)

        val regResult = repo.registerPlayer("Jin-Woo", "Sung", "03/08/1999", now)
        assertTrue(regResult.isSuccess)
        assertEquals("Jin-Woo Sung", repo.observeProfile().first().playerName)

        val firstClaim = repo.claimDailyLoginReward(now)
        assertTrue(firstClaim.isSuccess)
        assertEquals(120, repo.observeProfile().first().slCoins)

        val duplicateClaim = repo.claimDailyLoginReward(now)
        assertTrue(duplicateClaim.isFailure)
    }

    @Test
    fun `shop purchase deducts coins, adds mobile time, and prevents selling equipped item`() = runTest {
        val now = System.currentTimeMillis()
        repo.ensureInitializedAndEvaluate(now)

        val tea = RpgCatalog.shopProducts.first { it.id == "treat_tea" }
        val res = repo.purchaseProduct(tea, now)
        assertTrue(res.isSuccess)

        val profileAfterBuy = repo.observeProfile().first()
        assertEquals(70, profileAfterBuy.slCoins) // 100 starter - 30 tea

        // Mobile Time purchase adds balance and starts countdown
        val mobile = RpgCatalog.shopProducts.first { it.id == "mobile_15" }
        assertTrue(repo.purchaseProduct(mobile, now).isSuccess)
        assertEquals(15, repo.observeProfile().first().mobileTimeBalanceMinutes)
        assertEquals(15, repo.startMobileTime(15, now).getOrNull())
        assertEquals(0, repo.observeProfile().first().mobileTimeBalanceMinutes)

        // Attempting to sell equipped starter dagger must fail
        val equippedSale = repo.sellItem("weapon_bronze_dagger", 50)
        assertTrue(equippedSale.isFailure)

        // Unequip then sell succeeds
        val unequip = repo.toggleEquipItem("weapon_bronze_dagger")
        assertTrue(unequip.isSuccess)
        val validSale = repo.sellItem("weapon_bronze_dagger", 50)
        assertTrue(validSale.isSuccess)
        assertEquals(90, repo.observeProfile().first().slCoins) // 70 - 30 + 50
    }

    @Test
    fun `24h auto evaluation and 15 day pruning keep inventory intact`() = runTest {
        val now = System.currentTimeMillis()
        repo.ensureInitializedAndEvaluate(now)

        val twoDaysAgo = DateUtils.daysAgoKey(2, now)
        val twentyDaysAgo = DateUtils.daysAgoKey(20, now)
        db.dailyLogDao().upsert(
            DailyLogEntity(
                date = twoDaysAgo,
                waterIntakeMl = 500,
                habitStatus = "MISSED",
                isSubmitted = false,
                createdAtEpochMs = now - 48L * 60L * 60L * 1000L
            )
        )
        db.dailyLogDao().upsert(
            DailyLogEntity(
                date = twentyDaysAgo,
                isSubmitted = true,
                createdAtEpochMs = now - 20L * 24L * 60L * 60L * 1000L
            )
        )

        val generated = repo.ensureInitializedAndEvaluate(now)
        assertTrue(generated.isNotEmpty())
        assertFalse(repo.observeInventory().first().isEmpty())
        val historyDates = repo.observeRecent15DaysHistory().first().map { it.date }
        assertFalse(historyDates.contains(twentyDaysAgo))
        assertTrue(historyDates.contains(twoDaysAgo))
    }
}
