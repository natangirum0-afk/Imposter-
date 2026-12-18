package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.engine.GameEngine
import com.example.data.model.ActiveMatchState
import com.example.data.model.GameSettings
import com.example.data.model.PlayerRole
import com.example.data.model.WinnerTeam
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class GameRepository(
    context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context),
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("imposter_session_prefs", Context.MODE_PRIVATE)

    private val accountDao = db.accountDao()
    private val statsDao = db.playerStatsDao()
    private val savedGameDao = db.savedGameDao()

    private val _activeAccountId = MutableStateFlow(prefs.getLong(KEY_ACCOUNT_ID, NO_ACCOUNT))

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeAccount: Flow<AccountEntity?> = _activeAccountId.flatMapLatest { id ->
        if (id == NO_ACCOUNT) flowOf(null) else accountDao.observeAccountById(id)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeSettings: Flow<GameSettings> = activeAccount.map { account ->
        if (account == null) {
            GameSettings()
        } else {
            GameSettings(
                imposterHints = account.imposterHints,
                everyoneCanSeeHints = account.everyoneCanSeeHints,
                impostersSeeTeammates = account.impostersSeeTeammates,
            )
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val playerStats: Flow<List<PlayerStatsEntity>> = _activeAccountId.flatMapLatest { id ->
        if (id == NO_ACCOUNT) flowOf(emptyList()) else statsDao.observeStatsForAccount(id)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val savedGames: Flow<List<SavedGameEntity>> = _activeAccountId.flatMapLatest { id ->
        if (id == NO_ACCOUNT) flowOf(emptyList()) else savedGameDao.observeSavedGames(id)
    }

    suspend fun signUp(usernameRaw: String, password: String): Result<AccountEntity> {
        val username = usernameRaw.trim()
        if (username.length < 2) {
            return Result.failure(IllegalArgumentException("Username must be at least 2 characters."))
        }
        if (username.length > 24) {
            return Result.failure(IllegalArgumentException("Username must be 24 characters or fewer."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        val normalized = username.lowercase()
        val existing = accountDao.getAccountByUsername(normalized)
        if (existing != null) {
            return Result.failure(IllegalStateException("That username already exists on this device."))
        }
        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(password, salt)
        val account = AccountEntity(
            username = username,
            normalizedUsername = normalized,
            passwordSalt = salt,
            passwordHash = hash,
        )
        val newId = accountDao.insert(account)
        val saved = account.copy(id = newId)
        setActiveAccountId(newId)
        return Result.success(saved)
    }

    suspend fun logIn(usernameRaw: String, password: String): Result<AccountEntity> {
        val username = usernameRaw.trim()
        if (username.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter both username and password."))
        }
        val account = accountDao.getAccountByUsername(username.lowercase())
            ?: return Result.failure(IllegalArgumentException("No local profile found with that username."))
        if (!PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        setActiveAccountId(account.id)
        return Result.success(account)
    }

    fun logOut() {
        setActiveAccountId(NO_ACCOUNT)
    }

    suspend fun updateSettings(settings: GameSettings) {
        val id = _activeAccountId.value
        if (id == NO_ACCOUNT) return
        accountDao.updateSettings(
            accountId = id,
            imposterHints = settings.imposterHints,
            everyoneCanSeeHints = settings.everyoneCanSeeHints,
            impostersSeeTeammates = settings.impostersSeeTeammates,
        )
    }

    suspend fun recordMatchResult(state: ActiveMatchState, winnerTeam: WinnerTeam) {
        val accountId = _activeAccountId.value
        if (accountId == NO_ACCOUNT) return

        val deltas = GameEngine.calculateScoreDeltas(state.players, winnerTeam)
        state.players.forEach { assignment ->
            val normalized = assignment.playerName.trim().lowercase()
            val existing = statsDao.getPlayerStat(accountId, normalized)
            val pointsDelta = deltas[assignment.playerName] ?: 0
            val won = when (winnerTeam) {
                WinnerTeam.IMPOSTERS -> assignment.role == PlayerRole.IMPOSTER
                WinnerTeam.CIVILIANS -> assignment.role == PlayerRole.CIVILIAN
            }
            if (existing == null) {
                statsDao.insert(
                    PlayerStatsEntity(
                        accountId = accountId,
                        playerName = assignment.playerName.trim(),
                        normalizedName = normalized,
                        gamesPlayed = 1,
                        wins = if (won) 1 else 0,
                        losses = if (won) 0 else 1,
                        totalPoints = pointsDelta,
                        imposterCount = if (assignment.role == PlayerRole.IMPOSTER) 1 else 0,
                        civilianCount = if (assignment.role == PlayerRole.CIVILIAN) 1 else 0,
                    ),
                )
            } else {
                statsDao.update(
                    existing.copy(
                        playerName = assignment.playerName.trim(),
                        gamesPlayed = existing.gamesPlayed + 1,
                        wins = existing.wins + if (won) 1 else 0,
                        losses = existing.losses + if (won) 0 else 1,
                        totalPoints = existing.totalPoints + pointsDelta,
                        imposterCount = existing.imposterCount + if (assignment.role == PlayerRole.IMPOSTER) 1 else 0,
                        civilianCount = existing.civilianCount + if (assignment.role == PlayerRole.CIVILIAN) 1 else 0,
                    ),
                )
            }
        }

        // Remove saved unfinished entry once match finishes
        state.savedGameId?.let { savedGameDao.deleteById(it) }
    }

    suspend fun saveGame(customName: String, state: ActiveMatchState): Long {
        val accountId = _activeAccountId.value
        require(accountId != NO_ACCOUNT) { "Log in to save games." }
        val cleanName = customName.trim().ifEmpty { "Match ${state.players.size}P" }
        val summary = state.selectedCategories.joinToString(", ")
        val entity = SavedGameEntity(
            id = state.savedGameId ?: 0L,
            accountId = accountId,
            customName = cleanName,
            phaseName = state.phase.name,
            playerCount = state.players.size,
            imposterCount = state.imposterCount,
            categoriesSummary = summary,
            stateJson = MatchStateSerializer.toJson(state),
            updatedAt = System.currentTimeMillis(),
        )
        return savedGameDao.insertOrUpdate(entity)
    }

    suspend fun deleteSavedGame(id: Long) {
        savedGameDao.deleteById(id)
    }

    suspend fun clearPlayerStats() {
        val accountId = _activeAccountId.value
        if (accountId != NO_ACCOUNT) {
            statsDao.clearForAccount(accountId)
        }
    }

    private fun setActiveAccountId(id: Long) {
        prefs.edit().putLong(KEY_ACCOUNT_ID, id).apply()
        _activeAccountId.value = id
    }

    companion object {
        private const val KEY_ACCOUNT_ID = "logged_in_account_id"
        private const val NO_ACCOUNT = -1L
    }
}
