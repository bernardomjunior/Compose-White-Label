package com.bernardo.whitelabel.sample.handbook

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.ui.adaptive.AppDestination
import com.bernardo.whitelabel.core.ui.adaptive.AppNavigationScaffold
import com.bernardo.whitelabel.core.ui.adaptive.SystemBackHandler
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.PageBackground
import com.bernardo.whitelabel.core.ui.theme.BrandTheme
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.CatalogRoute
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.OfflineBanner
import com.bernardo.whitelabel.sample.handbook.common.presentation.components.PlaceholderTabScreen
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_select_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.catalog_select_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.destination_labs
import com.bernardo.whitelabel.sample.handbook.generated.resources.destination_learn
import com.bernardo.whitelabel.sample.handbook.generated.resources.destination_practice
import com.bernardo.whitelabel.sample.handbook.generated.resources.destination_saved
import com.bernardo.whitelabel.sample.handbook.generated.resources.destination_settings
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_labs
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_learn
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_practice
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_saved
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_settings
import com.bernardo.whitelabel.sample.handbook.generated.resources.labs_placeholder_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.labs_placeholder_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.labs_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_placeholder_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_placeholder_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.saved_placeholder_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.saved_placeholder_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.saved_title
import com.bernardo.whitelabel.sample.handbook.settings.presentation.SettingsRoute
import com.bernardo.whitelabel.sample.handbook.theme.HandbookBrandConfig
import com.bernardo.whitelabel.sample.handbook.theme.HandbookFeatures
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Entry composable of Android Handbook, called by [App]. Reads the brand from Koin, applies
 * [BrandTheme], and renders the adaptive navigation shell with the enabled sections.
 *
 * Settings opens from the Learn top bar as an overlay (system back or its back button closes it),
 * and becomes its own tab only when Learn is turned off.
 */
