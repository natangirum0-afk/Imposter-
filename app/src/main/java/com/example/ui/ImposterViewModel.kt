package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.engine.GameEngine
import com.example.data.local.AccountEntity
import com.example.data.local.GameRepository
import com.example.data.local.MatchStateSerializer
import com.example.data.local.PlayerStatsEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.WordRepository
import com.example.data.model.ActiveMatchState
import com.example.data.model.CategoryCatalog
import com.example.data.model.GamePhase
import com.example.data.model.GameSettings
import com.example.data.model.RevealPayload
import com.example.data.model.WinnerTeam
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetupUiState(
    val players: List<String> = emptyList(),
    val imposterCount: Int = 1,
    val selectedCategories: Set<String> = setOf(CategoryCatalog.MIXED),
    val discussionMinutes: Int = 3,
    val errorMessage: String? = null,
)

data class RevealUiState(
    val selectedPlayerIndex: Int? = null,
    val hasOpenedSecretCard: Boolean = false,
)

class ImposterViewModel(application: Application) : AndroidViewModel(application) {

    private val gameRepository = GameRepository(application)
    private val wordRepository = WordRepository(application)

    val activeAccount: StateFlow<AccountEntity?> = gameRepository.activeAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val settings: StateFlow<GameSettings> = gameRepository.activeSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    val playerStats: StateFlow<List<PlayerStatsEntity>> = gameRepository.playerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedGames: StateFlow<List<SavedGameEntity>> = gameRepository.savedGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _categoryCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val categoryCounts: StateFlow<Map<String, Int>> = _categoryCounts.asStateFlow()

    private val _setupState = MutableStateFlow(SetupUiState())
    val setupState: StateFlow<SetupUiState> = _setupState.asStateFlow()

    private val _activeMatch = MutableStateFlow<ActiveMatchState?>(null)
    val activeMatch: StateFlow<ActiveMatchState?> = _activeMatch.asStateFlow()

    private val _revealUi = MutableStateFlow(RevealUiState())
    val revealUi: StateFlow<RevealUiState> = _revealUi.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            _categoryCounts.value = wordRepository.getCategoryCounts()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun signUp(username: String, password: String, confirmPassword: String, onSuccess: () -> Unit) {
        if (password != confirmPassword) {
            _authError.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            val result = gameRepository.signUp(username, password)
            result.onSuccess {
                _authError.value = null
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Could not create profile."
            }
        }
    }

