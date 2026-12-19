package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.Phase2Rules
import com.example.domain.ShopCategory
import com.example.ui.HunterSystemViewModel
import com.example.ui.components.ActionEffectOverlay
import com.example.ui.components.AwakeningOverlay
import com.example.ui.components.LevelUpOverlay
import com.example.ui.components.LootBoxOpeningOverlay
import com.example.ui.components.LootBoxProbabilitiesDialog
import com.example.ui.components.RandomMissionModal
import com.example.ui.components.RankUpOverlay
import com.example.ui.components.SystemBackground
import com.example.ui.components.SystemConfirmDialog
import com.example.ui.components.SystemNotificationBanner
import com.example.ui.screens.AuthRegistrationScreen
import com.example.ui.screens.BodyProgressScreen
import com.example.ui.screens.DailyLoginRewardsScreen
import com.example.ui.screens.DailyMissionScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HunterRankScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.PenaltyScreen
import com.example.ui.screens.RewardsAndLevelScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WorkoutCustomizationScreen
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HunterSystemTheme
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SystemThemeAccent

object SystemRoutes {
    const val HOME = "home"
    const val DAILY_MISSION = "daily_mission"
    const val CUSTOMIZE_WORKOUT = "customize_workout"
    const val PENALTY = "penalty"
    const val REWARDS = "rewards"
    const val HISTORY = "history"
    const val BODY_PROGRESS = "body_progress"
    const val SHOP = "shop"
    const val SHOP_SELL = "shop_sell"
    const val INVENTORY = "inventory"
    const val DAILY_LOGIN = "daily_login"
    const val RANK_STATUS = "rank_status"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HunterSystemApp()
        }
    }
}