@Composable
fun HandbookApp(modifier: Modifier = Modifier, onDarkThemeChange: (Boolean) -> Unit = {}) {
    val brand: HandbookBrandConfig = koinInject()
    val features = brand.features
    val appViewModel = koinViewModel<AppViewModel>()
    val themeMode by appViewModel.themeMode.collectAsState()
    val isOffline by appViewModel.isOffline.collectAsState()
    val darkTheme = themeMode.isDark()
    val currentOnDarkThemeChange by rememberUpdatedState(onDarkThemeChange)
    LaunchedEffect(darkTheme) { currentOnDarkThemeChange(darkTheme) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    val closeSettings = { settingsOpen = false }
    SystemBackHandler(enabled = settingsOpen, onBack = closeSettings)

    BrandTheme(brand = brand, darkTheme = darkTheme) {
        HandbookShell(
            features = features,
            isOffline = isOffline,
            modifier = modifier,
            overlay = if (settingsOpen && features.settings) {
                { SettingsRoute(onBack = closeSettings) }
            } else {
                null
            },
            onDestinationSelect = { closeSettings() },
        ) { destination ->
            HandbookDestinationContent(
                destination = destination,
                onOpenSettings = if (features.settings) {
                    { settingsOpen = true }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
private fun HandbookDestinationContent(destination: HandbookDestination, onOpenSettings: (() -> Unit)?) {
    when (destination) {
        HandbookDestination.Learn -> CatalogRoute(onOpenSettings = onOpenSettings)

        HandbookDestination.Practice -> PlaceholderTabScreen(
            topBarTitle = stringResource(Res.string.practice_title),
            title = stringResource(Res.string.practice_placeholder_title),
            message = stringResource(Res.string.practice_placeholder_message),
            onOpenSettings = onOpenSettings,
        )

        HandbookDestination.Labs -> PlaceholderTabScreen(
            topBarTitle = stringResource(Res.string.labs_title),
            title = stringResource(Res.string.labs_placeholder_title),
            message = stringResource(Res.string.labs_placeholder_message),
            onOpenSettings = onOpenSettings,
        )

        HandbookDestination.Saved -> PlaceholderTabScreen(
            topBarTitle = stringResource(Res.string.saved_title),
            title = stringResource(Res.string.saved_placeholder_title),
            message = stringResource(Res.string.saved_placeholder_message),
            onOpenSettings = onOpenSettings,
        )

        HandbookDestination.Settings -> SettingsRoute()
    }
}

/**
 * Adaptive navigation shell with the top-level destinations enabled by [features].
 *
 * @param isOffline shows the offline banner along the bottom edge while true.
 * @param overlay shown in place of the selected destination while non-null (for example settings).
 * @param onDestinationSelect called when the user picks a tab, after the shell selects it.
 */
@Composable
internal fun HandbookShell(
    features: HandbookFeatures,
    isOffline: Boolean,
    modifier: Modifier = Modifier,
    overlay: (@Composable () -> Unit)? = null,
    onDestinationSelect: (HandbookDestination) -> Unit = {},
    destinationContent: @Composable (destination: HandbookDestination) -> Unit,
) {
    val enabled = buildList {
        if (features.learn) add(HandbookDestination.Learn)
        if (features.practice) add(HandbookDestination.Practice)
        if (features.labs) add(HandbookDestination.Labs)
        if (features.saved) add(HandbookDestination.Saved)
        if (features.settings && !features.learn) add(HandbookDestination.Settings)
    }
    val destinations = enabled.map { it.toAppDestination() }
    var savedId by rememberSaveable { mutableStateOf(enabled.firstOrNull()?.id.orEmpty()) }
    val selected = enabled.firstOrNull { it.id == savedId } ?: enabled.firstOrNull()
    val stateHolder = rememberSaveableStateHolder()

    if (selected == null) return
    AppNavigationScaffold(
        destinations = destinations,
        selectedKey = selected,
        onDestinationSelect = { key ->
            enabled.firstOrNull { it.id == key.id }?.let {
                savedId = it.id
                onDestinationSelect(it)
            }
        },
        modifier = modifier.imePadding(),
    ) {
        PageBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (overlay != null) {
                        overlay()
                    } else {
                        stateHolder.SaveableStateProvider(selected.id) {
                            destinationContent(selected)
                        }
                    }
                }
                OfflineBanner(visible = isOffline)
            }
        }
    }
}

@Composable
private fun HandbookDestination.toAppDestination(): AppDestination = when (this) {
    HandbookDestination.Learn -> AppDestination(
        key = this,
        label = stringResource(Res.string.destination_learn),
        icon = { Icon(painter = painterResource(Res.drawable.ic_learn), contentDescription = null) },
    )

    HandbookDestination.Practice -> AppDestination(
        key = this,
        label = stringResource(Res.string.destination_practice),
        icon = { Icon(painter = painterResource(Res.drawable.ic_practice), contentDescription = null) },
    )

    HandbookDestination.Labs -> AppDestination(
        key = this,
        label = stringResource(Res.string.destination_labs),
        icon = { Icon(painter = painterResource(Res.drawable.ic_labs), contentDescription = null) },
    )

    HandbookDestination.Saved -> AppDestination(
        key = this,
        label = stringResource(Res.string.destination_saved),
        icon = { Icon(painter = painterResource(Res.drawable.ic_saved), contentDescription = null) },
    )

    HandbookDestination.Settings -> AppDestination(
        key = this,
        label = stringResource(Res.string.destination_settings),
        icon = { Icon(painter = painterResource(Res.drawable.ic_settings), contentDescription = null) },
    )
}

@PreviewLightDark
@Composable
private fun HandbookShellPreview() {
    PreviewTheme {
        HandbookShell(features = HandbookFeatures(), isOffline = false) {
            EmptyState(
                title = stringResource(Res.string.catalog_select_title),
                message = stringResource(Res.string.catalog_select_message),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HandbookShellOfflinePreview() {
    PreviewTheme {
        HandbookShell(features = HandbookFeatures(labs = false, saved = false), isOffline = true) {
            EmptyState(
                title = stringResource(Res.string.catalog_select_title),
                message = stringResource(Res.string.catalog_select_message),
            )
        }
    }
}
