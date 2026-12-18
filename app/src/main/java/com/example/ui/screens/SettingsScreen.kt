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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GameSettings
import com.example.ui.components.CenteredAdaptiveColumn
import com.example.ui.components.CreatorSignatureFooter
import com.example.ui.components.ImposterBackdrop
import com.example.ui.components.ImposterTopBar
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ScarletGlow
import com.example.ui.theme.SlateCard

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onToggleImposterHints: (Boolean) -> Unit,
    onToggleEveryoneCanSeeHints: (Boolean) -> Unit,
    onToggleImpostersSeeTeammates: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val activeHintSummary = when {
        settings.everyoneCanSeeHints ->
            "ACTIVE RULE: All players (Civilians & Imposters) see the hint. Civilians also see the secret word."
        settings.imposterHints ->
            "ACTIVE RULE: Only Imposters receive the hint. Civilians see the secret word only."
        else ->
            "ACTIVE RULE: Nobody receives hints. Imposters play completely blind."
    }

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = "SETTINGS",
                onBack = onBack,
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "GAMEPLAY SWITCHES",
                    style = MaterialTheme.typography.labelLarge,
                    color = ScarletGlow,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))

                TacticalCard(borderColor = CrimsonOutline) {
                    SettingSwitchRow(
                        icon = Icons.Default.Lightbulb,
                        title = "IMPOSTER HINTS",
                        subtitleOn = "ON: Imposters receive a text hint related to the secret word.",
                        subtitleOff = "OFF: Imposters receive no hint unless Everyone Can See Hints is ON.",
                        checked = settings.imposterHints,
                        onCheckedChange = onToggleImposterHints,
                        testTag = "switch_imposter_hints",
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )

                    SettingSwitchRow(
                        icon = Icons.Default.Visibility,
                        title = "EVERYONE CAN SEE HINTS",
                        subtitleOn = "ON: Both Civilians and Imposters see the hint. Civilians still see their secret word.",
                        subtitleOff = "OFF: Only Imposters receive hints when Imposter Hints is ON.",
                        checked = settings.everyoneCanSeeHints,
                        onCheckedChange = onToggleEveryoneCanSeeHints,
                        testTag = "switch_everyone_hints",
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )

                    SettingSwitchRow(
                        icon = Icons.Default.Groups,
                        title = "IMPOSTERS CAN SEE THEIR TEAMMATES",
                        subtitleOn = "ON: Each Imposter sees the names of fellow Imposters on their private screen.",
                        subtitleOff = "OFF: Imposters cannot identify their teammates.",
                        checked = settings.impostersSeeTeammates,
                        onCheckedChange = onToggleImpostersSeeTeammates,
                        testTag = "switch_imposter_teammates",
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = CrimsonPrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CrimsonOutline),
                    ) {
                        Text(
                            text = activeHintSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "RULES & POLICIES",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rules_policies_section"),
                )
                Spacer(modifier = Modifier.height(10.dp))

                PolicySectionCard(
                    icon = Icons.Default.SportsEsports,
                    title = "HOW TO PLAY",
                    paragraphs = listOf(
                        "1. Add at least 3 players, choose the number of Imposters, and pick one or more categories.",
                        "2. Pass the single phone around privately. Each player selects their name, taps REVEAL MY WORD, reads their role, and taps CONTINUE to lock their turn.",
                        "3. Civilians receive the secret word and matching emoji. Imposters never see the word or any emojis—only a text hint if enabled.",
                        "4. Discuss in real life to figure out who is bluffing, then vote. The host records the winning team and scores are updated automatically (+3 per Imposter win, +2 per Civilian win).",
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                PolicySectionCard(
                    icon = Icons.Default.Rule,
                    title = "GAME RULES",
                    paragraphs = listOf(
                        "• Minimum 3 players per match.",
                        "• Always leave at least 1 Civilian.",
                        "• Never intentionally reveal secret roles during the reveal pass.",
                        "• Each player must view their information privately without peeking at another player's screen.",
                        "• After tapping CONTINUE, a player's reveal is locked until WATCH AGAIN restarts the reveal cycle.",
                        "• The host controls discussion timing, voting records, and the final winning team.",
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                PolicySectionCard(
                    icon = Icons.Default.PrivacyTip,
                    title = "PRIVACY POLICY",
                    paragraphs = listOf(
                        "All usernames, salted password hashes, game settings, player statistics, and saved games are stored locally on your device inside an offline SQLite database.",
                        "Local profiles are offline device profiles—not remote cloud accounts—and your data is never transmitted to external servers.",
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                PolicySectionCard(
                    icon = Icons.Default.OfflinePin,
                    title = "OFFLINE POLICY",
                    paragraphs = listOf(
                        "All gameplay mechanics, all 3 settings switches, all 25 categories, the complete 5,000+ word and hint database, player leaderboards, and saved games work 100% offline with no internet connection or external API required.",
                    ),
                    accentColor = EmeraldSafe,
                )

                Spacer(modifier = Modifier.height(12.dp))

                PolicySectionCard(
                    icon = Icons.Default.Groups,
                    title = "FAIR PLAY",
                    paragraphs = listOf(
                        "Keep discussions respectful, avoid peeking at other players' screens, and honor the honor-system pass-and-play spirit so every round stays exciting and fair.",
                    ),
                )

                // Creator credit at the bottom of RULES & POLICIES
                CreatorSignatureFooter()

                Spacer(modifier = Modifier.height(6.dp))

                // Creator credit at the bottom of the SETTINGS page
                Surface(
                    color = SlateCard.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "IMPOSTER · OFFLINE STRATEGY EDITION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        CreatorSignatureFooter()
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitleOn: String,
    subtitleOff: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) ScarletGlow else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (checked) subtitleOn else subtitleOff,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = CrimsonPrimary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    title: String,
    paragraphs: List<String>,
    accentColor: androidx.compose.ui.graphics.Color = ScarletGlow,
) {
    TacticalCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        paragraphs.forEachIndexed { idx, line ->
            if (idx > 0) Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
