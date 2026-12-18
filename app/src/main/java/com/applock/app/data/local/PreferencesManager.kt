package com.applock.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "app_lock_preferences")

class PreferencesManager(private val context: Context) {

    object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTO_PROTECT_NEW_APPS = booleanPreferencesKey("auto_protect_new_apps")
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val LOCK_BEHAVIOR = stringPreferencesKey("lock_behavior")
        val PIN_LENGTH = intPreferencesKey("pin_length")
    }

    val themeMode: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.THEME_MODE] ?: "light" }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false }

    val autoProtectNewApps: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.AUTO_PROTECT_NEW_APPS] ?: false }

    val protectionEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.PROTECTION_ENABLED] ?: true }

    val lockBehavior: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.LOCK_BEHAVIOR] ?: "immediate" }

    val pinLength: Flow<Int> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.PIN_LENGTH] ?: 4 }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setAutoProtectNewApps(autoProtect: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_PROTECT_NEW_APPS] = autoProtect
        }
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROTECTION_ENABLED] = enabled
        }
    }

    suspend fun setLockBehavior(behavior: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCK_BEHAVIOR] = behavior
        }
    }

    suspend fun setPinLength(length: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PIN_LENGTH] = length
        }
    }
}
