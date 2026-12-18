package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.GameEngine
import com.example.data.model.ActiveMatchState
import com.example.data.model.GamePhase
import com.example.data.model.PlayerRole
import com.example.data.model.RevealPayload
import com.example.data.model.WinnerTeam
import com.example.ui.RevealUiState
import com.example.ui.components.CenteredAdaptiveColumn
import com.example.ui.components.CreatorSignatureFooter
import com.example.ui.components.GlowingCrimsonButton
import com.example.ui.components.ImposterBackdrop
import com.example.ui.components.ImposterTopBar
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.TacticalCard
import com.example.ui.components.rememberInputDismissHandler
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoftContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ScarletGlow
import com.example.ui.theme.SlateCard

@Composable
fun GameplayScreen(
    match: ActiveMatchState,
    revealUi: RevealUiState,
    revealPayload: RevealPayload?,
    onSelectPlayerForReveal: (Int) -> Unit,
    onOpenSecretCard: () -> Unit,
    onCompletePlayerTurn: () -> Unit,
    onWatchAgain: () -> Unit,
    onStartDiscussion: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onEndDiscussion: () -> Unit,
    onToggleIdentified: (String) -> Unit,
    onSubmitWinner: (WinnerTeam) -> Unit,
    onSaveGame: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onOpenStats: () -> Unit,
    onBackHome: () -> Unit,
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveName by remember { mutableStateOf("Match ${match.players.size}P") }
    val dismissInputs = rememberInputDismissHandler()

    val topTitle = when (match.phase) {
        GamePhase.REVEAL -> "SECRET REVEAL"
        GamePhase.REVEAL_COMPLETE -> "REVEAL COMPLETE"
        GamePhase.DISCUSSION -> "DISCUSSION"
        GamePhase.RESULTS -> "MATCH RESULTS"
    }

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = topTitle,
                onBack = onBackHome,
                trailingContent = {
                    if (match.phase != GamePhase.RESULTS) {
                        IconButton(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.testTag("save_game_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = "Save unfinished game",
                                tint = GoldAccent,
                            )
                        }
                    }
                },
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                AnimatedContent(
                    targetState = match.phase,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.96f))
                            .togetherWith(fadeOut())
                    },
                    label = "match_phase_transition",
                ) { phase ->
                    when (phase) {
                        GamePhase.REVEAL -> RevealPhaseView(
                            match = match,
                            revealUi = revealUi,
                            revealPayload = revealPayload,
                            onSelectPlayer = onSelectPlayerForReveal,
                            onOpenSecretCard = onOpenSecretCard,
                            onCompleteTurn = onCompletePlayerTurn,
                        )
                        GamePhase.REVEAL_COMPLETE -> RevealCompleteView(
                            playerCount = match.players.size,
                            onWatchAgain = onWatchAgain,
                            onStartGame = onStartDiscussion,
                        )
                        GamePhase.DISCUSSION -> DiscussionPhaseView(
                            match = match,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onEndDiscussion = onEndDiscussion,
                        )
                        GamePhase.RESULTS -> ResultsPhaseView(
                            match = match,
                            onToggleIdentified = onToggleIdentified,
                            onSubmitWinner = onSubmitWinner,
                            onPlayAgain = onPlayAgain,
                            onOpenStats = onOpenStats,
                            onBackHome = onBackHome,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                CreatorSignatureFooter()
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = {
                dismissInputs()
                showSaveDialog = false
            },
            containerColor = SlateCard,
            title = { Text("SAVE UNFINISHED GAME") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Save current players, roles, secret word, settings, and reveal progress to continue later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = saveName,
                        onValueChange = { saveName = it },
                        label = { Text("Game Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_game_name_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dismissInputs()
                        onSaveGame(saveName)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_game_button"),
                ) {
                    Text("SAVE", color = ScarletGlow)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dismissInputs()
                        showSaveDialog = false
                    },
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

@Composable
private fun RevealPhaseView(
    match: ActiveMatchState,
    revealUi: RevealUiState,
    revealPayload: RevealPayload?,
    onSelectPlayer: (Int) -> Unit,
    onOpenSecretCard: () -> Unit,
    onCompleteTurn: () -> Unit,
) {
    val selectedIdx = revealUi.selectedPlayerIndex

    if (selectedIdx == null) {
        val completedCount = match.players.count { it.hasCompletedReveal }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TacticalCard(borderColor = CrimsonOutline) {
                Text(
                    text = "PASS THE PHONE TO THE NEXT PLAYER.",
                    style = MaterialTheme.typography.titleLarge,
                    color = ScarletGlow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pass_phone_banner"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Each player selects their own name privately. Once you press CONTINUE, your turn locks until everyone finishes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { completedCount.toFloat() / match.players.size.coerceAtLeast(1) },
                    color = CrimsonPrimary,
                    trackColor = ElevatedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$completedCount of ${match.players.size} players completed",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }

            match.players.forEachIndexed { index, player ->
                val locked = player.hasCompletedReveal
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (locked) ObsidianBlack.copy(alpha = 0.7f) else SlateCard,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (locked) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) else CrimsonOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !locked) { onSelectPlayer(index) }
                        .testTag("reveal_player_row_$index"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = player.playerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (locked) "Turn locked — cannot reopen" else "Tap to view privately",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else ScarletGlow,
                            )
                        }
                        Icon(
                            imageVector = if (locked) Icons.Default.Lock else Icons.Default.Visibility,
                            contentDescription = if (locked) "Locked" else "Reveal turn ready",
                            tint = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else ScarletGlow,
                        )
                    }
                }
            }
        }
    } else {
        val currentPlayer = match.players[selectedIdx]
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TacticalCard(borderColor = CrimsonOutline) {
                Text(
                    text = "PRIVATE TURN: ${currentPlayer.playerName.uppercase()}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Make sure nobody else is looking at your screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (!revealUi.hasOpenedSecretCard) {
                    GlowingCrimsonButton(
                        text = "REVEAL MY WORD",
                        icon = Icons.Default.Visibility,
                        onClick = onOpenSecretCard,
                        modifier = Modifier.testTag("reveal_my_word_button"),
                    )
                } else if (revealPayload != null) {
                    PrivateRoleCard(payload = revealPayload)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pressing CONTINUE locks the turn even if the player did not tap REVEAL MY WORD
                SecondaryDarkButton(
                    text = "CONTINUE (HIDE & LOCK TURN)",
                    icon = Icons.Default.Lock,
                    onClick = onCompleteTurn,
                    modifier = Modifier.testTag("reveal_continue_button"),
                )
            }
        }
    }
}

@Composable
private fun PrivateRoleCard(payload: RevealPayload) {
    when (payload) {
        is RevealPayload.CivilianReveal -> {
            Surface(
                color = ElevatedCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, EmeraldSafe),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("civilian_secret_card"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "ROLE: CIVILIAN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSafe,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = payload.emoji,
                        fontSize = 56.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = payload.word.uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    if (!payload.hintText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "HINT: ${payload.hintText}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = GoldAccent,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        is RevealPayload.ImposterReveal -> {
            // STRICT IMPOSTER TEXT-ONLY RULE: NO EMOJIS ALLOWED ANYWHERE ON THIS SCREEN
            Surface(
                color = CrimsonSoftContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, ScarletGlow),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("imposter_secret_card"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "ROLE: IMPOSTER",
                        style = MaterialTheme.typography.displaySmall,
                        color = ScarletGlow,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (!payload.hintText.isNullOrBlank()) {
                        Text(
                            text = "HINT: ${payload.hintText}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Text(
                            text = "NO HINT FOR THIS ROUND",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (payload.teammates != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = CrimsonOutline)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "YOUR TEAMMATES:",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (payload.teammates.isEmpty()) {
                            Text(
                                text = "You are the only Imposter.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            payload.teammates.forEach { mate ->
                                Text(
                                    text = mate,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RevealCompleteView(
    playerCount: Int,
    onWatchAgain: () -> Unit,
    onStartGame: () -> Unit,
) {
    TacticalCard(borderColor = CrimsonOutline) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "All players ready",
                tint = EmeraldSafe,
                modifier = Modifier.size(48.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ALL $playerCount PLAYERS READY",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Everyone has completed their private reveal. You can restart the reveal cycle with the exact same word and roles, or begin discussion.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(22.dp))
            GlowingCrimsonButton(
                text = "START GAME",
                icon = Icons.Default.PlayArrow,
                onClick = onStartGame,
                modifier = Modifier.testTag("reveal_complete_start_button"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryDarkButton(
                text = "WATCH AGAIN",
                icon = Icons.Default.Replay,
                onClick = onWatchAgain,
                modifier = Modifier.testTag("reveal_watch_again_button"),
            )
        }
    }
}

@Composable
private fun DiscussionPhaseView(
    match: ActiveMatchState,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onEndDiscussion: () -> Unit,
) {
    val minutes = match.timerRemainingSeconds / 60
    val seconds = match.timerRemainingSeconds % 60
    val formatted = "%02d:%02d".format(minutes, seconds)
    val progress = if (match.timerDurationSeconds > 0) {
        match.timerRemainingSeconds.toFloat() / match.timerDurationSeconds.toFloat()
    } else {
        0f
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TacticalCard(borderColor = CrimsonOutline) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "THE GAME HAS STARTED!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ScarletGlow,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "FIND THE IMPOSTERS.",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${match.players.size} Players · ${match.imposterCount} Imposter(s) hidden among you",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(22.dp))

                Surface(
                    color = ObsidianBlack,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, if (match.isTimerRunning) ScarletGlow else CrimsonOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "DISCUSSION TIMER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (match.timerRemainingSeconds == 0) ScarletGlow else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("discussion_timer_text"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = CrimsonPrimary,
                            trackColor = ElevatedCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        GlowingCrimsonButton(
                            text = if (match.isTimerRunning) "PAUSE" else "START TIMER",
                            icon = if (match.isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            onClick = onToggleTimer,
                            modifier = Modifier.testTag("timer_toggle_button"),
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        SecondaryDarkButton(
                            text = "RESET",
                            icon = Icons.Default.Refresh,
                            onClick = onResetTimer,
                            modifier = Modifier.testTag("timer_reset_button"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SecondaryDarkButton(
                    text = "END DISCUSSION & VOTE",
                    icon = Icons.Default.Gavel,
                    onClick = onEndDiscussion,
                    modifier = Modifier.testTag("end_discussion_button"),
                )
            }
        }
    }
}

@Composable
private fun ResultsPhaseView(
    match: ActiveMatchState,
    onToggleIdentified: (String) -> Unit,
    onSubmitWinner: (WinnerTeam) -> Unit,
    onPlayAgain: () -> Unit,
    onOpenStats: () -> Unit,
    onBackHome: () -> Unit,
) {
    val winner = match.winnerTeam

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (winner == null) {
            TacticalCard(borderColor = CrimsonOutline) {
                Text(
                    text = "RECORD IDENTIFIED PLAYERS",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Optionally check who the group voted / suspected before declaring the winner.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))

                match.players.forEach { p ->
                    val checked = p.playerName in match.identifiedImposters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleIdentified(p.playerName) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleIdentified(p.playerName) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CrimsonPrimary,
                                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = p.playerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "SELECT WINNING TEAM",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                )
                Spacer(modifier = Modifier.height(10.dp))

                GlowingCrimsonButton(
                    text = "CIVILIANS WIN (+2 PTS EACH)",
                    icon = Icons.Default.EmojiEvents,
                    onClick = { onSubmitWinner(WinnerTeam.CIVILIANS) },
                    modifier = Modifier.testTag("civilians_win_button"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "IMPOSTERS WIN (+3 PTS EACH)",
                    icon = Icons.Default.EmojiEvents,
                    onClick = { onSubmitWinner(WinnerTeam.IMPOSTERS) },
                    modifier = Modifier.testTag("imposters_win_button"),
                )
            }
        } else {
            val imposters = match.players.filter { it.role == PlayerRole.IMPOSTER }
            val civilians = match.players.filter { it.role == PlayerRole.CIVILIAN }
            val deltas = GameEngine.calculateScoreDeltas(match.players, winner)

            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.9f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                ),
            ) {
                TacticalCard(
                    borderColor = if (winner == WinnerTeam.CIVILIANS) EmeraldSafe else ScarletGlow,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (winner == WinnerTeam.CIVILIANS) "CIVILIANS WIN!" else "IMPOSTERS WIN!",
                            style = MaterialTheme.typography.displaySmall,
                            color = if (winner == WinnerTeam.CIVILIANS) EmeraldSafe else ScarletGlow,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("results_winner_banner"),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = ElevatedCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "SECRET WORD (${match.secretWord.category.uppercase()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${match.secretWord.emoji} ${match.secretWord.word}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Hint: ${match.secretWord.hint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "IMPOSTERS (${imposters.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = ScarletGlow,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    imposters.forEach { imp ->
                        val caught = imp.playerName in match.identifiedImposters
                        val pts = deltas[imp.playerName] ?: 0
                        ResultRoleRow(
                            name = imp.playerName,
                            tag = if (caught) "IDENTIFIED" else "HIDDEN",
                            points = pts,
                            accent = ScarletGlow,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "CIVILIANS (${civilians.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSafe,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    civilians.forEach { civ ->
                        val pts = deltas[civ.playerName] ?: 0
                        ResultRoleRow(
                            name = civ.playerName,
                            tag = "CIVILIAN",
                            points = pts,
                            accent = EmeraldSafe,
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    GlowingCrimsonButton(
                        text = "PLAY AGAIN",
                        icon = Icons.Default.Replay,
                        onClick = onPlayAgain,
                        modifier = Modifier.testTag("results_play_again_button"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryDarkButton(
                        text = "PLAYER STATISTICS",
                        icon = Icons.Default.Leaderboard,
                        onClick = onOpenStats,
                        modifier = Modifier.testTag("results_stats_button"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryDarkButton(
                        text = "HOME",
                        icon = Icons.Default.Home,
                        onClick = onBackHome,
                        modifier = Modifier.testTag("results_home_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRoleRow(
    name: String,
    tag: String,
    points: Int,
    accent: androidx.compose.ui.graphics.Color,
) {
    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
            Text(
                text = "+$points PTS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (points > 0) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
