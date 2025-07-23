package com.keylesspalace.tusky.ui.preferences

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keylesspalace.tusky.settings.AppTheme
import com.keylesspalace.tusky.settings.PrefKeys.APP_THEME
import com.keylesspalace.tusky.util.getNonNullString
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PreferencesProviderViewModel @Inject constructor(
    private val sharedPreferences: SharedPreferences
): ViewModel() {

    val tuskyPreferences: StateFlow<TuskyPreferences> = callbackFlow {

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            trySend(sharedPreferences.toTuskyPreferences())
        }

        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)

        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }

    }.stateIn(viewModelScope, SharingStarted.Lazily, sharedPreferences.toTuskyPreferences())

    private fun SharedPreferences.toTuskyPreferences(): TuskyPreferences {

        val tuskyTheme = this.getNonNullString(APP_THEME, AppTheme.DEFAULT.value)

        return TuskyPreferences(
            theme = AppTheme.of(tuskyTheme)
        )
    }

}
