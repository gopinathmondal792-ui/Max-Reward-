package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UiPreferences
import com.example.data.UserPreferencesRepository
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppPrefsViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {
  private val prefsRepository = UserPreferencesRepository(application.applicationContext)

  val prefsState: StateFlow<UiPreferences> = prefsRepository.preferencesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = UiPreferences(),
  )

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepository.saveLanguage(language) }
  }

  fun setDarkTheme(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.saveDarkTheme(enabled) }
  }

  fun setSoundHaptics(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.saveSoundHaptics(enabled) }
  }

  fun setNotifications(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.saveNotifications(enabled) }
  }
}
