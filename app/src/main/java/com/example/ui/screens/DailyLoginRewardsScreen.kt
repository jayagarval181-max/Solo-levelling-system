package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.DailyLoginRewardDay
import com.example.domain.RpgCatalog
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.LootChestArt
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloGoldBorder
import com.example.ui.theme.HoloSilverBorder
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.SubtleSilver
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DailyLoginRewardsScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onClaimToday: () -> Unit,
    onOpenDropRates: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val claimedDays = state.loginClaimsCurrentCycle.map { it.dayNumber }.toSet()
    val currentTargetDay = state.profile.loginCycleDayIndex.coerceIn(1, 7)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "DAILY LOGIN REWARDS",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.6f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "7-DAY WEEKLY CYCLE #${state.profile.loginCycleNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (state.canClaimDailyLoginToday) {
                                    "Day $currentTargetDay reward is ready to collect."
                                } else {
                                    "Today's reward collected! Return tomorrow for Day $currentTargetDay."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = onOpenDropRates,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated)
                                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                                .testTag("daily_login_drop_rates_button")
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = "Loot Box drop rates", tint = accent)
                        }
                    }
                }
            }

            items(RpgCatalog.weeklyLoginRewards, key = { it.dayNumber }) { reward ->
                val isCollected = claimedDays.contains(reward.dayNumber)
                val isTodayClaimable = !isCollected &&
                    reward.dayNumber == currentTargetDay &&
                    state.canClaimDailyLoginToday

                DailyLoginDayCard(
                    reward = reward,
                    isCollected = isCollected,
                    isClaimable = isTodayClaimable,
                    onClaim = onClaimToday
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DailyLoginDayCard(
    reward: DailyLoginRewardDay,
    isCollected: Boolean,
    isClaimable: Boolean,
    onClaim: () -> Unit
) {
    val isGoldChest = reward.dayNumber == 7
    val isSilverChest = reward.dayNumber == 6
    val cardBorder = when {
        isClaimable && isGoldChest -> GoldCoin
        isClaimable -> LocalSystemAccent.current
        isCollected -> EmeraldSuccess.copy(alpha = 0.6f)
        isGoldChest -> HoloGoldBorder
        isSilverChest -> HoloSilverBorder
        else -> HoloBorderDim
    }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = cardBorder,
        animateBorder = isClaimable,
        contentPadding = PaddingValues(14.dp),
        testTag = "daily_login_day_${reward.dayNumber}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (reward.isLootBox) {
                LootChestArt(isGold = isGoldChest, size = 48.dp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = reward.title,
                    tint = GoldCoin,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAY ${reward.dayNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isGoldChest -> GoldCoin
                        isSilverChest -> SubtleSilver
                        else -> LocalSystemAccent.current
                    }
                )
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = when {
                        isCollected -> "Status: COLLECTED"
                        isClaimable -> "Status: AVAILABLE TODAY"
                        else -> "Status: LOCKED"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        isCollected -> EmeraldSuccess
                        isClaimable -> GoldCoin
                        else -> TextMuted
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                isCollected -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldSuccess.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Collected",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("COLLECTED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
                isClaimable -> {
                    HoloPrimaryButton(
                        text = "CLAIM",
                        onClick = onClaim,
                        accentColor = if (isGoldChest) GoldCoin else LocalSystemAccent.current,
                        testTag = "claim_daily_login_button"
                    )
                }
                else -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelNavyElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("LOCKED", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }
    }
}
