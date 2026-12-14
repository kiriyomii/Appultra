 package com.linkforwarder.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.linkforwarder.domain.Network
import com.linkforwarder.domain.WhatsApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "settings")

data class AppSettings(
    val enabled: Boolean = false,
    val groupName: String = "",
    val waPackage: String = WhatsApp.PKG,
    val networks: Set<Network> = Network.values().toSet(),
    val customText: String = ""
)

class SettingsRepository(context: Context) {

    private val store = context.applicationContext.settingsStore

    private object K {
        val ENABLED = booleanPreferencesKey("enabled")
        val GROUP = stringPreferencesKey("group_name")
        val PACKAGE = stringPreferencesKey("wa_package")
        val CUSTOM = stringPreferencesKey("custom_text")
        val HASHES = stringPreferencesKey("recent_hashes")
        fun network(n: Network) = booleanPreferencesKey("net_${n.name}")
    }

    val flow: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            enabled = p[K.ENABLED] ?: false,
            groupName = p[K.GROUP] ?: "",
            waPackage = p[K.PACKAGE] ?: WhatsApp.PKG,
            networks = Network.values().filter { p[K.network(it)] ?: true }.toSet(),
            customText = p[K.CUSTOM] ?: ""
        )
    }

    suspend fun setEnabled(v: Boolean) { store.edit { it[K.ENABLED] = v } }
    suspend fun setGroupName(v: String) { store.edit { it[K.GROUP] = v } }
    suspend fun setPackage(v: String) { store.edit { it[K.PACKAGE] = v } }
    suspend fun setCustomText(v: String) { store.edit { it[K.CUSTOM] = v } }
    suspend fun setNetwork(n: Network, on: Boolean) { store.edit { it[K.network(n)] = on } }

    /**
     * Anti-duplicado. Devuelve true si el hash es NUEVO (y lo registra);
     * false si ya se envió dentro de la ventana [windowMs].
     * Persistido en DataStore como líneas "hash|timestamp".
     */
    suspend fun registerIfNew(hash: String, now: Long, windowMs: Long): Boolean {
        var isNew = true
        store.edit { p ->
            val kept = (p[K.HASHES] ?: "")
                .lines()
                .mapNotNull { parseEntry(it) }
                .filter { now - it.second < windowMs }
                .toMutableList()
            if (kept.any { it.first == hash }) {
                isNew = false
            } else {
                kept.add(hash to now)
            }
            p[K.HASHES] = kept.takeLast(100).joinToString("\n") { "${it.first}|${it.second}" }
        }
        return isNew
    }

    private fun parseEntry(line: String): Pair<String, Long>? {
        val parts = line.split('|')
        if (parts.size != 2) return null
        val ts = parts[1].toLongOrNull() ?: return null
        return parts[0] to ts
    }
}
