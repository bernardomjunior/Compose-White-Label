package com.bernardo.whitelabel.sample.handbook.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel

/**
 * Entry point of the settings feature: connects [SettingsViewModel] to [SettingsScreen].
 *
 * @param onBack shown as a back button when non-null.
 */
@Composable
fun SettingsRoute(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val state by viewModel.state.collectAsState()
    SettingsScreen(state = state, onAction = viewModel::onAction, modifier = modifier, onBack = onBack)
}
