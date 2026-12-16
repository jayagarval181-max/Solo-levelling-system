package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.ShopCategory
import com.example.ui.HunterSystemViewModel
import com.example.ui.components.LevelUpOverlay
import com.example.ui.components.RandomMissionModal
import com.example.ui.components.SettingsModal
import com.example.ui.components.SystemBackground
import com.example.ui.components.SystemConfirmDialog
import com.example.ui.components.SystemNotificationBanner
import com.example.ui.screens.DailyMissionScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.PenaltyScreen
import com.example.ui.screens.RewardsAndLevelScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HunterSystemTheme
import com.example.ui.theme.SystemCyan

object SystemRoutes {
    const val HOME = "home"
    const val DAILY_MISSION = "daily_mission"
    const val PENALTY = "penalty"
    const val REWARDS = "rewards"
    const val HISTORY = "history"
    const val SHOP = "shop"
    const val SHOP_SELL = "shop_sell"
    const val INVENTORY = "inventory"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HunterSystemTheme {
                HunterSystemApp()
            }
        }
    }
}

@Composable
fun HunterSystemApp(
    viewModel: HunterSystemViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    SystemBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = SystemRoutes.HOME,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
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
                        onTriggerRandomMission = { viewModel.openRandomMissionGenerator() },
                        onCompleteActiveMission = { viewModel.completeActiveMission(it) },
                        onStopRestTimer = { viewModel.stopRestTimerEarly() },
                        onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                        onOpenSettings = { viewModel.setSettingsDialogVisible(true) }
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
                        onRequestSubmit = { viewModel.requestSubmitDailyMission() }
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
                        onCompletePenalty = { viewModel.completePenalty(it) }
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

                composable(SystemRoutes.SHOP) {
                    ShopScreen(
                        state = state,
                        initialTab = ShopCategory.REST,
                        onBack = {
                            viewModel.playMenuClose()
                            navController.popBackStack()
                        },
                        onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                        onSelectCategorySound = { viewModel.playClick() },
                        onPurchaseRequest = { viewModel.requestPurchase(it) },
                        onSellRequest = { viewModel.requestSellItem(it) },
                        onStopRestTimer = { viewModel.stopRestTimerEarly() }
                    )
                }

                composable(SystemRoutes.SHOP_SELL) {
                    ShopScreen(
                        state = state,
                        initialTab = ShopCategory.SELL,
                        onBack = {
                            viewModel.playMenuClose()
                            navController.popBackStack()
                        },
                        onToggleSound = { viewModel.toggleSoundEnabled(!state.profile.soundEnabled) },
                        onSelectCategorySound = { viewModel.playClick() },
                        onPurchaseRequest = { viewModel.requestPurchase(it) },
                        onSellRequest = { viewModel.requestSellItem(it) },
                        onStopRestTimer = { viewModel.stopRestTimerEarly() }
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
                        onEquipToggle = { viewModel.toggleEquipItem(it) },
                        onUseItem = { viewModel.useInventoryItem(it) },
                        onOpenSellInShop = {
                            viewModel.playMenuOpen()
                            navController.navigate(SystemRoutes.SHOP_SELL)
                        }
                    )
                }
            }

            // Floating Holographic Notification Banner
            SystemNotificationBanner(
                notification = state.activeNotification,
                onDismiss = { viewModel.dismissNotification() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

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
                    accentColor = SystemCyan,
                    onConfirm = { viewModel.confirmSubmitDailyMission() },
                    onDismiss = { viewModel.dismissSubmitConfirm() }
                )
            }

            // Shop Purchase YES/NO Confirmation
            state.pendingPurchase?.let { product ->
                SystemConfirmDialog(
                    title = "Purchase ${product.name}?",
                    message = "Spend ${product.price} SL Coins to acquire ${product.name}? Balance after purchase: ${state.profile.slCoins - product.price} SL Coins.",
                    accentColor = GoldCoin,
                    onConfirm = { viewModel.confirmPurchase() },
                    onDismiss = { viewModel.dismissPurchaseDialog() }
                )
            }

            // Sell Item Offer YES/NO Confirmation
            state.pendingSellOffer?.let { offer ->
                SystemConfirmDialog(
                    title = "Sell ${offer.item.name}?",
                    message = "System Buyback Offer: ${offer.offeredPrice} SL Coins (Value Range: ${offer.item.minSellPrice}–${offer.item.maxSellPrice}). Confirm sale?",
                    accentColor = GoldCoin,
                    onConfirm = { viewModel.confirmSellItem() },
                    onDismiss = { viewModel.dismissSellDialog() }
                )
            }

            // Level-Up Celebration Modal
            state.levelUpCelebration?.let { celebration ->
                LevelUpOverlay(
                    event = celebration,
                    onDismiss = { viewModel.dismissLevelUpCelebration() }
                )
            }

            // Player Name & Sound Settings Modal
            if (state.showSettingsDialog) {
                SettingsModal(
                    currentName = state.profile.playerName,
                    soundEnabled = state.profile.soundEnabled,
                    onSaveName = { viewModel.updatePlayerName(it) },
                    onToggleSound = { viewModel.toggleSoundEnabled(it) },
                    onDismiss = { viewModel.setSettingsDialogVisible(false) }
                )
            }
        }
    }
}
