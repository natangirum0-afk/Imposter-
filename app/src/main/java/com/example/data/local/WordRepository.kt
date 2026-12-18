package com.example.data.local

import android.content.Context
import com.example.data.model.CategoryCatalog
import com.example.data.model.WordEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.InputStream

class WordRepository(private val context: Context) {

    private val mutex = Mutex()
    @Volatile
    private var cachedWords: List<WordEntry>? = null

    suspend fun getAllWords(): List<WordEntry> {
        cachedWords?.let { return it }
        return mutex.withLock {
            cachedWords?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                context.assets.open("words_db.json").use { stream ->
                    parseWordsStream(stream)
                }
            }
            cachedWords = loaded
            loaded
        }
    }

    suspend fun getCategoryCounts(): Map<String, Int> {
        val all = getAllWords()
        val grouped = all.groupingBy { it.category }.eachCount().toMutableMap()
        grouped[CategoryCatalog.MIXED] = all.size
        return grouped
    }

    companion object {
        fun parseWordsStream(stream: InputStream): List<WordEntry> {
            val jsonText = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val array = JSONArray(jsonText)
            val result = ArrayList<WordEntry>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    WordEntry(
                        word = obj.getString("w"),
                        category = obj.getString("c"),
                        emoji = obj.getString("e"),
                        hint = obj.getString("h"),
                    ),
                )
            }
            return result
        }
    }
}
