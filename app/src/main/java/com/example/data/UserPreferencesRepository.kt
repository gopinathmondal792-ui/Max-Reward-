package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "max_reward_ui_prefs")

data class UiPreferences(
  val language: AppLanguage = AppLanguage.ENGLISH,
  val darkTheme: Boolean = false,
  val soundHapticsEnabled: Boolean = true,
  val notificationsEnabled: Boolean = true,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val SOUND_HAPTICS = booleanPreferencesKey("sound_haptics")
    val NOTIFICATIONS = booleanPreferencesKey("notifications")
  }

  val preferencesFlow: Flow<UiPreferences> = context.dataStore.data.map { prefs ->
    UiPreferences(
      language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
      darkTheme = prefs[Keys.DARK_THEME] ?: false,
      soundHapticsEnabled = prefs[Keys.SOUND_HAPTICS] ?: true,
      notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
    )
  }

  suspend fun saveLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  suspend fun saveDarkTheme(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
  }

  suspend fun saveSoundHaptics(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SOUND_HAPTICS] = enabled }
  }

  suspend fun saveNotifications(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
  }
}
