package com.example.a141kasirku.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.a141kasirku.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/** Menyimpan access token, refresh token, dan data user yang sedang login (DataStore). */
class TokenStore(private val context: Context) {
    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val NAME = stringPreferencesKey("user_name")
        val USERNAME = stringPreferencesKey("user_username")
        val ROLE = stringPreferencesKey("user_role")
    }


    val accessToken: Flow<String?> = context.sessionDataStore.data.map { it[Keys.ACCESS] }
    val refreshToken: Flow<String?> = context.sessionDataStore.data.map { it[Keys.REFRESH] }

    /** null = belum login / sesi berakhir */
    val user: Flow<User?> = context.sessionDataStore.data.map { p: Preferences ->
        val id = p[Keys.USER_ID]
        if (p[Keys.ACCESS] == null || id == null) null
        else User(id, p[Keys.NAME].orEmpty(), p[Keys.USERNAME].orEmpty(), p[Keys.ROLE] ?: "kasir")
    }


    suspend fun saveSession(access: String, refresh: String, user: User) {
        context.sessionDataStore.edit {
            it[Keys.ACCESS] = access
            it[Keys.REFRESH] = refresh
            it[Keys.USER_ID] = user.id
            it[Keys.NAME] = user.name
            it[Keys.USERNAME] = user.username
            it[Keys.ROLE] = user.role
        }
    }


    suspend fun saveTokens(access: String, refresh: String) {
        context.sessionDataStore.edit {
            it[Keys.ACCESS] = access
            it[Keys.REFRESH] = refresh
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
