package com.northfield.lugtone.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.lugToneDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lug_tone_prefs",
)

data class UserPreferences(
    val proPreviewEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val hapticLockEnabled: Boolean = true,
    val a4ReferenceHz: Double = 440.0,
    val activeKitId: String = "kit_studio_maple",
    val activeShellId: String = "shell_snare_14",
)

class LugTonePreferencesRepository(private val context: Context) {

    private object Keys {
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val HAPTIC_LOCK = booleanPreferencesKey("haptic_lock_enabled")
        val A4_REFERENCE = doublePreferencesKey("a4_reference_hz")
        val ACTIVE_KIT_ID = stringPreferencesKey("active_kit_id")
        val ACTIVE_SHELL_ID = stringPreferencesKey("active_shell_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.lugToneDataStore.data.map { prefs ->
        UserPreferences(
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            hapticLockEnabled = prefs[Keys.HAPTIC_LOCK] ?: true,
            a4ReferenceHz = prefs[Keys.A4_REFERENCE] ?: 440.0,
            activeKitId = prefs[Keys.ACTIVE_KIT_ID] ?: "kit_studio_maple",
            activeShellId = prefs[Keys.ACTIVE_SHELL_ID] ?: "shell_snare_14",
        )
    }

    suspend fun snapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.lugToneDataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.lugToneDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setHapticLockEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.lugToneDataStore.edit { it[Keys.HAPTIC_LOCK] = enabled }
        }
    }

    suspend fun setA4ReferenceHz(hz: Double) {
        withContext(Dispatchers.IO) {
            context.lugToneDataStore.edit { it[Keys.A4_REFERENCE] = hz.coerceIn(430.0, 450.0) }
        }
    }

    suspend fun setActiveSelection(kitId: String, shellId: String) {
        withContext(Dispatchers.IO) {
            context.lugToneDataStore.edit {
                it[Keys.ACTIVE_KIT_ID] = kitId
                it[Keys.ACTIVE_SHELL_ID] = shellId
            }
        }
    }
}
