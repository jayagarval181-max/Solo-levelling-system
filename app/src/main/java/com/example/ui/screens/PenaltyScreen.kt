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
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.PenaltyEntity
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloDangerBorder
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils

@Composable
fun PenaltyScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onCompletePenalty: (String) -> Unit
) {
    val activePenalties = state.penalties.filter { !it.isCompleted }
    val completedPenalties = state.penalties.filter { it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "PENALTY SYSTEM",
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
            // Evaluation Rules Info Card
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = HoloBorderDim,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Safe Penalty Protocol",
                            tint = SystemCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SAFE EVALUATION PROTOCOL",
                            style = MaterialTheme.typography.labelLarge,
                            color = SystemCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Penalties trigger based on incomplete daily targets (or automatically 24h after an unsubmitted day). All trials are safe, balanced, and health-conscious.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Situations: A (Low Water) • B (Incomplete Workout) • C (Habit Drift) • D (Multiple Missed) • E (All Clear = No Penalty)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Text(
                    text = "ACTIVE PENALTIES (${activePenalties.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (activePenalties.isNotEmpty()) PenaltyCrimson else EmeraldSuccess
                )
            }

            if (activePenalties.isEmpty()) {
                item {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = EmeraldSuccess,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "No active penalties",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "NO ACTIVE PENALTY QUESTS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSuccess
                                )
                                Text(
                                    text = "Complete your Daily Mission consistently to stay penalty-free.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(activePenalties, key = { it.id }) { penalty ->
                    ActivePenaltyCard(
                        penalty = penalty,
                        onComplete = { onCompletePenalty(penalty.id) }
                    )
                }
            }

            if (completedPenalties.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "COMPLETED PENALTY RECORD (${completedPenalties.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = SystemCyan
                    )
                }
                items(completedPenalties, key = { it.id }) { penalty ->
                    CompletedPenaltyCard(penalty = penalty)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ActivePenaltyCard(
    penalty: PenaltyEntity,
    onComplete: () -> Unit
) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = HoloDangerBorder,
        animateBorder = true,
        contentPadding = PaddingValues(16.dp),
        testTag = "active_penalty_${penalty.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "Active penalty",
                    tint = PenaltyCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = penalty.situationCode.replace("_", " "),
                    style = MaterialTheme.typography.labelMedium,
                    color = PenaltyCrimson
                )
            }
            Text(
                text = "STATUS: ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = PenaltyCrimson,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(PenaltyCrimson.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = penalty.title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = penalty.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelNavyElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Issued: ${DateUtils.formatDisplayDate(penalty.dateReceived)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "REWARD: +${penalty.expReward} EXP  •  +10 COINS",
                style = MaterialTheme.typography.labelSmall,
                color = GoldCoin
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        HoloPrimaryButton(
            text = "COMPLETE PENALTY",
            onClick = onComplete,
            accentColor = PenaltyCrimson,
            modifier = Modifier.fillMaxWidth(),
            testTag = "complete_penalty_button_${penalty.id}"
        )
    }
}

@Composable
private fun CompletedPenaltyCard(penalty: PenaltyEntity) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = EmeraldSuccess.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = penalty.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Received ${DateUtils.formatDisplayDate(penalty.dateReceived)} • Cleared ${DateUtils.formatDisplayDate(penalty.completedDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CLEARED +${penalty.expReward} EXP",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSuccess
            )
        }
    }
}
