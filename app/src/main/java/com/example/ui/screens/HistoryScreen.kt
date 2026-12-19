package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyLogEntity
import com.example.data.local.PenaltyEntity
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils

@Composable
fun HistoryScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    val accent = LocalSystemAccent.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "15-DAY HISTORY",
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
                    borderColor = HoloBorderDim,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = "SYSTEM ARCHIVE RETENTION",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Displays up to the last 15 days of activity logs. Records older than 15 days are pruned automatically without affecting your Level, Rank, SL Coins, or Inventory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Text(
                    text = "DAILY LOGS (${state.activityHistory15Days.size} DAYS)",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }

            items(state.activityHistory15Days, key = { it.date }) { log ->
                DailyHistoryCard(log = log)
            }

            if (state.penalties.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PENALTY ARCHIVE (${state.penalties.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = PenaltyCrimson
                    )
                }
                items(state.penalties, key = { "hist_${it.id}" }) { penalty ->
                    PenaltyArchiveCard(penalty = penalty)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DailyHistoryCard(log: DailyLogEntity) {
    val accent = LocalSystemAccent.current
    val border = if (log.isSubmitted) accent.copy(alpha = 0.55f) else HoloBorderDim
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = border,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.formatDisplayDate(log.date),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            val statusLabel = when {
                log.isRecoveryDay -> "RECOVERY DAY"
                log.autoEvaluated -> "AUTO-EVALUATED"
                log.isSubmitted -> "SUBMITTED"
                else -> "IN PROGRESS"
            }
            val statusColor = if (log.isSubmitted) EmeraldSuccess else accent
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(statusColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelNavyElevated)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HistoryMetric("Workouts", "${log.completedWorkoutsCount} done / ${log.incompleteWorkoutsCount} left")
            HistoryMetric("Hydration", "${log.waterIntakeMl}/${log.waterTargetMl} ml")
            HistoryMetric("Habit", log.habitStatus)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "EXP Earned: +${log.dailyExpEarned}",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Text(
                text = "SL Coins: +${log.dailyCoinsEarned}",
                style = MaterialTheme.typography.labelSmall,
                color = GoldCoin
            )
        }

        if (log.penaltiesReceivedSummary.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Penalty Received: ${log.penaltiesReceivedSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = PenaltyCrimson
            )
        }
        if (log.penaltiesCompletedSummary.isNotBlank()) {
            Text(
                text = "Penalties Completed: ${log.penaltiesCompletedSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldSuccess
            )
        }
        if (log.rewardsReceivedSummary.isNotBlank()) {
            Text(
                text = "Rewards Received: ${log.rewardsReceivedSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = GoldCoin
            )
        }
    }
}

@Composable
private fun HistoryMetric(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@Composable
private fun PenaltyArchiveCard(penalty: PenaltyEntity) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (penalty.isCompleted) EmeraldSuccess.copy(alpha = 0.5f) else PenaltyCrimson.copy(alpha = 0.7f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = penalty.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (penalty.isCompleted) "COMPLETED" else "ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = if (penalty.isCompleted) EmeraldSuccess else PenaltyCrimson
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Received: ${DateUtils.formatDisplayDate(penalty.dateReceived)}" +
                if (penalty.isCompleted) "  •  Completed: ${DateUtils.formatDisplayDate(penalty.completedDate)}" else "",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
