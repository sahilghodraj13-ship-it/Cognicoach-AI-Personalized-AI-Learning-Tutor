package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cognicoach_prefs")

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val autoSpeakCoachResponses: Boolean = true,
    val selectedTopicId: String = "mh_10_sci_gravitation"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DARK_THEME_ENABLED = booleanPreferencesKey("dark_theme_enabled")
        val AUTO_SPEAK_COACH = booleanPreferencesKey("auto_speak_coach")
        val SELECTED_TOPIC_ID = stringPreferencesKey("selected_topic_id")
        val USER_PROVIDED_GEMINI_KEY = stringPreferencesKey("user_provided_gemini_key")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            darkThemeEnabled = prefs[Keys.DARK_THEME_ENABLED] ?: true,
            autoSpeakCoachResponses = prefs[Keys.AUTO_SPEAK_COACH] ?: true,
            selectedTopicId = prefs[Keys.SELECTED_TOPIC_ID] ?: "mh_10_sci_gravitation"
        )
    }

    val customApiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_PROVIDED_GEMINI_KEY] ?: ""
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME_ENABLED] = enabled }
    }

    suspend fun setAutoSpeakCoach(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SPEAK_COACH] = enabled }
    }

    suspend fun setSelectedTopicId(topicId: String) {
        context.dataStore.edit { it[Keys.SELECTED_TOPIC_ID] = topicId }
    }

    suspend fun setCustomApiKey(key: String) {
        context.dataStore.edit { it[Keys.USER_PROVIDED_GEMINI_KEY] = key.trim() }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
