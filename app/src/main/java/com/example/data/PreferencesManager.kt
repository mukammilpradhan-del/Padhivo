package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "regain_preferences")

class PreferencesManager(private val context: Context) {
    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val STRICT_MODE_ENABLED = booleanPreferencesKey("strict_mode_enabled")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[THEME_MODE] ?: "gold"
    }

    val isPremium: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_PREMIUM] ?: false
    }

    val dailyGoalMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[DAILY_GOAL_MINUTES] ?: 120
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOUND_ENABLED] ?: true
    }

    val strictModeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[STRICT_MODE_ENABLED] ?: false
    }

    suspend fun setThemeMode(theme: String) {
        context.dataStore.edit { prefs -> prefs[THEME_MODE] = theme }
    }

    suspend fun setPremium(premium: Boolean) {
        context.dataStore.edit { prefs -> prefs[IS_PREMIUM] = premium }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { prefs -> prefs[DAILY_GOAL_MINUTES] = minutes }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[SOUND_ENABLED] = enabled }
    }

    suspend fun setStrictModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[STRICT_MODE_ENABLED] = enabled }
    }
}
