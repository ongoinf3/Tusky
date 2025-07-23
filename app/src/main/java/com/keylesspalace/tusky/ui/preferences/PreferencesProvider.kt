package com.keylesspalace.tusky.ui.preferences

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

val LocalPreferences = compositionLocalOf { TuskyPreferences() }

@Composable
fun PreferencesProvider(
    viewModel: PreferencesProviderViewModel = viewModel(),
    content: @Composable () -> Unit
) {

    val preferences by viewModel.tuskyPreferences.collectAsState()

    CompositionLocalProvider(LocalPreferences provides preferences, content)
}
