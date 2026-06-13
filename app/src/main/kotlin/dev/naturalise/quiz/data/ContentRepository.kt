package dev.naturalise.quiz.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the bundled items.json from assets on first use, caches in memory.
 * The single point of indirection where v2 will swap in a network source —
 * the ViewModel only sees `loadAll()`.
 */
class ContentRepository(private val appContext: Context) {

    @Volatile private var cache: List<Item>? = null

    suspend fun loadAll(): List<Item> {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val text = appContext.assets.open("items.json").bufferedReader().use { it.readText() }
            val items = json.decodeFromString<List<Item>>(text)
            cache = items
            items
        }
    }

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
}
