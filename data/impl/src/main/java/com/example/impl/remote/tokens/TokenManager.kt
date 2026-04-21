package com.example.impl.remote.tokens

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.impl.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    private val accessKey = stringPreferencesKey("access")
    private val refreshKey = stringPreferencesKey("refresh")
    private val accessDurationKey = longPreferencesKey("access_duration")
    private val refreshDurationKey = longPreferencesKey("refresh_duration")



    suspend fun saveTokens(access: String, refresh: String, accessDuration: Long, refreshDuration: Long) {
        context.dataStore.edit {
            it[accessKey] = access
            it[refreshKey] = refresh
            it[refreshDurationKey] = refreshDuration
            it[accessDurationKey] = accessDuration
        }
    }

    suspend fun getAccessWithDuration(): AccessTokenWithDuration {
        return context.dataStore.data.map {
            val token = it[accessKey]
            val tokenDuration = it[accessDurationKey]
            AccessTokenWithDuration(token,tokenDuration)
        }.first()
    }

    suspend fun getRefreshWithDuration(): RefreshTokenWithDuration {
        return context.dataStore.data.map {
            val token = it[refreshKey]
            val tokenDuration = it[refreshDurationKey]
            RefreshTokenWithDuration(token,tokenDuration)
        }.first()
    }

    suspend fun clear() {
        context.dataStore.edit {
            it.clear()
        }
    }
}