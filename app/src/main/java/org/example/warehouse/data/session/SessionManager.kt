package org.example.warehouse.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "warehouse_session")

class SessionManager(private val context: Context) {
    private val tokenKey = stringPreferencesKey("token")
    private val userKey = stringPreferencesKey("user")

    private val json = Json { ignoreUnknownKeys = true }

    private val tokenCache = MutableStateFlow<String?>(null)

    val unauthorized = MutableStateFlow(false)

    fun markUnauthorized() { unauthorized.value = true }

    fun resetUnauthorized() { unauthorized.value = false }

    val token: String? get() = tokenCache.value

    val currentUser: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        prefs[userKey]?.let { runCatching { json.decodeFromString<UserSession>(it) }.getOrNull() }
    }

    suspend fun load(): UserSession? {
        val prefs = context.dataStore.data.first()
        tokenCache.value = prefs[tokenKey]
        return prefs[userKey]?.let { runCatching { json.decodeFromString<UserSession>(it) }.getOrNull() }
    }

    suspend fun save(token: String, user: UserSession) {
        tokenCache.value = token
        resetUnauthorized()
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[userKey] = json.encodeToString(user)
        }
    }

    suspend fun clear() {
        tokenCache.value = null
        resetUnauthorized()
        context.dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(userKey)
        }
    }
}

@kotlinx.serialization.Serializable
data class UserSession(
    val userId: Long,
    val name: String,
    val surname: String,
    val username: String,
    val role: String,
    val roleLabel: String,
    val warehouseId: Long?,
) {
    val fullName: String get() = "$name $surname".trim()
}
