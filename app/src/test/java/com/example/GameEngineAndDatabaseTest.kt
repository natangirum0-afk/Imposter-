package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.engine.GameEngine
import com.example.data.local.AppDatabase
import com.example.data.local.GameRepository
import com.example.data.local.MatchStateSerializer
import com.example.data.local.WordRepository
import com.example.data.model.CategoryCatalog
import com.example.data.model.GamePhase
import com.example.data.model.GameSettings
import com.example.data.model.PlayerRole
import com.example.data.model.RevealPayload
import com.example.data.model.WinnerTeam
import com.example.data.model.WordEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameEngineAndDatabaseTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var wordRepo: WordRepository
    private lateinit var gameRepo: GameRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        wordRepo = WordRepository(context)
        gameRepo = GameRepository(context, db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `word database has 25 categories, 200+ entries per category, 5000+ total, and emoji-free hints`() = runBlocking {
        val allWords = wordRepo.getAllWords()
        val counts = wordRepo.getCategoryCounts()

        assertEquals(25, CategoryCatalog.allCategories.size)
        assertTrue("Expected at least 5000 total entries, got ${allWords.size}", allWords.size >= 5000)

        CategoryCatalog.baseCategories.forEach { cat ->
            val catCount = counts[cat] ?: 0
            assertTrue("Category '$cat' has only $catCount entries (need >= 200)", catCount >= 200)
        }
        assertTrue("Mixed count must be >= 5000", (counts[CategoryCatalog.MIXED] ?: 0) >= 5000)

        allWords.forEach { entry ->
            assertTrue("Word blank in ${entry.category}", entry.word.isNotBlank())
            assertTrue("Emoji missing for ${entry.word}", entry.emoji.isNotBlank())
            assertTrue("Hint blank for ${entry.word}", entry.hint.isNotBlank())
            assertEquals(
                "Hint for '${entry.word}' must contain no emojis",
                entry.hint,
                GameEngine.sanitizeNoEmoji(entry.hint),
            )
        }
    }

    @Test
    fun `three-player and twelve-player role assignment leaves at least one civilian and no duplicates`() {
        val threePlayers = listOf("Abebe", "Michael", "David")
        val match3 = GameEngine.assignRoles(threePlayers, imposterCount = 1)
        assertEquals(3, match3.size)
        assertEquals(1, match3.count { it.role == PlayerRole.IMPOSTER })
        assertEquals(2, match3.count { it.role == PlayerRole.CIVILIAN })

        val twelvePlayers = (1..12).map { "Player $it" }
        val match12 = GameEngine.assignRoles(twelvePlayers, imposterCount = 3)
        assertEquals(12, match12.size)
        assertEquals(3, match12.count { it.role == PlayerRole.IMPOSTER })
        assertEquals(9, match12.count { it.role == PlayerRole.CIVILIAN })
        assertEquals(12, match12.map { it.playerName }.toSet().size)

        assertNotNull(GameEngine.validateImposterCount(playerCount = 3, imposterCount = 3))
        assertNotNull(GameEngine.validatePlayers(listOf("Abebe", "abebe", "David")))
        assertNotNull(GameEngine.validatePlayers(listOf("Abebe", "David")))
    }

    @Test
    fun `hint priority and imposter emoji restriction across all setting combinations`() {
        val sampleWord = WordEntry(
            word = "Dolphin",
            category = "Animals",
            emoji = "🐬",
            hint = "A sea animal 🐬",
        )
        val assignments = GameEngine.assignRoles(
            listOf("P1", "P2", "P3", "P4", "P5"),
            imposterCount = 2,
        )
        val imposter = assignments.first { it.role == PlayerRole.IMPOSTER }
        val civilian = assignments.first { it.role == PlayerRole.CIVILIAN }

        // 1. Everyone Can See Hints ON overrides Imposter Hints OFF
        val allHints = GameSettings(imposterHints = false, everyoneCanSeeHints = true, impostersSeeTeammates = true)
        val impAll = GameEngine.resolveRevealPayload(imposter, assignments, sampleWord, allHints) as RevealPayload.ImposterReveal
        val civAll = GameEngine.resolveRevealPayload(civilian, assignments, sampleWord, allHints) as RevealPayload.CivilianReveal
        assertEquals("A sea animal", impAll.hintText)
        assertEquals("A sea animal", civAll.hintText)
        assertEquals("🐬", civAll.emoji)
        assertEquals(1, impAll.teammates?.size)

        // 2. Everyone OFF + Imposter Hints ON -> only imposter gets hint
        val impOnly = GameSettings(imposterHints = true, everyoneCanSeeHints = false, impostersSeeTeammates = false)
        val impPayload = GameEngine.resolveRevealPayload(imposter, assignments, sampleWord, impOnly) as RevealPayload.ImposterReveal
        val civPayload = GameEngine.resolveRevealPayload(civilian, assignments, sampleWord, impOnly) as RevealPayload.CivilianReveal
        assertEquals("A sea animal", impPayload.hintText)
        assertNull(civPayload.hintText)
        assertNull(impPayload.teammates)

        // 3. Both OFF -> nobody gets hint
        val noHints = GameSettings(imposterHints = false, everyoneCanSeeHints = false, impostersSeeTeammates = true)
        val impNone = GameEngine.resolveRevealPayload(imposter, assignments, sampleWord, noHints) as RevealPayload.ImposterReveal
        val civNone = GameEngine.resolveRevealPayload(civilian, assignments, sampleWord, noHints) as RevealPayload.CivilianReveal
        assertNull(impNone.hintText)
        assertNull(civNone.hintText)
    }

    @Test
    fun `scoring awards 3 points to imposters on imposter win and 2 points to civilians on civilian win`() {
        val assignments = GameEngine.assignRoles((1..12).map { "Player $it" }, imposterCount = 3)
        val imposterWinDeltas = GameEngine.calculateScoreDeltas(assignments, WinnerTeam.IMPOSTERS)
        assignments.forEach { p ->
            val expected = if (p.role == PlayerRole.IMPOSTER) 3 else 0
            assertEquals(expected, imposterWinDeltas[p.playerName])
        }

        val civilianWinDeltas = GameEngine.calculateScoreDeltas(assignments, WinnerTeam.CIVILIANS)
        assignments.forEach { p ->
            val expected = if (p.role == PlayerRole.CIVILIAN) 2 else 0
            assertEquals(expected, civilianWinDeltas[p.playerName])
        }
    }

    @Test
    fun `offline accounts, settings, saved games, and player stats persist via Room`() = runBlocking {
        val signUpResult = gameRepo.signUp("Nathan", "secret123")
        assertTrue(signUpResult.isSuccess)
        val account = gameRepo.activeAccount.first()
        assertEquals("Nathan", account?.username)

        gameRepo.updateSettings(
            GameSettings(
                imposterHints = false,
                everyoneCanSeeHints = true,
                impostersSeeTeammates = false,
            ),
        )
        val updatedSettings = gameRepo.activeSettings.first()
        assertEquals(false, updatedSettings.imposterHints)
        assertEquals(true, updatedSettings.everyoneCanSeeHints)
        assertEquals(false, updatedSettings.impostersSeeTeammates)

        val allWords = wordRepo.getAllWords()
        val match = GameEngine.createNewMatch(
            playerNames = listOf("Abebe", "Michael", "David", "John"),
            imposterCount = 1,
            selectedCategories = listOf("Anime", "Football"),
            allWords = allWords,
            settings = updatedSettings,
        )
        val savedId = gameRepo.saveGame("Friday Night", match)
        val savedList = gameRepo.savedGames.first()
        assertEquals(1, savedList.size)
        assertEquals("Friday Night", savedList.first().customName)

        val restored = MatchStateSerializer.fromJson(savedList.first().stateJson, savedGameId = savedId)
        assertEquals(match.secretWord.word, restored.secretWord.word)
        assertEquals(GamePhase.REVEAL, restored.phase)

        gameRepo.recordMatchResult(restored, WinnerTeam.CIVILIANS)
        val stats = gameRepo.playerStats.first()
        assertEquals(4, stats.size)
        assertTrue(gameRepo.savedGames.first().isEmpty())

        gameRepo.logOut()
        assertNull(gameRepo.activeAccount.first())
        assertTrue(gameRepo.logIn("Nathan", "secret123").isSuccess)
    }
}
