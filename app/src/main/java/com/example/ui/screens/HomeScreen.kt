package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.ui.components.CenteredAdaptiveColumn
import com.example.ui.components.ChessCrownGlyph
import com.example.ui.components.CreatorSignatureFooter
import com.example.ui.components.GlowingCrimsonButton
import com.example.ui.components.ImposterBackdrop
import com.example.ui.components.InstallAppDialog
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ScarletGlow
import com.example.ui.theme.SlateCard

@Composable
fun HomeScreen(
    activeAccount: AccountEntity?,
    totalWordsCount: Int,
    onOpenSignUp: () -> Unit,
    onOpenLogIn: () -> Unit,
    onLogOut: () -> Unit,
    onStartGame: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var showInstallDialog by remember { mutableStateOf(false) }

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CenteredAdaptiveColumn {
                // Top Header: IMPOSTER logo + INSTALL APP button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChessCrownGlyph(modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "IMPOSTER",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    OutlinedButton(
                        onClick = { showInstallDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonOutline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SlateCard.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.testTag("install_app_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.InstallMobile,
                            contentDescription = "Install App Info",
                            tint = ScarletGlow,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "INSTALL APP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hero Artwork Card — keeps face clearly visible with top-aligned crop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(ObsidianBlack),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_strategist_1797537270967),
                        contentDescription = "Dark crimson anime strategist behind chessboard",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Atmospheric bottom fade only, leaving face unobstructed
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.55f to Color.Transparent,
                                    1.0f to ObsidianBlack.copy(alpha = 0.96f),
                                ),
                            ),
                    )
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CrimsonOutline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "${totalWordsCount.coerceAtLeast(5000)} WORDS · OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        if (activeAccount != null) {
                            Text(
                                text = "WELCOME, ${activeAccount.username.uppercase()}.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.testTag("welcome_username_text"),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Every move is deception. Pass the phone and uncover the imposters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                text = "THE MIND GAME BEGINS.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Create a local profile or log in to track statistics and save unfinished matches.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (activeAccount == null) {
                    TacticalCard(borderColor = CrimsonOutline) {
                        Text(
                            text = "LOCAL PROFILE ACCESS",
                            style = MaterialTheme.typography.labelLarge,
                            color = ScarletGlow,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Profiles are stored offline on this device so your scores and saved games stay ready without internet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        GlowingCrimsonButton(
                            text = "LOG IN",
                            icon = Icons.AutoMirrored.Filled.Login,
                            onClick = onOpenLogIn,
                            modifier = Modifier.testTag("home_login_button"),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SecondaryDarkButton(
                            text = "SIGN UP",
                            icon = Icons.Default.PersonAdd,
                            onClick = onOpenSignUp,
                            modifier = Modifier.testTag("home_signup_button"),
                        )
                    }
                } else {
                    GlowingCrimsonButton(
                        text = "START GAME",
                        icon = Icons.Default.PlayArrow,
                        onClick = onStartGame,
                        modifier = Modifier.testTag("home_start_game_button"),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryDarkButton(
                        text = "PLAYER STATISTICS",
                        icon = Icons.Default.BarChart,
                        onClick = onOpenStats,
                        modifier = Modifier.testTag("home_stats_button"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryDarkButton(
                        text = "SETTINGS & RULES",
                        icon = Icons.Default.Settings,
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        TextButton(
                            onClick = onLogOut,
                            modifier = Modifier.testTag("home_logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Log out",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LOG OUT (${activeAccount.username.uppercase()})",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                CreatorSignatureFooter()
            }
        }
    }

    if (showInstallDialog) {
        InstallAppDialog(onDismiss = { showInstallDialog = false })
    }
}
