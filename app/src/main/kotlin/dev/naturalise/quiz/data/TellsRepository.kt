package dev.naturalise.quiz.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class TellsRepository(private val appContext: Context) {

    @Volatile private var cache: List<Tell>? = null

    suspend fun loadAll(): List<Tell> {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val text = appContext.assets.open("tells.json").bufferedReader().use { it.readText() }
            val tells = json.decodeFromString<List<Tell>>(text)
            cache = tells
            tells
        }
    }

    suspend fun byId(id: String?): Tell? {
        if (id == null) return null
        return loadAll().firstOrNull { it.id == id }
    }

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
}