    fun logIn(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = gameRepository.logIn(username, password)
            result.onSuccess {
                _authError.value = null
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Could not log in."
            }
        }
    }

    fun logOut() {
        stopTimerJob()
        _activeMatch.value = null
        _revealUi.value = RevealUiState()
        gameRepository.logOut()
    }

    fun toggleImposterHints(enabled: Boolean) {
        val current = settings.value
        viewModelScope.launch {
            gameRepository.updateSettings(current.copy(imposterHints = enabled))
        }
    }

    fun toggleEveryoneCanSeeHints(enabled: Boolean) {
        val current = settings.value
        viewModelScope.launch {
            gameRepository.updateSettings(current.copy(everyoneCanSeeHints = enabled))
        }
    }

    fun toggleImpostersSeeTeammates(enabled: Boolean) {
        val current = settings.value
        viewModelScope.launch {
            gameRepository.updateSettings(current.copy(impostersSeeTeammates = enabled))
        }
    }

    // --- Setup Actions ---

    fun resetSetup(keepExistingPlayers: Boolean = false) {
        _setupState.update { prev ->
            SetupUiState(
                players = if (keepExistingPlayers) prev.players else emptyList(),
                imposterCount = if (keepExistingPlayers) prev.imposterCount.coerceIn(1, (prev.players.size - 1).coerceAtLeast(1)) else 1,
                selectedCategories = if (keepExistingPlayers) prev.selectedCategories else setOf(CategoryCatalog.MIXED),
                discussionMinutes = prev.discussionMinutes,
                errorMessage = null,
            )
        }
    }

    fun addPlayer(nameRaw: String) {
        val clean = nameRaw.trim()
        if (clean.isEmpty()) {
            _setupState.update { it.copy(errorMessage = "Enter a player name first.") }
            return
        }
        val current = _setupState.value
        if (current.players.any { it.equals(clean, ignoreCase = true) }) {
            _setupState.update { it.copy(errorMessage = "\"$clean\" is already in the roster.") }
            return
        }
        val updated = current.players + clean
        val maxImposters = (updated.size - 1).coerceAtLeast(1)
        _setupState.update {
            it.copy(
                players = updated,
                imposterCount = it.imposterCount.coerceIn(1, maxImposters),
                errorMessage = null,
            )
        }
    }

    fun editPlayer(index: Int, newNameRaw: String) {
        val clean = newNameRaw.trim()
        if (clean.isEmpty()) {
            _setupState.update { it.copy(errorMessage = "Player name cannot be empty.") }
            return
        }
        val current = _setupState.value
        val duplicate = current.players.indices.any { i ->
            i != index && current.players[i].equals(clean, ignoreCase = true)
        }
        if (duplicate) {
            _setupState.update { it.copy(errorMessage = "\"$clean\" is already used by another player.") }
            return
        }
        val updated = current.players.toMutableList().apply { set(index, clean) }
        _setupState.update { it.copy(players = updated, errorMessage = null) }
    }

    fun removePlayer(index: Int) {
        val current = _setupState.value
        if (index !in current.players.indices) return
        val updated = current.players.toMutableList().apply { removeAt(index) }
        val maxImposters = (updated.size - 1).coerceAtLeast(1)
        _setupState.update {
            it.copy(
                players = updated,
                imposterCount = it.imposterCount.coerceIn(1, maxImposters),
                errorMessage = null,
            )
        }
    }

    fun setImposterCount(count: Int) {
        val current = _setupState.value
        val playerCount = current.players.size
        if (playerCount < GameEngine.MIN_PLAYERS) {
            _setupState.update {
                it.copy(errorMessage = "Add at least ${GameEngine.MIN_PLAYERS} players before adjusting imposters.")
            }
            return
        }
        val validation = GameEngine.validateImposterCount(playerCount, count)
        if (validation != null) {
            _setupState.update { it.copy(errorMessage = validation) }
            return
        }
        _setupState.update { it.copy(imposterCount = count, errorMessage = null) }
    }

    fun toggleCategory(category: String) {
        _setupState.update { state ->
            val next = state.selectedCategories.toMutableSet()
            if (category in next) {
                if (next.size > 1) {
                    next.remove(category)
                }
            } else {
                next.add(category)
            }
            state.copy(selectedCategories = next, errorMessage = null)
        }
    }

    fun selectAllCategories() {
        _setupState.update {
            it.copy(selectedCategories = CategoryCatalog.allCategories.toSet(), errorMessage = null)
        }
    }

    fun clearCategoriesToMixed() {
        _setupState.update {
            it.copy(selectedCategories = setOf(CategoryCatalog.MIXED), errorMessage = null)
        }
    }

    fun setDiscussionMinutes(minutes: Int) {
        _setupState.update { it.copy(discussionMinutes = minutes.coerceIn(1, 15)) }
    }

    fun startGeneratedMatch(onReady: () -> Unit) {
        val current = _setupState.value
        val playerErr = GameEngine.validatePlayers(current.players)
        if (playerErr != null) {
            _setupState.update { it.copy(errorMessage = playerErr) }
            return
        }
        val impErr = GameEngine.validateImposterCount(current.players.size, current.imposterCount)
        if (impErr != null) {
            _setupState.update { it.copy(errorMessage = impErr) }
            return
        }
        if (current.selectedCategories.isEmpty()) {
            _setupState.update { it.copy(errorMessage = "Select at least one category.") }
            return
        }

        viewModelScope.launch {
            val allWords = wordRepository.getAllWords()
            val match = GameEngine.createNewMatch(
                playerNames = current.players,
                imposterCount = current.imposterCount,
                selectedCategories = current.selectedCategories.toList(),
                allWords = allWords,
                settings = settings.value,
                timerDurationSeconds = current.discussionMinutes * 60,
            )
            stopTimerJob()
            _activeMatch.value = match
            _revealUi.value = RevealUiState()
            onReady()
        }
    }

    // --- Reveal Flow ---

    fun selectPlayerForReveal(index: Int) {
        val match = _activeMatch.value ?: return
        if (index !in match.players.indices) return
        val player = match.players[index]
        // Locked after CONTINUE until WATCH AGAIN restarts the reveal cycle
        if (player.hasCompletedReveal) return
        _revealUi.value = RevealUiState(selectedPlayerIndex = index, hasOpenedSecretCard = false)
    }

    fun openSelectedPlayerCard() {
        if (_revealUi.value.selectedPlayerIndex == null) return
        _revealUi.update { it.copy(hasOpenedSecretCard = true) }
    }

    fun completeSelectedPlayerTurn() {
        val match = _activeMatch.value ?: return
        val idx = _revealUi.value.selectedPlayerIndex ?: return
        if (idx !in match.players.indices) return

        // Even if the player presses CONTINUE without viewing their word, their turn locks!
        val updatedPlayers = match.players.toMutableList()
        updatedPlayers[idx] = updatedPlayers[idx].copy(hasCompletedReveal = true)
        val allDone = updatedPlayers.all { it.hasCompletedReveal }

        _activeMatch.value = match.copy(
            players = updatedPlayers,
            phase = if (allDone) GamePhase.REVEAL_COMPLETE else GamePhase.REVEAL,
        )
        _revealUi.value = RevealUiState(selectedPlayerIndex = null, hasOpenedSecretCard = false)
    }

    fun getSelectedPlayerRevealPayload(): RevealPayload? {
        val match = _activeMatch.value ?: return null
        val idx = _revealUi.value.selectedPlayerIndex ?: return null
        if (idx !in match.players.indices) return null
        return GameEngine.resolveRevealPayload(
            assignment = match.players[idx],
            allAssignments = match.players,
            secretWord = match.secretWord,
            settings = match.settings,
        )
    }

    fun watchAgain() {
        val match = _activeMatch.value ?: return
        // Preserve exact same word, roles, categories, and settings; restart private reveal
        val resetPlayers = match.players.map { it.copy(hasCompletedReveal = false) }
        _activeMatch.value = match.copy(
            players = resetPlayers,
            phase = GamePhase.REVEAL,
        )
        _revealUi.value = RevealUiState()
    }

    fun startDiscussionPhase() {
        val match = _activeMatch.value ?: return
        if (match.players.any { !it.hasCompletedReveal }) return
        _activeMatch.value = match.copy(
            phase = GamePhase.DISCUSSION,
            isTimerRunning = false,
        )
    }

    // --- Discussion Timer ---

    fun toggleTimer() {
        val match = _activeMatch.value ?: return
        if (match.phase != GamePhase.DISCUSSION) return
        if (match.isTimerRunning) {
            stopTimerJob()
            _activeMatch.value = match.copy(isTimerRunning = false)
        } else {
            if (match.timerRemainingSeconds <= 0) {
                _activeMatch.value = match.copy(
                    timerRemainingSeconds = match.timerDurationSeconds,
                    isTimerRunning = true,
                )
            } else {
                _activeMatch.value = match.copy(isTimerRunning = true)
            }
            startTimerLoop()
        }
    }

    fun resetTimer() {
        val match = _activeMatch.value ?: return
        stopTimerJob()
        _activeMatch.value = match.copy(
            timerRemainingSeconds = match.timerDurationSeconds,
            isTimerRunning = false,
        )
    }

    fun endDiscussion() {
        val match = _activeMatch.value ?: return
        stopTimerJob()
        _activeMatch.value = match.copy(
            phase = GamePhase.RESULTS,
            isTimerRunning = false,
        )
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeMatch.value ?: break
                if (!current.isTimerRunning || current.phase != GamePhase.DISCUSSION) break
                val next = (current.timerRemainingSeconds - 1).coerceAtLeast(0)
                _activeMatch.value = current.copy(
                    timerRemainingSeconds = next,
                    isTimerRunning = next > 0,
                )
                if (next <= 0) break
            }
        }
    }

    private fun stopTimerJob() {
        timerJob?.cancel()
        timerJob = null
    }

    // --- Results & Scoring ---

    fun toggleIdentifiedPlayer(playerName: String) {
        val match = _activeMatch.value ?: return
        val updated = match.identifiedImposters.toMutableList()
        if (playerName in updated) {
            updated.remove(playerName)
        } else {
            updated.add(playerName)
        }
        _activeMatch.value = match.copy(identifiedImposters = updated)
    }

    fun submitWinner(winnerTeam: WinnerTeam) {
        val match = _activeMatch.value ?: return
        if (match.isScored) {
            // Idempotent protection: never award duplicate points
            _activeMatch.value = match.copy(winnerTeam = winnerTeam)
            return
        }
        val scoredMatch = match.copy(
            winnerTeam = winnerTeam,
            isScored = true,
        )
        _activeMatch.value = scoredMatch
        viewModelScope.launch {
            gameRepository.recordMatchResult(scoredMatch, winnerTeam)
        }
    }

    // --- Saved Games ---

    fun saveCurrentGame(customName: String, onSaved: () -> Unit = {}) {
        val match = _activeMatch.value ?: return
        stopTimerJob()
        val pausedMatch = match.copy(isTimerRunning = false)
        viewModelScope.launch {
            val savedId = gameRepository.saveGame(customName, pausedMatch)
            _activeMatch.value = pausedMatch.copy(savedGameId = savedId)
            _statusBanner.value = "Saved \"${customName.trim().ifEmpty { "Match" }}\""
            onSaved()
        }
    }

    fun loadSavedGame(entity: SavedGameEntity, onLoaded: (GamePhase) -> Unit) {
        stopTimerJob()
        val restored = MatchStateSerializer.fromJson(entity.stateJson, savedGameId = entity.id)
        _activeMatch.value = restored
        _revealUi.value = RevealUiState()
        onLoaded(restored.phase)
    }

    fun deleteSavedGame(id: Long) {
        viewModelScope.launch {
            gameRepository.deleteSavedGame(id)
        }
    }

    fun clearStats() {
        viewModelScope.launch {
            gameRepository.clearPlayerStats()
            _statusBanner.value = "Player statistics cleared."
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimerJob()
    }
}
