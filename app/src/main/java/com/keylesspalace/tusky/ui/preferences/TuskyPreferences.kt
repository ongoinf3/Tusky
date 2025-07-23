package com.keylesspalace.tusky.ui.preferences

import androidx.compose.runtime.Immutable
import com.keylesspalace.tusky.settings.AppTheme

@Immutable
data class TuskyPreferences(
    val theme: AppTheme = AppTheme.DEFAULT
)
