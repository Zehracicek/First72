package com.first72.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.checkInDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "first72_check_in",
)

class CheckInStore(private val context: Context) {
    val lastCheckInEpochMs: Flow<Long?> =
        context.checkInDataStore.data.map { prefs ->
            prefs[KEY_LAST_CHECK_IN]
        }

    suspend fun recordCheckIn(nowMs: Long = System.currentTimeMillis()) {
        context.checkInDataStore.edit { prefs ->
            prefs[KEY_LAST_CHECK_IN] = nowMs
        }
    }

    companion object {
        private val KEY_LAST_CHECK_IN = longPreferencesKey("last_check_in_epoch_ms")
    }
}
