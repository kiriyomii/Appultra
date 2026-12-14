 package com.linkforwarder.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.historyStore by preferencesDataStore(name = "history")

enum class SendStatus(val label: String) {
    PENDING("Pendiente"),
    SENT("Enviado"),
    FAILED("Falló"),
    IGNORED("Ignorado")
}

data class HistoryEntry(
    val id: String,
    val time: Long,
    val network: String,
    val message: String,   // mensaje final (nunca el link crudo)
    val status: SendStatus,
    val detail: String
)

class HistoryRepository(context: Context) {

    private val store = context.applicationContext.historyStore
    private val key = stringPreferencesKey("entries")

    companion object {
        const val MAX_ENTRIES = 200
    }

    val flow: Flow<List<HistoryEntry>> = store.data.map { decode(it[key]) }

    /** Agrega una entrada al inicio (rotativo, máx. 200) y devuelve su id. */
    suspend fun add(network: String, message: String, status: SendStatus, detail: String = ""): String {
        val entry = HistoryEntry(UUID.randomUUID().toString(), System.currentTimeMillis(), network, message, status, detail)
        store.edit { p ->
            val list = listOf(entry) + decode(p[key])
            p[key] = encode(list.take(MAX_ENTRIES))
        }
        return entry.id
    }

    suspend fun update(id: String, status: SendStatus, detail: String = "") {
        store.edit { p ->
            val list = decode(p[key]).map { if (it.id == id) it.copy(status = status, detail = detail) else it }
            p[key] = encode(list)
        }
    }

    suspend fun clear() {
        store.edit { it.remove(key) }
    }

    private fun encode(list: List<HistoryEntry>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("time", it.time)
                    .put("network", it.network)
                    .put("message", it.message)
                    .put("status", it.status.name)
                    .put("detail", it.detail)
            )
        }
        return arr.toString()
    }

    private fun decode(json: String?): List<HistoryEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                HistoryEntry(
                    id = o.getString("id"),
                    time = o.getLong("time"),
                    network = o.optString("network"),
                    message = o.optString("message"),
                    status = runCatching { SendStatus.valueOf(o.getString("status")) }.getOrDefault(SendStatus.IGNORED),
                    detail = o.optString("detail")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
