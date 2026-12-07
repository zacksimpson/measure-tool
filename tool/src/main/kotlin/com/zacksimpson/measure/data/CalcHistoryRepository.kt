package com.zacksimpson.measure.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
data class CalcHistoryEntry(val result: String, val expression: String = "", val tool: String = "")

private val HISTORY_KEY = stringPreferencesKey("calc_history")
private const val MAX_HISTORY = 30

// tolerate fields from older or newer builds instead of treating them as corrupt.
private val json = Json { ignoreUnknownKeys = true }

// shared across every calculator screen, so switching tools mid-measurement still
// shows one combined recent-results log. most recent first, capped so the stored
// list stays small.
class CalcHistoryRepository(private val dataStore: DataStore<Preferences>) {

    private val serializer = ListSerializer(CalcHistoryEntry.serializer())

    val entries: Flow<List<CalcHistoryEntry>> = dataStore.data.map { prefs ->
        prefs[HISTORY_KEY]?.let(::decode) ?: emptyList()
    }

    suspend fun record(result: String, expression: String = "", tool: String = "") {
        dataStore.edit { prefs ->
            val current = prefs[HISTORY_KEY]?.let(::decode) ?: emptyList()
            // an operand that overflowed to "Error" makes the expression meaningless
            val shownExpression = if ("Error" in expression) "" else expression
            val updated = (listOf(CalcHistoryEntry(result, shownExpression, tool)) + current).take(MAX_HISTORY)
            prefs[HISTORY_KEY] = json.encodeToString(serializer, updated)
        }
    }

    // a corrupt or unreadable value just means an empty history, not a crash.
    private fun decode(raw: String): List<CalcHistoryEntry> =
        runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
}
