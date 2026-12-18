package com.example.data.model

object CategoryCatalog {
    const val MIXED = "Mixed"

    val baseCategories: List<String> = listOf(
        "Food and Drinks",
        "Anime",
        "Movies and TV Shows",
        "Professions",
        "Football",
        "Animals",
        "Countries and Places",
        "Technology",
        "Video Games",
        "Celebrities",
        "Superheroes",
        "Sports",
        "School and Education",
        "Flags",
        "Nature",
        "Vehicles",
        "Brands",
        "History",
        "Mythology",
        "Science",
        "Music",
        "Cartoon Characters",
        "Household Objects",
        "Tools",
    )

    val allCategories: List<String> = baseCategories + MIXED

    fun iconForCategory(category: String): String = when (category) {
        "Food and Drinks" -> "🍕"
        "Anime" -> "🍥"
        "Movies and TV Shows" -> "🎬"
        "Professions" -> "💼"
        "Football" -> "⚽"
        "Animals" -> "🦁"
        "Countries and Places" -> "🌍"
        "Technology" -> "💻"
        "Video Games" -> "🎮"
        "Celebrities" -> "🌟"
        "Superheroes" -> "🦸"
        "Sports" -> "🏆"
        "School and Education" -> "🎓"
        "Flags" -> "🏁"
        "Nature" -> "🌿"
        "Vehicles" -> "🏎️"
        "Brands" -> "🏷️"
        "History" -> "🏛️"
        "Mythology" -> "⚡"
        "Science" -> "🔬"
        "Music" -> "🎵"
        "Cartoon Characters" -> "📺"
        "Household Objects" -> "🛋️"
        "Tools" -> "🔧"
        "Mixed" -> "🎲"
        else -> "♟️"
    }
}

data class WordEntry(
    val word: String,
    val category: String,
    val emoji: String,
    val hint: String,
)

data class GameSettings(
    val imposterHints: Boolean = true,
    val everyoneCanSeeHints: Boolean = false,
    val impostersSeeTeammates: Boolean = true,
)

enum class PlayerRole {
    CIVILIAN,
    IMPOSTER,
}

data class PlayerAssignment(
    val playerName: String,
    val role: PlayerRole,
    val hasCompletedReveal: Boolean = false,
)

sealed interface RevealPayload {
    data class CivilianReveal(
        val word: String,
        val emoji: String,
        val hintText: String?,
    ) : RevealPayload

    /**
     * Imposter reveal payload intentionally has NO emoji field.
     * Any hintText passed here is guaranteed emoji-free.
     */
    data class ImposterReveal(
        val hintText: String?,
        val teammates: List<String>?,
    ) : RevealPayload
}

enum class GamePhase {
    REVEAL,
    REVEAL_COMPLETE,
    DISCUSSION,
    RESULTS,
}

enum class WinnerTeam {
    CIVILIANS,
    IMPOSTERS,
}

data class ActiveMatchState(
    val matchId: String,
    val savedGameId: Long? = null,
    val players: List<PlayerAssignment>,
    val selectedCategories: List<String>,
    val imposterCount: Int,
    val secretWord: WordEntry,
    val settings: GameSettings,
    val phase: GamePhase = GamePhase.REVEAL,
    val timerDurationSeconds: Int = 180,
    val timerRemainingSeconds: Int = 180,
    val isTimerRunning: Boolean = false,
    val winnerTeam: WinnerTeam? = null,
    val identifiedImposters: List<String> = emptyList(),
    val isScored: Boolean = false,
)
