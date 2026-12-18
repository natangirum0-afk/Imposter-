package com.example.data.engine

import com.example.data.model.ActiveMatchState
import com.example.data.model.CategoryCatalog
import com.example.data.model.GamePhase
import com.example.data.model.GameSettings
import com.example.data.model.PlayerAssignment
import com.example.data.model.PlayerRole
import com.example.data.model.RevealPayload
import com.example.data.model.WinnerTeam
import com.example.data.model.WordEntry
import java.security.SecureRandom
import java.util.Random
import java.util.UUID

object GameEngine {

    const val MIN_PLAYERS = 3
    const val POINTS_IMPOSTER_WIN = 3
    const val POINTS_CIVILIAN_WIN = 2

    fun validatePlayers(players: List<String>): String? {
        if (players.size < MIN_PLAYERS) {
            return "At least $MIN_PLAYERS players are required to start."
        }
        val trimmed = players.map { it.trim() }
        if (trimmed.any { it.isEmpty() }) {
            return "Player names cannot be empty."
        }
        val uniqueCount = trimmed.map { it.lowercase() }.toSet().size
        if (uniqueCount != trimmed.size) {
            return "Duplicate player names are not allowed."
        }
        return null
    }

    fun validateImposterCount(playerCount: Int, imposterCount: Int): String? {
        if (playerCount < MIN_PLAYERS) {
            return "Add at least $MIN_PLAYERS players before choosing imposters."
        }
        if (imposterCount < 1) {
            return "Select at least 1 imposter."
        }
        if (imposterCount >= playerCount) {
            return "At least 1 civilian is required. Maximum imposters for $playerCount players is ${playerCount - 1}."
        }
        return null
    }

    fun pickSecretWord(
        allWords: List<WordEntry>,
        selectedCategories: Set<String>,
        random: Random = SecureRandom(),
    ): WordEntry {
        require(allWords.isNotEmpty()) { "Word database is empty." }
        val pool = if (selectedCategories.isEmpty() || CategoryCatalog.MIXED in selectedCategories) {
            allWords
        } else {
            allWords.filter { it.category in selectedCategories }
        }
        val safePool = pool.ifEmpty { allWords }
        return safePool[random.nextInt(safePool.size)]
    }

    fun assignRoles(
        playerNames: List<String>,
        imposterCount: Int,
        random: Random = SecureRandom(),
    ): List<PlayerAssignment> {
        val playerError = validatePlayers(playerNames)
        require(playerError == null) { playerError ?: "Invalid players" }
        val imposterError = validateImposterCount(playerNames.size, imposterCount)
        require(imposterError == null) { imposterError ?: "Invalid imposter count" }

        val indices = playerNames.indices.toMutableList()
        // Secure Fisher-Yates shuffle to pick exact distinct imposters
        for (i in indices.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = indices[i]
            indices[i] = indices[j]
            indices[j] = tmp
        }
        val imposterIndices = indices.take(imposterCount).toSet()

        return playerNames.mapIndexed { idx, name ->
            PlayerAssignment(
                playerName = name.trim(),
                role = if (idx in imposterIndices) PlayerRole.IMPOSTER else PlayerRole.CIVILIAN,
                hasCompletedReveal = false,
            )
        }
    }

    fun createNewMatch(
        playerNames: List<String>,
        imposterCount: Int,
        selectedCategories: List<String>,
        allWords: List<WordEntry>,
        settings: GameSettings,
        timerDurationSeconds: Int = 180,
        random: Random = SecureRandom(),
    ): ActiveMatchState {
        val word = pickSecretWord(allWords, selectedCategories.toSet(), random)
        val assignments = assignRoles(playerNames, imposterCount, random)
        return ActiveMatchState(
            matchId = UUID.randomUUID().toString(),
            players = assignments,
            selectedCategories = selectedCategories,
            imposterCount = imposterCount,
            secretWord = word,
            settings = settings,
            phase = GamePhase.REVEAL,
            timerDurationSeconds = timerDurationSeconds,
            timerRemainingSeconds = timerDurationSeconds,
            isTimerRunning = false,
        )
    }

    /**
     * Exact hint priority logic:
     * 1. Everyone Can See Hints ON -> all players receive hint.
     * 2. Everyone Can See Hints OFF & Imposter Hints ON -> only imposters receive hint.
     * 3. Both OFF -> nobody receives hint.
     * Civilians always receive secret word & matching emoji.
     * Imposters NEVER receive any emoji.
     */
    fun resolveRevealPayload(
        assignment: PlayerAssignment,
        allAssignments: List<PlayerAssignment>,
        secretWord: WordEntry,
        settings: GameSettings,
    ): RevealPayload {
        val cleanHint = sanitizeNoEmoji(secretWord.hint)
        val hintForAll = settings.everyoneCanSeeHints
        val hintForImposter = settings.everyoneCanSeeHints || settings.imposterHints

        return when (assignment.role) {
            PlayerRole.CIVILIAN -> {
                RevealPayload.CivilianReveal(
                    word = secretWord.word,
                    emoji = secretWord.emoji,
                    hintText = if (hintForAll) cleanHint else null,
                )
            }
            PlayerRole.IMPOSTER -> {
                val teammates = if (settings.impostersSeeTeammates) {
                    allAssignments
                        .filter { it.role == PlayerRole.IMPOSTER && it.playerName != assignment.playerName }
                        .map { it.playerName }
                } else {
                    null
                }
                RevealPayload.ImposterReveal(
                    hintText = if (hintForImposter) cleanHint else null,
                    teammates = teammates,
                )
            }
        }
    }

    fun calculateScoreDeltas(
        assignments: List<PlayerAssignment>,
        winnerTeam: WinnerTeam,
    ): Map<String, Int> {
        return assignments.associate { player ->
            val points = when (winnerTeam) {
                WinnerTeam.IMPOSTERS -> if (player.role == PlayerRole.IMPOSTER) POINTS_IMPOSTER_WIN else 0
                WinnerTeam.CIVILIANS -> if (player.role == PlayerRole.CIVILIAN) POINTS_CIVILIAN_WIN else 0
            }
            player.playerName to points
        }
    }

    /**
     * Strips all emojis, variation selectors, zero-width joiners, and symbol pictographs
     * so imposter screens remain 100% text-only.
     */
    fun sanitizeNoEmoji(input: String): String {
        val sb = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            val charCount = Character.charCount(cp)
            val isEmojiOrSymbol =
                (cp in 0x1F300..0x1FAFF) ||
                    (cp in 0x2600..0x27BF) ||
                    (cp in 0x1F1E6..0x1F1FF) ||
                    (cp in 0x2300..0x23FF) ||
                    (cp == 0x200D) ||
                    (cp == 0xFE0F) ||
                    (cp == 0xFE0E) ||
                    (cp in 0x2B00..0x2BFF)
            if (!isEmojiOrSymbol) {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }
}
