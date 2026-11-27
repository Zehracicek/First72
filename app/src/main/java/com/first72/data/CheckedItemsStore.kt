package com.first72.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.checkedItemsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "first72_checked_items",
)

class CheckedItemsStore(private val context: Context) {
    private fun keyFor(namespace: String) = stringSetPreferencesKey(namespace)

    fun checkedIds(namespace: String): Flow<Set<String>> =
        context.checkedItemsDataStore.data.map { prefs ->
            prefs[keyFor(namespace)].orEmpty()
        }

    suspend fun snapshot(namespace: String): Set<String> =
        checkedIds(namespace).first()

    suspend fun replaceAll(namespace: String, ids: Set<String>) {
        context.checkedItemsDataStore.edit { prefs ->
            prefs[keyFor(namespace)] = ids
        }
    }

    suspend fun setChecked(namespace: String, id: String, checked: Boolean) {
        context.checkedItemsDataStore.edit { prefs ->
            val key = keyFor(namespace)
            val current = prefs[key].orEmpty().toMutableSet()
            if (checked) {
                current.add(id)
            } else {
                current.remove(id)
            }
            prefs[key] = current
        }
    }

    companion object {
        const val NAMESPACE_CHECKLIST = "preparedness_checklist"
        const val NAMESPACE_KIT = "emergency_kit"
    }
}
