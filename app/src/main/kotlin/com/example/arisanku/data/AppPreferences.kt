package com.example.arisanku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("arisan_prefs")

class AppPreferences(private val ctx: Context) {
    private val KEY = booleanPreferencesKey("is_admin")
    val isAdmin: Flow<Boolean> = ctx.dataStore.data.map { it[KEY] ?: false }
    suspend fun setAdmin(v: Boolean) = ctx.dataStore.edit { it[KEY] = v }
}
