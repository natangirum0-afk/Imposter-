package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    fun observeAccountById(id: Long): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE normalizedUsername = :normalized LIMIT 1")
    suspend fun getAccountByUsername(normalized: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(account: AccountEntity): Long

    @Query(
        "UPDATE accounts SET imposterHints = :imposterHints, everyoneCanSeeHints = :everyoneCanSeeHints, impostersSeeTeammates = :impostersSeeTeammates WHERE id = :accountId",
    )
    suspend fun updateSettings(
        accountId: Long,
        imposterHints: Boolean,
        everyoneCanSeeHints: Boolean,
        impostersSeeTeammates: Boolean,
    )
}

@Dao
interface PlayerStatsDao {
    @Query("SELECT * FROM player_stats WHERE accountId = :accountId ORDER BY totalPoints DESC, wins DESC, playerName ASC")
    fun observeStatsForAccount(accountId: Long): Flow<List<PlayerStatsEntity>>

    @Query("SELECT * FROM player_stats WHERE accountId = :accountId AND normalizedName = :normalizedName LIMIT 1")
    suspend fun getPlayerStat(accountId: Long, normalizedName: String): PlayerStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stat: PlayerStatsEntity): Long

    @Update
    suspend fun update(stat: PlayerStatsEntity)

    @Query("DELETE FROM player_stats WHERE accountId = :accountId")
    suspend fun clearForAccount(accountId: Long)
}

@Dao
interface SavedGameDao {
    @Query("SELECT * FROM saved_games WHERE accountId = :accountId ORDER BY updatedAt DESC")
    fun observeSavedGames(accountId: Long): Flow<List<SavedGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(game: SavedGameEntity): Long

    @Query("DELETE FROM saved_games WHERE id = :id")
    suspend fun deleteById(id: Long)
}
