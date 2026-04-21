package com.example.impl.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.impl.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class DeviceIdProvider @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    private val DEVICE_ID = stringPreferencesKey("device_id")

    suspend fun getDeviceId(): String {
        val prefs = context.dataStore.data.first()

        val existing = prefs[DEVICE_ID]
        if (existing != null) return existing

        val newId = UUID.randomUUID().toString()

        context.dataStore.edit {
            it[DEVICE_ID] = newId
        }

        return newId
    }
}