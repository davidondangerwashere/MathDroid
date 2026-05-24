package com.mathdroid.app.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathdroid.app.data.preferences.AppPreferences
import com.mathdroid.app.data.preferences.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val prefs: AppPreferences) : ViewModel() {
    val settings: StateFlow<AppSettings> = prefs.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings()
    )

    fun setDarkTheme(enabled: Boolean) = launch { prefs.setDarkTheme(enabled) }
    fun setAngleMode(mode: String) = launch { prefs.setAngleMode(mode) }
    fun setPrecision(precision: Int) = launch { prefs.setPrecision(precision) }
    fun setHaptic(enabled: Boolean) = launch { prefs.setHaptic(enabled) }
    fun setSaveHistory(enabled: Boolean) = launch { prefs.setSaveHistory(enabled) }
    fun setFontSize(size: String) = launch { prefs.setFontSize(size) }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) { block() }
    }
}
