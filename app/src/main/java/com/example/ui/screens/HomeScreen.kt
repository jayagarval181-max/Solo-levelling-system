package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActiveMissionEntity
import com.example.domain.RpgCalculations
import com.example.ui.HunterSystemUiState
import com.example.ui.components.CoinBadge
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.LootChestArt
import com.example.ui.components.MobileTimeTimerBanner
import com.example.ui.components.RankBadge
import com.example.ui.components.RestTimerBanner
import com.example.ui.components.rankColor
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.IceHolo
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    state: HunterSystemUiState,
    onOpenShop: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenDailyLogin: () -> Unit,
    onOpenRankStatus: () -> Unit,
    onOpenDailyMission: () -> Unit,
    onOpenPenalty: () -> Unit,
    onOpenRewardsAndLevel: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBodyProgress: () -> Unit,
    onTriggerRandomMission: () -> Unit,
    onCompleteActiveMission: (String) -> Unit,
    onStopRestTimer: () -> Unit,
    onStopMobileTimer: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val expFractionRaw = (state.profile.currentExp.toFloat() / state.expRequiredForNextLevel.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedExpProgress by animateFloatAsState(
        targetValue = expFractionRaw,
        animationSpec = tween(550),
        label = "exp_bar"
    )

    val coreTotal = state.todayExercises.count { !it.isExtra }.coerceAtLeast(5)
    val requiredCore = RpgCalculations.requiredCoreWorkouts(coreTotal, state.todayLog.workoutReducedBy)
    val completedWorkouts = state.todayExercises.count { it.isCompleted }
    val totalWorkouts = state.todayExercises.size.coerceAtLeast(5)
    val pendingRandoms = state.activeMissions.filter { !it.isCompleted }
    val rankColor = rankColor(state.currentRankSpec.code)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 640.dp

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Action Row: Shop button at top-left, Sound/Settings center, Inventory opposite Shop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopNavChipButton(
                    label = "SHOP",
                    icon = Icons.Rounded.Storefront,
                    accent = GoldCoin,
                    onClick = onOpenShop,
                    testTag = "home_shop_button"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelNavyElevated)
                            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                            .testTag("home_sound_button")
                    ) {
                        Icon(
                            imageVector = if (state.profile.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Toggle sound",
                            tint = if (state.profile.soundEnabled) accent else TextMuted
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelNavyElevated)
                            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Player settings",
                            tint = accent
                        )
                    }
                }

                TopNavChipButton(
                    label = "INVENTORY",
                    icon = Icons.Rounded.Backpack,
                    accent = accent,
                    onClick = onOpenInventory,
                    testTag = "home_inventory_button"
                )
            }

            // Clickable Player Status Holographic Panel -> Opens Hunter Rank Status
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accent.copy(alpha = 0.65f),
                animateBorder = true,
                onClick = onOpenRankStatus,
                contentPadding = PaddingValues(0.dp),
                testTag = "player_status_panel"
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_system_hero_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.24f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xBB070E20),
                                        Color(0xEA081126)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hunter_crest),
                                contentDescription = "Hunter crest avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, accent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "[PLAYER STATUS • TAP FOR RANK]",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = state.displayFullName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RankBadge(rankCode = state.currentRankSpec.code, size = 24.dp)
                                    Text(
                                        text = "${state.currentRankSpec.code}-RANK • ${state.currentRankSpec.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = rankColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "LV.${state.profile.level}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = IceHolo
                                )
                                CoinBadge(slCoins = state.profile.slCoins)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "EXPERIENCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${state.profile.currentExp} / ${state.expRequiredForNextLevel} EXP",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { animatedExpProgress },
                            color = accent,
                            trackColor = PanelNavyElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Need ${(state.expRequiredForNextLevel - state.profile.currentExp).coerceAtLeast(0)} EXP to Lv.${state.profile.level + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            val activeTag = when {
                                state.todayLog.isRecoveryDay -> "RECOVERY DAY" to EmeraldSuccess
                                state.todayLog.isPenaltyProtected -> "SHIELD ACTIVE" to GoldCoin
                                state.todayLog.isWorkoutProtected -> "WORKOUT PROTECTED" to accent
                                state.todayLog.workoutReducedBy > 0 -> "TARGET $requiredCore/$coreTotal" to ElectricBlue
                                else -> null
                            }
                            activeTag?.let { (label, tagColor) ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tagColor
                                )
                            }
                        }

                        if (state.profile.mobileTimeBalanceMinutes > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalPurple.copy(alpha = 0.16f))
                                    .border(1.dp, RoyalPurple.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = "Mobile Time balance",
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Mobile Time Available: ${state.profile.mobileTimeBalanceMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalPurple
                                )
                            }
                        }
                    }
                }
            }

            // Active Rest & Mobile Time Countdown Timers
            RestTimerBanner(
                remainingSeconds = state.restRemainingSeconds,
                restTitle = state.profile.activeRestTitle,
                onStopEarly = onStopRestTimer
            )
            MobileTimeTimerBanner(
                remainingSeconds = state.mobileTimeRemainingSeconds,
                onStopEarly = onStopMobileTimer
            )

            // V2.0 Daily Login Rewards Banner
            val dayIdx = state.profile.loginCycleDayIndex.coerceIn(1, 7)
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (state.canClaimDailyLoginToday) GoldCoin else HoloBorderDim,
                animateBorder = state.canClaimDailyLoginToday,
                onClick = onOpenDailyLogin,
                contentPadding = PaddingValues(14.dp),
                testTag = "nav_daily_login_card"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (dayIdx >= 6) {
                            LootChestArt(isGold = dayIdx == 7, size = 40.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GoldCoin.copy(alpha = 0.14f))
                                    .border(1.dp, GoldCoin.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Daily Login Rewards",
                                    tint = GoldCoin,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DAILY LOGIN REWARDS",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (state.canClaimDailyLoginToday) {
                                    "Day $dayIdx of 7 ready to claim!"
                                } else {
                                    "Collected today • Next up: Day $dayIdx"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.canClaimDailyLoginToday) GoldCoin else TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.canClaimDailyLoginToday) "CLAIM REWARD" else "CALENDAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.canClaimDailyLoginToday) GoldCoin else accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background((if (state.canClaimDailyLoginToday) GoldCoin else accent).copy(alpha = 0.16f))
                            .border(
                                1.dp,
                                (if (state.canClaimDailyLoginToday) GoldCoin else accent).copy(alpha = 0.7f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Four Main Navigation Options
            Text(
                text = "SYSTEM MODULES",
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )

            val dailySubtitle = if (state.todayLog.isSubmitted) {
                "Report Submitted"
            } else {
                "$completedWorkouts/$totalWorkouts Exercises"
            }
            val penaltySubtitle = if (state.activePenaltyCount > 0) {
                "${state.activePenaltyCount} Active Penalty"
            } else {
                "All Clear"
            }

            val bodyProgressSubtitle = if (state.unclaimedBodyMilestonesCount > 0) {
                "${state.overallHunterPoints} Pts • ${state.unclaimedBodyMilestonesCount} Claim!"
            } else {
                "${state.overallHunterPoints} Pts • 8 Regions"
            }

            val navCards = listOf(
                HomeNavOption(
                    title = "Daily Mission",
                    subtitle = dailySubtitle,
                    icon = Icons.Rounded.FitnessCenter,
                    accent = accent,
                    testTag = "nav_daily_mission_card",
                    onClick = onOpenDailyMission
                ),
                HomeNavOption(
                    title = "Penalty System",
                    subtitle = penaltySubtitle,
                    icon = Icons.Rounded.Warning,
                    accent = if (state.activePenaltyCount > 0) PenaltyCrimson else EmeraldSuccess,
                    testTag = "nav_penalty_card",
                    onClick = onOpenPenalty
                ),
                HomeNavOption(
                    title = "Reward & Level",
                    subtitle = "${state.rewardHistory.size} Rewards Earned",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = GoldCoin,
                    testTag = "nav_rewards_card",
                    onClick = onOpenRewardsAndLevel
                ),
                HomeNavOption(
                    title = "Activity / History",
                    subtitle = "15-Day Log (${state.activityHistory15Days.size}d)",
                    icon = Icons.Rounded.History,
                    accent = ElectricBlue,
                    testTag = "nav_history_card",
                    onClick = onOpenHistory
                ),
                HomeNavOption(
                    title = "Body Progress",
                    subtitle = bodyProgressSubtitle,
                    icon = Icons.Rounded.AccessibilityNew,
                    accent = if (state.unclaimedBodyMilestonesCount > 0) GoldCoin else MonarchViolet,
                    testTag = "nav_body_progress_card",
                    onClick = onOpenBodyProgress
                )
            )

            if (isWide) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleCard(option = navCards[0], modifier = Modifier.weight(1f))
                        HomeModuleCard(option = navCards[1], modifier = Modifier.weight(1f))
                        HomeModuleCard(option = navCards[2], modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleCard(option = navCards[3], modifier = Modifier.weight(1f))
                        HomeModuleCard(option = navCards[4], modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleCard(option = navCards[0], modifier = Modifier.weight(1f))
                        HomeModuleCard(option = navCards[1], modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleCard(option = navCards[2], modifier = Modifier.weight(1f))
                        HomeModuleCard(option = navCards[3], modifier = Modifier.weight(1f))
                    }
                    HomeModuleWideCard(
                        option = navCards[4],
                        badgeText = if (state.unclaimedBodyMilestonesCount > 0) {
                            "${state.unclaimedBodyMilestonesCount} REWARD"
                        } else {
                            "30D MAP"
                        }
                    )
                }
            }

            // Active Random Missions Section (only shown if user accepted any)
            if (pendingRandoms.isNotEmpty()) {
                Text(
                    text = "ACTIVE RANDOM MISSIONS (${pendingRandoms.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MonarchViolet
                )
                pendingRandoms.forEach { mission ->
                    ActiveRandomMissionCard(
                        mission = mission,
                        onComplete = { onCompleteActiveMission(mission.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Random Mission Button near the bottom
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accent,
                animateBorder = true,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BONUS QUEST GENERATOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = "Need quick SL Coins?",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    HoloPrimaryButton(
                        text = "RANDOM MISSION",
                        onClick = onTriggerRandomMission,
                        accentColor = accent,
                        testTag = "random_mission_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private data class HomeNavOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun TopNavChipButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(PanelNavyElevated)
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}

@Composable
private fun HomeModuleCard(
    option: HomeNavOption,
    modifier: Modifier = Modifier
) {
    HoloPanel(
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        borderColor = option.accent.copy(alpha = 0.7f),
        onClick = option.onClick,
        testTag = option.testTag,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(option.accent.copy(alpha = 0.14f))
                .border(1.dp, option.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = option.title,
                tint = option.accent,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = option.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = option.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = option.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeModuleWideCard(
    option: HomeNavOption,
    badgeText: String,
    modifier: Modifier = Modifier
) {
    HoloPanel(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        borderColor = option.accent.copy(alpha = 0.78f),
        onClick = option.onClick,
        testTag = option.testTag,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(option.accent.copy(alpha = 0.14f))
                        .border(1.dp, option.accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.title,
                        tint = option.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = option.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = option.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(option.accent.copy(alpha = 0.15f))
                    .border(1.dp, option.accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ActiveRandomMissionCard(
    mission: ActiveMissionEntity,
    onComplete: () -> Unit
) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MonarchViolet.copy(alpha = 0.75f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${mission.coinReward} SL Coins  •  +${mission.expReward} EXP",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            HoloPrimaryButton(
                text = "DONE",
                onClick = onComplete,
                accentColor = EmeraldSuccess,
                testTag = "complete_random_mission_${mission.id}"
            )
        }
    }
}
