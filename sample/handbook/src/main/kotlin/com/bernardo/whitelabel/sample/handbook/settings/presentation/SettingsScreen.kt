package com.bernardo.whitelabel.sample.handbook.settings.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.layout.AppScrollColumn
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.BackNavigationIcon
import com.bernardo.whitelabel.sample.handbook.common.presentation.heading
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_handbook_logo
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_about
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_about_tagline
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_appearance
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_changed
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_dark
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_dark_description
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_light
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_light_description
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_system
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_theme_system_description
import com.bernardo.whitelabel.sample.handbook.generated.resources.settings_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The settings screen. Stateless apart from the snackbar: state in, actions out. Choosing a theme
 * shows a snackbar that confirms the change.
 *
 * @param onBack shown as a back button when non-null.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    AppTopBarLayout(
        title = stringResource(Res.string.settings_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AppScrollColumn(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(Res.string.settings_appearance),
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.heading(),
                        )
                        Text(
                            text = stringResource(Res.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        ThemeModeChoice(
                            selected = state.themeMode,
                            onSelect = { mode ->
                                onAction(SettingsAction.ThemeModeSelected(mode))
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        getString(Res.string.settings_theme_changed, getString(mode.labelRes())),
                                    )
                                }
                            },
                        )
                    }
                    AboutSection(appName = state.appName)
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            )
        }
    }
}

@Composable
private fun AboutSection(appName: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.settings_about),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.heading(),
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_handbook_logo),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = appName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(Res.string.settings_about_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeChoice(selected: ThemeMode, onSelect: (ThemeMode) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ThemeMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { if (!isSelected) onSelect(mode) },
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                RadioButton(selected = isSelected, onClick = null)
                Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(text = stringResource(mode.labelRes()), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(mode.descriptionRes()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun ThemeMode.labelRes(): StringResource = when (this) {
    ThemeMode.System -> Res.string.settings_theme_system
    ThemeMode.Light -> Res.string.settings_theme_light
    ThemeMode.Dark -> Res.string.settings_theme_dark
}

private fun ThemeMode.descriptionRes(): StringResource = when (this) {
    ThemeMode.System -> Res.string.settings_theme_system_description
    ThemeMode.Light -> Res.string.settings_theme_light_description
    ThemeMode.Dark -> Res.string.settings_theme_dark_description
}

@PreviewLightDark
@Composable
private fun SettingsScreenSystemPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SettingsScreen(state = SettingsUiState(appName = "Android Handbook"), onAction = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenDarkPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SettingsScreen(
                state = SettingsUiState(appName = "Android Handbook", themeMode = ThemeMode.Dark),
                onAction = {},
                onBack = {},
            )
        }
    }
}
