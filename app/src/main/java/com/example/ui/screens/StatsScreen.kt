package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerStatsEntity
import com.example.ui.components.CenteredAdaptiveColumn
import com.example.ui.components.CreatorSignatureFooter
import com.example.ui.components.ImposterBackdrop
import com.example.ui.components.ImposterTopBar
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ScarletGlow
import com.example.ui.theme.SlateCard

@Composable
fun StatsScreen(
    stats: List<PlayerStatsEntity>,
    onClearStats: () -> Unit,
    onBack: () -> Unit,
) {
    var showConfirmClear by remember { mutableStateOf(false) }

    val sorted = remember(stats) {
        stats.sortedWith(
            compareByDescending<PlayerStatsEntity> { it.totalPoints }
                .thenByDescending { it.wins }
                .thenBy { it.playerName.lowercase() },
        )
    }
    val topPlayer = sorted.firstOrNull()

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = "PLAYER STATISTICS",
                onBack = onBack,
                trailingContent = {
                    if (stats.isNotEmpty()) {
                        IconButton(
                            onClick = { showConfirmClear = true },
                            modifier = Modifier.testTag("clear_stats_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Reset player statistics",
                                tint = ScarletGlow,
                            )
                        }
                    }
                },
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                if (sorted.isEmpty()) {
                    TacticalCard(borderColor = CrimsonOutline) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = "Empty leaderboard",
                                tint = ScarletGlow,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "NO COMPLETED MATCHES YET",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Finish a game and award points to build your local leaderboard and player stats.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    if (topPlayer != null) {
                        TacticalCard(
                            borderColor = GoldAccent.copy(alpha = 0.75f),
                            containerColor = SlateCard,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Most successful player",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(30.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "MOST SUCCESSFUL PLAYER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                    )
                                    Text(
                                        text = topPlayer.playerName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GoldAccent),
                                ) {
                                    Text(
                                        text = "${topPlayer.totalPoints} PTS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${topPlayer.wins} Wins · ${topPlayer.losses} Losses · ${topPlayer.gamesPlayed} Games · Imposter ${topPlayer.imposterCount}x · Civilian ${topPlayer.civilianCount}x",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    Text(
                        text = "LEADERBOARD",
                        style = MaterialTheme.typography.labelLarge,
                        color = ScarletGlow,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    sorted.forEachIndexed { rank, item ->
                        TacticalCard(
                            borderColor = if (rank == 0) GoldAccent.copy(alpha = 0.6f) else CrimsonOutline.copy(alpha = 0.5f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(
                                        color = if (rank == 0) GoldAccent.copy(alpha = 0.2f) else ElevatedCard,
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = "#${rank + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rank == 0) GoldAccent else ScarletGlow,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = item.playerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Text(
                                    text = "${item.totalPoints} PTS",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                StatMiniPill("Games", "${item.gamesPlayed}")
                                StatMiniPill("Wins", "${item.wins}")
                                StatMiniPill("Losses", "${item.losses}")
                                StatMiniPill("Imposter", "${item.imposterCount}")
                                StatMiniPill("Civilian", "${item.civilianCount}")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                CreatorSignatureFooter()
            }
        }
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            containerColor = SlateCard,
            title = { Text("RESET LEADERBOARD?") },
            text = { Text("This deletes all player scores and win/loss records for this local profile.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearStats()
                        showConfirmClear = false
                    },
                ) {
                    Text("RESET", color = ScarletGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

@Composable
private fun StatMiniPill(label: String, value: String) {
    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
