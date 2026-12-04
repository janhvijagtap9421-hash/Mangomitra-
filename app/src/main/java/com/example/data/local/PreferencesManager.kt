package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mangoPrefs: DataStore<Preferences> by preferencesDataStore(name = "mangomitra_prefs")

class PreferencesManager(private val context: Context) {
    private val keyLanguageSelected = booleanPreferencesKey("language_selected")
    private val keyLanguageCode = stringPreferencesKey("language_code")
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keySelectedTaluka = stringPreferencesKey("selected_taluka")
    private val keyCachedWeatherJson = stringPreferencesKey("cached_weather_json")
    private val keyActiveUserId = stringPreferencesKey("active_user_id")

    val languageFlow: Flow<AppLanguage> = context.mangoPrefs.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguageCode])
    }

    val languageSelectedFlow: Flow<Boolean> = context.mangoPrefs.data.map { prefs ->
        prefs[keyLanguageSelected] ?: false
    }

    val onboardingDoneFlow: Flow<Boolean> = context.mangoPrefs.data.map { prefs ->
        prefs[keyOnboardingDone] ?: false
    }

    val selectedTalukaFlow: Flow<String> = context.mangoPrefs.data.map { prefs ->
        prefs[keySelectedTaluka] ?: "Nashik"
    }

    val cachedWeatherJsonFlow: Flow<String?> = context.mangoPrefs.data.map { prefs ->
        prefs[keyCachedWeatherJson]
    }

    val activeUserIdFlow: Flow<String?> = context.mangoPrefs.data.map { prefs ->
        prefs[keyActiveUserId]?.takeIf { it.isNotBlank() }
    }

    suspend fun setLanguage(language: AppLanguage, markSelected: Boolean = true) {
        context.mangoPrefs.edit { prefs ->
            prefs[keyLanguageCode] = language.code
            if (markSelected) prefs[keyLanguageSelected] = true
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.mangoPrefs.edit { prefs ->
            prefs[keyOnboardingDone] = done
        }
    }

    suspend fun setSelectedTaluka(talukaNameEn: String) {
        context.mangoPrefs.edit { prefs ->
            prefs[keySelectedTaluka] = talukaNameEn
        }
    }

    suspend fun saveCachedWeatherJson(json: String) {
        context.mangoPrefs.edit { prefs ->
            prefs[keyCachedWeatherJson] = json
        }
    }

    suspend fun setActiveUserId(userId: String?) {
        context.mangoPrefs.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(keyActiveUserId)
            } else {
                prefs[keyActiveUserId] = userId
            }
        }
    }
}
