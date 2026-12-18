package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.rememberInputDismissHandler
import com.example.ui.components.rememberSafeTextToolbar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameSetupScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartMatchHubScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.ObsidianBlack

object AppRoutes {
    const val HOME = "home"
    const val AUTH = "auth/{signUp}"
    const val SETTINGS = "settings"
    const val MATCH_HUB = "match_hub"
    const val SETUP = "setup"
    const val GAMEPLAY = "gameplay"
    const val STATS = "stats"

    fun authRoute(signUp: Boolean): String = "auth/$signUp"
}

@Composable
fun ImposterApp(
    viewModel: ImposterViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val playerStats by viewModel.playerStats.collectAsStateWithLifecycle()
    val savedGames by viewModel.savedGames.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCounts.collectAsStateWithLifecycle()
    val setupState by viewModel.setupState.collectAsStateWithLifecycle()
    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val revealUi by viewModel.revealUi.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val totalWordsCount = remember(categoryCounts) {
        categoryCounts["Mixed"] ?: 5000
    }

    val safeTextToolbar = rememberSafeTextToolbar()

    CompositionLocalProvider(LocalTextToolbar provides safeTextToolbar) {
        val dismissInputs = rememberInputDismissHandler()
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                ) {
                composable(AppRoutes.HOME) {
                    HomeScreen(
                        activeAccount = activeAccount,
                        totalWordsCount = totalWordsCount,
                        onOpenSignUp = {
                            viewModel.clearAuthError()
                            navController.navigate(AppRoutes.authRoute(signUp = true))
                        },
                        onOpenLogIn = {
                            viewModel.clearAuthError()
                            navController.navigate(AppRoutes.authRoute(signUp = false))
                        },
                        onLogOut = { viewModel.logOut() },
                        onStartGame = { navController.navigate(AppRoutes.MATCH_HUB) },
                        onOpenStats = { navController.navigate(AppRoutes.STATS) },
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                    )
                }

                composable(
                    route = AppRoutes.AUTH,
                    arguments = listOf(navArgument("signUp") { type = NavType.BoolType }),
                ) { entry ->
                    val signUpMode = entry.arguments?.getBoolean("signUp") ?: false
                    AuthScreen(
                        initialSignUpMode = signUpMode,
                        errorMessage = authError,
                        onClearError = { viewModel.clearAuthError() },
                        onSignUp = { user, pass, confirm ->
                            dismissInputs()
                            viewModel.signUp(user, pass, confirm) {
                                navController.popBackStack(AppRoutes.HOME, inclusive = false)
                            }
                        },
                        onLogIn = { user, pass ->
                            dismissInputs()
                            viewModel.logIn(user, pass) {
                                navController.popBackStack(AppRoutes.HOME, inclusive = false)
                            }
                        },
                        onBack = {
                            dismissInputs()
                            navController.popBackStack()
                        },
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        onToggleImposterHints = { viewModel.toggleImposterHints(it) },
                        onToggleEveryoneCanSeeHints = { viewModel.toggleEveryoneCanSeeHints(it) },
                        onToggleImpostersSeeTeammates = { viewModel.toggleImpostersSeeTeammates(it) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.MATCH_HUB) {
                    StartMatchHubScreen(
                        savedGames = savedGames,
                        onNewGame = {
                            viewModel.resetSetup(keepExistingPlayers = false)
                            navController.navigate(AppRoutes.SETUP)
                        },
                        onContinueSavedGame = { entity ->
                            viewModel.loadSavedGame(entity) {
                                navController.navigate(AppRoutes.GAMEPLAY)
                            }
                        },
                        onDeleteSavedGame = { id -> viewModel.deleteSavedGame(id) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.SETUP) {
                    GameSetupScreen(
                        setupState = setupState,
                        categoryCounts = categoryCounts,
                        onAddPlayer = { viewModel.addPlayer(it) },
                        onEditPlayer = { idx, name -> viewModel.editPlayer(idx, name) },
                        onRemovePlayer = { idx -> viewModel.removePlayer(idx) },
                        onImposterCountChange = { viewModel.setImposterCount(it) },
                        onToggleCategory = { viewModel.toggleCategory(it) },
                        onSelectAllCategories = { viewModel.selectAllCategories() },
                        onResetCategories = { viewModel.clearCategoriesToMixed() },
                        onDiscussionMinutesChange = { viewModel.setDiscussionMinutes(it) },
                        onStartMatch = {
                            dismissInputs()
                            viewModel.startGeneratedMatch {
                                navController.navigate(AppRoutes.GAMEPLAY) {
                                    popUpTo(AppRoutes.MATCH_HUB)
                                }
                            }
                        },
                        onBack = {
                            dismissInputs()
                            navController.popBackStack()
                        },
                    )
                }

                composable(AppRoutes.GAMEPLAY) {
                    val currentMatch = activeMatch
                    if (currentMatch != null) {
                        val payload = viewModel.getSelectedPlayerRevealPayload()
                        GameplayScreen(
                            match = currentMatch,
                            revealUi = revealUi,
                            revealPayload = payload,
                            onSelectPlayerForReveal = { viewModel.selectPlayerForReveal(it) },
                            onOpenSecretCard = { viewModel.openSelectedPlayerCard() },
                            onCompletePlayerTurn = { viewModel.completeSelectedPlayerTurn() },
                            onWatchAgain = { viewModel.watchAgain() },
                            onStartDiscussion = { viewModel.startDiscussionPhase() },
                            onToggleTimer = { viewModel.toggleTimer() },
                            onResetTimer = { viewModel.resetTimer() },
                            onEndDiscussion = { viewModel.endDiscussion() },
                            onToggleIdentified = { viewModel.toggleIdentifiedPlayer(it) },
                            onSubmitWinner = { viewModel.submitWinner(it) },
                            onSaveGame = { name -> viewModel.saveCurrentGame(name) },
                            onPlayAgain = {
                                viewModel.resetSetup(keepExistingPlayers = true)
                                navController.navigate(AppRoutes.SETUP) {
                                    popUpTo(AppRoutes.MATCH_HUB)
                                }
                            },
                            onOpenStats = {
                                navController.navigate(AppRoutes.STATS) {
                                    popUpTo(AppRoutes.HOME)
                                }
                            },
                            onBackHome = {
                                navController.popBackStack(AppRoutes.HOME, inclusive = false)
                            },
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            navController.popBackStack(AppRoutes.HOME, inclusive = false)
                        }
                    }
                }

                composable(AppRoutes.STATS) {
                    StatsScreen(
                        stats = playerStats,
                        onClearStats = { viewModel.clearStats() },
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
    }
}
