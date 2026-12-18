package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.engine.GameEngine
import com.example.data.local.SavedGameEntity
import com.example.data.model.CategoryCatalog
import com.example.ui.SetupUiState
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
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ScarletGlow
import com.example.ui.theme.SlateCard
import java.text.DateFormat
import java.util.Date

@Composable
fun StartMatchHubScreen(
    savedGames: List<SavedGameEntity>,
    onNewGame: () -> Unit,
    onContinueSavedGame: (SavedGameEntity) -> Unit,
    onDeleteSavedGame: (Long) -> Unit,
    onBack: () -> Unit,
) {
    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = "START GAME",
                onBack = onBack,
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                TacticalCard(borderColor = CrimsonOutline) {
                    Text(
                        text = "CHOOSE MATCH MODE",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Start a brand new pass-and-play game or resume an unfinished saved match.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    GlowingCrimsonButton(
                        text = "NEW GAME",
                        icon = Icons.Default.PlayArrow,
                        onClick = onNewGame,
                        modifier = Modifier.testTag("new_game_button"),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SAVED GAMES (${savedGames.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (savedGames.isEmpty()) {
                    TacticalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "No saved games",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "No unfinished saved games yet. You can save any active game during Reveal or Discussion.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    savedGames.forEach { game ->
                        SavedGameRowCard(
                            game = game,
                            onContinue = { onContinueSavedGame(game) },
                            onDelete = { onDeleteSavedGame(game.id) },
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                CreatorSignatureFooter()
            }
        }
    }
}

@Composable
private fun SavedGameRowCard(
    game: SavedGameEntity,
    onContinue: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateLabel = remember(game.updatedAt) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(game.updatedAt))
    }
    TacticalCard(borderColor = CrimsonOutline.copy(alpha = 0.7f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.customName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${game.playerCount} Players · ${game.imposterCount} Imposters · ${game.phaseName.replace('_', ' ')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ScarletGlow,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${game.categoriesSummary} · $dateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_saved_game_${game.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete saved game",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        SecondaryDarkButton(
            text = "CONTINUE MATCH",
            icon = Icons.Default.PlayArrow,
            onClick = onContinue,
            modifier = Modifier.testTag("continue_saved_game_${game.id}"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameSetupScreen(
    setupState: SetupUiState,
    categoryCounts: Map<String, Int>,
    onAddPlayer: (String) -> Unit,
    onEditPlayer: (Int, String) -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onImposterCountChange: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectAllCategories: () -> Unit,
    onResetCategories: () -> Unit,
    onDiscussionMinutesChange: (Int) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit,
) {
    var newPlayerName by remember { mutableStateOf("") }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var editingName by remember { mutableStateOf("") }
    val dismissInputs = rememberInputDismissHandler()

    DisposableEffect(Unit) {
        onDispose { dismissInputs() }
    }

    val maxImposters = (setupState.players.size - 1).coerceAtLeast(1)

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = "MATCH SETUP",
                onBack = onBack,
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                // 1. PLAYER SETUP
                TacticalCard(borderColor = CrimsonOutline) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "PLAYERS",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = CrimsonPrimary.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CrimsonOutline),
                        ) {
                            Text(
                                text = "TOTAL: ${setupState.players.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("total_players_badge"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Minimum ${GameEngine.MIN_PLAYERS} players. Duplicate names are not allowed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { newPlayerName = it },
                            label = { Text("Player name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ScarletGlow,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedLabelColor = ScarletGlow,
                                cursorColor = ScarletGlow,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_player_input"),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = {
                                dismissInputs()
                                onAddPlayer(newPlayerName)
                                if (newPlayerName.isNotBlank()) newPlayerName = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = CrimsonPrimary,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("add_player_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Add player",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }

                    if (setupState.players.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        setupState.players.forEachIndexed { index, name ->
                            Surface(
                                color = ElevatedCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "P${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ScarletGlow,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(
                                        onClick = {
                                            editingIndex = index
                                            editingName = name
                                        },
                                        modifier = Modifier.testTag("edit_player_$index"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit $name",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemovePlayer(index) },
                                        modifier = Modifier.testTag("remove_player_$index"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove $name",
                                            tint = ScarletGlow,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. IMPOSTER NUMBER & TIMER
                TacticalCard {
                    Text(
                        text = "IMPOSTER COUNT",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (setupState.players.size < GameEngine.MIN_PLAYERS) {
                            "Add at least ${GameEngine.MIN_PLAYERS} players to configure imposters."
                        } else {
                            "${setupState.imposterCount} Imposter(s) · ${setupState.players.size - setupState.imposterCount} Civilian(s) (at least 1 Civilian required)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onImposterCountChange(setupState.imposterCount - 1) },
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, CrimsonOutline),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("decrease_imposters_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease imposters",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${setupState.imposterCount}",
                                style = MaterialTheme.typography.displaySmall,
                                color = ScarletGlow,
                                modifier = Modifier.testTag("imposter_count_value"),
                            )
                            Text(
                                text = "IMPOSTERS (MAX $maxImposters)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Surface(
                            onClick = { onImposterCountChange(setupState.imposterCount + 1) },
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, CrimsonOutline),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("increase_imposters_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase imposters",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DISCUSSION TIMER",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(2, 3, 5, 8).forEach { mins ->
                                val selected = setupState.discussionMinutes == mins
                                FilterChip(
                                    selected = selected,
                                    onClick = { onDiscussionMinutesChange(mins) },
                                    label = { Text("${mins}m") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CrimsonPrimary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. CATEGORY SELECTION (ALL 25 CATEGORIES)
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CATEGORIES (${setupState.selectedCategories.size}/25)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Select one, several, or all 25 categories.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row {
                            TextButton(
                                onClick = onSelectAllCategories,
                                modifier = Modifier.testTag("select_all_categories_button"),
                            ) {
                                Text("ALL", color = ScarletGlow)
                            }
                            TextButton(
                                onClick = onResetCategories,
                                modifier = Modifier.testTag("reset_categories_button"),
                            ) {
                                Text("MIXED", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CategoryCatalog.allCategories.forEach { category ->
                            val selected = category in setupState.selectedCategories
                            val count = categoryCounts[category] ?: 200
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CrimsonPrimary.copy(alpha = 0.24f) else ElevatedCard,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ScarletGlow else MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .clickable { onToggleCategory(category) }
                                    .testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = CategoryCatalog.iconForCategory(category),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$category ($count)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (selected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = ScarletGlow,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!setupState.errorMessage.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = CrimsonPrimary.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ScarletGlow),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = setupState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScarletGlow,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlowingCrimsonButton(
                    text = "GENERATE ROLES & START",
                    icon = Icons.Default.PlayArrow,
                    enabled = setupState.players.size >= GameEngine.MIN_PLAYERS,
                    onClick = onStartMatch,
                    modifier = Modifier.testTag("generate_match_button"),
                )

                CreatorSignatureFooter()
            }
        }
    }

    if (editingIndex != null) {
        AlertDialog(
            onDismissRequest = {
                dismissInputs()
                editingIndex = null
            },
            containerColor = SlateCard,
            title = { Text("EDIT PLAYER NAME") },
            text = {
                OutlinedTextField(
                    value = editingName,
                    onValueChange = { editingName = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dismissInputs()
                        editingIndex?.let { onEditPlayer(it, editingName) }
                        editingIndex = null
                    },
                ) {
                    Text("SAVE", color = ScarletGlow)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dismissInputs()
                        editingIndex = null
                    },
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}
