package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.RewardHistoryEntity
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.RankBadge
import com.example.ui.components.SystemHeaderBar
import com.example.ui.components.rankColor
import com.example.ui.components.rarityColor
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.IceHolo
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MonarchViolet
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils

@Composable
fun RewardsAndLevelScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val expFractionRaw = (state.profile.currentExp.toFloat() / state.expRequiredForNextLevel.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedExp by animateFloatAsState(
        targetValue = expFractionRaw,
        animationSpec = tween(500),
        label = "reward_exp_bar"
    )
    val expRemaining = (state.expRequiredForNextLevel - state.profile.currentExp).coerceAtLeast(0)
    val equippedItems = state.inventory.filter { it.isEquipped }
    val currentRankColor = rankColor(state.currentRankSpec.code)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "REWARD & LEVEL",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.65f),
                    animateBorder = true,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(PanelNavyElevated)
                                .border(2.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LV", style = MaterialTheme.typography.labelSmall, color = accent)
                                Text(
                                    "${state.profile.level}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RankBadge(rankCode = state.currentRankSpec.code, size = 24.dp)
                                Text(
                                    text = "${state.currentRankSpec.code}-RANK • ${state.currentRankSpec.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = currentRankColor
                                )
                            }
                            Text(
                                text = state.displayFullName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.profile.slCoins} Total SL Coins • ${state.profile.totalExpEarned} Total EXP",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldCoin
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CURRENT EXP: ${state.profile.currentExp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = "NEXT LEVEL: ${state.expRequiredForNextLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceHolo
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { animatedExp },
                        color = accent,
                        trackColor = PanelNavyElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$expRemaining EXP needed to reach Level ${state.profile.level + 1} (unlocks a random System Reward!)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (equippedItems.isNotEmpty()) {
                item {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MonarchViolet.copy(alpha = 0.7f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = "EQUIPPED GEAR",
                            style = MaterialTheme.typography.labelLarge,
                            color = MonarchViolet
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        equippedItems.forEach { eq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${eq.equipSlot}: ${eq.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = eq.rarity,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rarityColor(eq.rarity)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LEVEL-UP & REWARDS HISTORY (${state.rewardHistory.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldCoin
                    )
                }
            }

            if (state.rewardHistory.isEmpty()) {
                item {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = HoloBorderDim,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "No Level-Up Rewards Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Complete daily workouts, habits, and random missions to reach Level 2 and claim your first random reward.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.rewardHistory, key = { it.id }) { reward ->
                    RewardHistoryCard(reward = reward)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun RewardHistoryCard(reward: RewardHistoryEntity) {
    val accent = rarityColor(reward.rarity)
    val themeAccent = LocalSystemAccent.current
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.7f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LEVEL ${reward.levelReached} UNLOCK",
                style = MaterialTheme.typography.labelSmall,
                color = themeAccent
            )
            Text(
                text = reward.rarity,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = reward.rewardName,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = reward.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Value: ${reward.valueText}",
                style = MaterialTheme.typography.labelSmall,
                color = GoldCoin
            )
            Text(
                text = DateUtils.formatDisplayDate(reward.receivedDate),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