@Composable
fun HunterSystemApp(
    viewModel: HunterSystemViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val themeAccent = SystemThemeAccent.fromKey(state.profile.themeAccent)

    HunterSystemTheme(themeAccent = themeAccent) {
        val accent = LocalSystemAccent.current
        SystemBackground(rankCode = state.currentRankSpec.code) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    !state.isLoaded -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = accent,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "[SYSTEM // INITIALIZING PLAYER DATA]",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                    }

                    !state.profile.isRegistered || !state.profile.isLoggedIn -> {
                        AuthRegistrationScreen(
                            profile = state.profile,
                            onSubmitRegistration = { first, surname, dob ->
                                viewModel.registerAndAwaken(first, surname, dob)
                            },
                            onLoginExisting = {
                                viewModel.loginSavedPlayer()
                            }
                        )
                    }

                    else -> {
                        NavHost(
                            navController = navController,
                            startDestination = SystemRoutes.HOME,
                            enterTransition = {
                                fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))
                            },
                            exitTransition = {
                                fadeOut(tween(180)) + scaleOut(targetScale = 0.98f, animationSpec = tween(180))
                            },
                            popEnterTransition = {
                                fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))
                            },
                            popExitTransition = {
                                fadeOut(tween(180)) + scaleOut(targetScale = 0.95f, animationSpec = tween(180))
                            }
                        ) {
                            composable(SystemRoutes.HOME) {
                                HomeScreen(
                                    state = state,
                                    onOpenShop = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.SHOP)
                                    },
                                    onOpenInventory = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.INVENTORY)
                                    },
                                    onOpenDailyLogin = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.DAILY_LOGIN)
                                    },
                                    onOpenRankStatus = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.RANK_STATUS)
                                    },
                                    onOpenDailyMission = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.DAILY_MISSION)
                                    },
                                    onOpenPenalty = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.PENALTY)
                                    },
                                    onOpenRewardsAndLevel = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.REWARDS)
                                    },
                                    onOpenHistory = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.HISTORY)
                                    },
                                    onOpenBodyProgress = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.BODY_PROGRESS)
                                    },
                                    onTriggerRandomMission = { viewModel.openRandomMissionGenerator() },
                                    onCompleteActiveMission = { viewModel.completeActiveMission(it) },
                                    onStopRestTimer = { viewModel.stopRestTimerEarly() },
                                    onStopMobileTimer = { viewModel.stopMobileTimeEarly() },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onOpenSettings = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.SETTINGS)
                                    }
                                )
                            }

                            composable(SystemRoutes.DAILY_MISSION) {
                                DailyMissionScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onToggleExercise = { viewModel.toggleExercise(it) },
                                    onAdjustWater = { viewModel.adjustWaterIntake(it) },
                                    onAdjustWaterTarget = { viewModel.adjustWaterTarget(it) },
                                    onUpdateHabit = { status, note -> viewModel.updateHabit(status, note) },
                                    onRequestSubmit = { viewModel.requestSubmitDailyMission() },
                                    onOpenCustomizeWorkout = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.CUSTOMIZE_WORKOUT)
                                    },
                                    onSaveHabit = { id, title, desc, type, score, exp, penalty ->
                                        viewModel.saveHabit(id, title, desc, type, score, exp, penalty)
                                    },
                                    onArchiveHabit = { viewModel.archiveHabit(it) },
                                    onCompleteGoodHabit = { id, note -> viewModel.completeGoodHabit(id, note) },
                                    onRecordBadHabit = { id, note -> viewModel.recordBadHabit(id, note) },
                                    onUpdateMarketRules = { normal, high, cap ->
                                        viewModel.updateMarketRules(normal, high, cap)
                                    }
                                )
                            }

                            composable(SystemRoutes.CUSTOMIZE_WORKOUT) {
                                WorkoutCustomizationScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onOpenShop = {
                                        viewModel.playMenuOpen()
                                        navController.navigate(SystemRoutes.SHOP)
                                    },
                                    onSaveWorkout = { items, applyToday ->
                                        viewModel.saveCustomWorkout(items, applyToday)
                                        navController.popBackStack()
                                    },
                                    onResetDefault = { applyToday ->
                                        viewModel.resetCustomWorkoutToDefault(applyToday)
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(SystemRoutes.PENALTY) {
                                PenaltyScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onCompletePenalty = { penalty, useAlt ->
                                        viewModel.requestCompletePenalty(penalty, useAlt)
                                    },
                                    onCompleteAdvancedPenalty = { penaltyId ->
                                        viewModel.completeAdvancedPenalty(penaltyId)
                                    }
                                )
                            }

                            composable(SystemRoutes.REWARDS) {
                                RewardsAndLevelScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) }
                                )
                            }

                            composable(SystemRoutes.HISTORY) {
                                HistoryScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) }
                                )
                            }

                            composable(SystemRoutes.BODY_PROGRESS) {
                                BodyProgressScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onSelectRegion = { viewModel.selectBodyRegion(it) },
                                    onToggleViewSide = { viewModel.toggleBodyViewSide(it) },
                                    onUpdateMapping = { key, regions ->
                                        viewModel.updateWorkoutRegionMapping(key, regions)
                                    },
                                    onClaimMilestone = { viewModel.claimBodyProgressMilestone(it) },
                                    onDismissError = { viewModel.dismissBodyProgressError() }
                                )
                            }

                            composable(SystemRoutes.SHOP) {
                                ShopScreen(
                                    state = state,
                                    initialTab = ShopCategory.REST,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onSelectSound = { viewModel.playClick() },
                                    onPurchaseRequest = { viewModel.requestPurchase(it) },
                                    onStopRestTimer = { viewModel.stopRestTimerEarly() },
                                    onStartMobileTime = { viewModel.startMobileTimeSession(it) },
                                    onStopMobileTimer = { viewModel.stopMobileTimeEarly() }
                                )
                            }

                            // Legacy sell route directs cleanly into redesigned Inventory where SALE lives
                            composable(SystemRoutes.SHOP_SELL) {
                                InventoryScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onSelectSound = { viewModel.playClick() },
                                    onEquipToggle = { viewModel.toggleEquipItem(it) },
                                    onUseItem = { viewModel.useInventoryItem(it) },
                                    onSellRequest = { viewModel.requestSellItem(it) },
                                    onOpenDropRates = { viewModel.setLootBoxProbabilitiesVisible(true) }
                                )
                            }

                            composable(SystemRoutes.INVENTORY) {
                                InventoryScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onSelectSound = { viewModel.playClick() },
                                    onEquipToggle = { viewModel.toggleEquipItem(it) },
                                    onUseItem = { viewModel.useInventoryItem(it) },
                                    onSellRequest = { viewModel.requestSellItem(it) },
                                    onOpenDropRates = { viewModel.setLootBoxProbabilitiesVisible(true) }
                                )
                            }

                            composable(SystemRoutes.DAILY_LOGIN) {
                                DailyLoginRewardsScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onClaimToday = { viewModel.claimDailyLoginReward() },
                                    onOpenDropRates = { viewModel.setLootBoxProbabilitiesVisible(true) }
                                )
                            }

                            composable(SystemRoutes.RANK_STATUS) {
                                HunterRankScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onUpdateThreshold = { viewModel.updateRankThreshold(it) },
                                    onResetThresholds = { viewModel.resetRankThresholds() }
                                )
                            }

                            composable(SystemRoutes.SETTINGS) {
                                SettingsScreen(
                                    state = state,
                                    onBack = {
                                        viewModel.playMenuClose()
                                        navController.popBackStack()
                                    },
                                    onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                                    onUpdateProfileNames = { first, surname ->
                                        viewModel.updateProfileNames(first, surname)
                                    },
                                    onToggleDobPrivacy = { viewModel.toggleDobPrivacyMasked(it) },
                                    onToggleNotifications = { viewModel.toggleNotificationsEnabled(it) },
                                    onSelectThemeAccent = { viewModel.setThemeAccent(it) },
                                    onAdjustWaterTarget = { viewModel.adjustWaterTarget(it) },
                                    onSetAutoEvalHours = { viewModel.setAutoEvalHours(it) },
                                    onLogout = { viewModel.logout() }
                                )
                            }
                        }
                    }
                }

                // Full-screen Action Kinetic VFX & Feedback Banner
                ActionEffectOverlay(
                    effect = state.activeActionEffect,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Holographic Notification Banner
                SystemNotificationBanner(
                    notification = state.activeNotification,
                    onDismiss = { viewModel.dismissNotification() },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // V2 Awakening Overlay after Login/Registration
                if (state.showAwakeningAnimation) {
                    AwakeningOverlay(
                        playerFullName = state.displayFullName,
                        rankCode = state.currentRankSpec.code,
                        onDismiss = { viewModel.dismissAwakeningAnimation() }
                    )
                }

                // Random Mission Accept/Reject System Modal
                state.pendingRandomMission?.let { mission ->
                    RandomMissionModal(
                        mission = mission,
                        onAccept = { viewModel.acceptRandomMission() },
                        onReject = { viewModel.rejectRandomMission() }
                    )
                }

                // Daily Mission Submit YES/NO Confirmation
                if (state.pendingSubmitConfirm) {
                    SystemConfirmDialog(
                        title = "Submit Daily Report?",
                        message = "Once submitted, today's report is locked to prevent duplicate entries. Incomplete requirements will be evaluated by the Penalty System.",
                        accentColor = accent,
                        onConfirm = { viewModel.confirmSubmitDailyMission() },
                        onDismiss = { viewModel.dismissSubmitConfirm() }
                    )
                }

                // Shop Purchase YES/NO Confirmation
                state.pendingPurchase?.let { product ->
                    val mState = state.marketPriceState
                    val effectivePrice = Phase2Rules.computeAdjustedPrice(
                        basePrice = product.price,
                        increasePercent = mState.currentIncreasePercent,
                        maxCapPercent = mState.maxCapPercent
                    )
                    val priceNote = if (effectivePrice > product.price) {
                        "$effectivePrice SL Coins (base ${product.price}, +${mState.currentIncreasePercent}% Market Adjustment)"
                    } else {
                        "$effectivePrice SL Coins"
                    }
                    SystemConfirmDialog(
                        title = "Purchase ${product.name}?",
                        message = "Spend $priceNote to acquire ${product.name}? Balance after purchase: ${state.profile.slCoins - effectivePrice} SL Coins.",
                        accentColor = GoldCoin,
                        onConfirm = { viewModel.confirmPurchase() },
                        onDismiss = { viewModel.dismissPurchaseDialog() }
                    )
                }

                // Sell Item Fixed Price YES/NO Confirmation
                state.pendingSellOffer?.let { offer ->
                    val remainingQty = (offer.item.quantity - 1).coerceAtLeast(0)
                    SystemConfirmDialog(
                        title = "Sell ${offer.item.name}?",
                        message = "Sell 1 × ${offer.item.name} for ${offer.offeredPrice} SL Coins (Fixed Value)? Remaining quantity after sale: $remainingQty.",
                        accentColor = GoldCoin,
                        onConfirm = { viewModel.confirmSellItem() },
                        onDismiss = { viewModel.dismissSellDialog() }
                    )
                }

                // Penalty Coin / Item Deduction YES/NO Confirmation
                state.pendingPenaltyConfirm?.let { confirm ->
                    val penalty = confirm.penalty
                    val isCoinPenalty = penalty.penaltyType == "COINS"
                    SystemConfirmDialog(
                        title = if (isCoinPenalty) "Pay ${penalty.coinCost} SL Coins?" else "Submit ${penalty.requiredItemName}?",
                        message = if (isCoinPenalty) {
                            "Spend ${penalty.coinCost} SL Coins to resolve '${penalty.title}' and earn +${penalty.expReward} EXP?"
                        } else {
                            "Consume 1 × ${penalty.requiredItemName} from your Inventory to resolve '${penalty.title}' and earn +${penalty.expReward} EXP?"
                        },
                        accentColor = if (isCoinPenalty) GoldCoin else RoyalPurple,
                        onConfirm = { viewModel.confirmPenaltyAction() },
                        onDismiss = { viewModel.dismissPenaltyConfirm() }
                    )
                }

                // Loot Box Opening & Reveal Overlay
                state.lootBoxReveal?.let { outcome ->
                    LootBoxOpeningOverlay(
                        outcome = outcome,
                        onDismiss = { viewModel.dismissLootBoxReveal() }
                    )
                }

                // Loot Box Drop Rates Modal
                if (state.showLootBoxProbabilities) {
                    LootBoxProbabilitiesDialog(
                        onDismiss = { viewModel.setLootBoxProbabilitiesVisible(false) }
                    )
                }

                // Rank-Up Celebration Modal (takes priority; Level-Up shows after if both occurred)
                val activeRankUp = state.rankUpCelebration
                if (activeRankUp != null) {
                    RankUpOverlay(
                        event = activeRankUp,
                        onDismiss = { viewModel.dismissRankUpCelebration() }
                    )
                } else {
                    state.levelUpCelebration?.let { celebration ->
                        LevelUpOverlay(
                            event = celebration,
                            onDismiss = { viewModel.dismissLevelUpCelebration() }
                        )
                    }
                }
            }
        }
    }
}
