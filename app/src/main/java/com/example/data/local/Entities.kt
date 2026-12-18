package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    indices = [Index(value = ["normalizedUsername"], unique = true)],
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val normalizedUsername: String,
    val passwordSalt: String,
    val passwordHash: String,
    val imposterHints: Boolean = true,
    val everyoneCanSeeHints: Boolean = false,
    val impostersSeeTeammates: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "player_stats",
    indices = [Index(value = ["accountId", "normalizedName"], unique = true)],
)
data class PlayerStatsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val playerName: String,
    val normalizedName: String,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val totalPoints: Int = 0,
    val imposterCount: Int = 0,
    val civilianCount: Int = 0,
)

@Entity(
    tableName = "saved_games",
    indices = [Index(value = ["accountId"])],
)
data class SavedGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val customName: String,
    val phaseName: String,
    val playerCount: Int,
    val imposterCount: Int,
    val categoriesSummary: String,
    val stateJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)
