package com.example.data.local

import com.example.data.model.ActiveMatchState
import com.example.data.model.GamePhase
import com.example.data.model.GameSettings
import com.example.data.model.PlayerAssignment
import com.example.data.model.PlayerRole
import com.example.data.model.WinnerTeam
import com.example.data.model.WordEntry
import org.json.JSONArray
import org.json.JSONObject

object MatchStateSerializer {
    fun toJson(state: ActiveMatchState): String {
        val root = JSONObject()
        root.put("matchId", state.matchId)
        root.put("imposterCount", state.imposterCount)
        root.put("phase", state.phase.name)
        root.put("timerDurationSeconds", state.timerDurationSeconds)
        root.put("timerRemainingSeconds", state.timerRemainingSeconds)
        root.put("winnerTeam", state.winnerTeam?.name ?: JSONObject.NULL)
        root.put("isScored", state.isScored)

        val playersArr = JSONArray()
        state.players.forEach { p ->
            val pObj = JSONObject()
            pObj.put("playerName", p.playerName)
            pObj.put("role", p.role.name)
            pObj.put("hasCompletedReveal", p.hasCompletedReveal)
            playersArr.put(pObj)
        }
        root.put("players", playersArr)

        val catsArr = JSONArray()
        state.selectedCategories.forEach { catsArr.put(it) }
        root.put("selectedCategories", catsArr)

        val wordObj = JSONObject()
        wordObj.put("word", state.secretWord.word)
        wordObj.put("category", state.secretWord.category)
        wordObj.put("emoji", state.secretWord.emoji)
        wordObj.put("hint", state.secretWord.hint)
        root.put("secretWord", wordObj)

        val settingsObj = JSONObject()
        settingsObj.put("imposterHints", state.settings.imposterHints)
        settingsObj.put("everyoneCanSeeHints", state.settings.everyoneCanSeeHints)
        settingsObj.put("impostersSeeTeammates", state.settings.impostersSeeTeammates)
        root.put("settings", settingsObj)

        val identifiedArr = JSONArray()
        state.identifiedImposters.forEach { identifiedArr.put(it) }
        root.put("identifiedImposters", identifiedArr)

        return root.toString()
    }

    fun fromJson(json: String, savedGameId: Long? = null): ActiveMatchState {
        val root = JSONObject(json)
        val playersArr = root.getJSONArray("players")
        val players = buildList {
            for (i in 0 until playersArr.length()) {
                val pObj = playersArr.getJSONObject(i)
                add(
                    PlayerAssignment(
                        playerName = pObj.getString("playerName"),
                        role = PlayerRole.valueOf(pObj.getString("role")),
                        hasCompletedReveal = pObj.getBoolean("hasCompletedReveal"),
                    ),
                )
            }
        }

        val catsArr = root.getJSONArray("selectedCategories")
        val categories = buildList {
            for (i in 0 until catsArr.length()) {
                add(catsArr.getString(i))
            }
        }

        val wordObj = root.getJSONObject("secretWord")
        val secretWord = WordEntry(
            word = wordObj.getString("word"),
            category = wordObj.getString("category"),
            emoji = wordObj.getString("emoji"),
            hint = wordObj.getString("hint"),
        )

        val settingsObj = root.getJSONObject("settings")
        val settings = GameSettings(
            imposterHints = settingsObj.getBoolean("imposterHints"),
            everyoneCanSeeHints = settingsObj.getBoolean("everyoneCanSeeHints"),
            impostersSeeTeammates = settingsObj.getBoolean("impostersSeeTeammates"),
        )

        val identifiedArr = root.optJSONArray("identifiedImposters") ?: JSONArray()
        val identified = buildList {
            for (i in 0 until identifiedArr.length()) {
                add(identifiedArr.getString(i))
            }
        }

        val winnerRaw = if (root.isNull("winnerTeam")) null else root.optString("winnerTeam", "")
        val winnerTeam = winnerRaw?.takeIf { it.isNotEmpty() }?.let { WinnerTeam.valueOf(it) }

        return ActiveMatchState(
            matchId = root.getString("matchId"),
            savedGameId = savedGameId,
            players = players,
            selectedCategories = categories,
            imposterCount = root.getInt("imposterCount"),
            secretWord = secretWord,
            settings = settings,
            phase = GamePhase.valueOf(root.getString("phase")),
            timerDurationSeconds = root.optInt("timerDurationSeconds", 180),
            timerRemainingSeconds = root.optInt("timerRemainingSeconds", 180),
            isTimerRunning = false,
            winnerTeam = winnerTeam,
            identifiedImposters = identified,
            isScored = root.optBoolean("isScored", false),
        )
    }
}
