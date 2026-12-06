package com.bernardo.whitelabel.core.ui.adaptive

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark

/**
 * Identifies a top-level destination. Apps implement it, usually with an enum, so destinations are
 * typed instead of strings. [id] is the stable value that gets saved across process death, so it must
 * be unique and must not change between releases.
 */
interface AppDestinationKey {
    val id: String
}

/** One top-level place in the app. [label] is already localized by the caller. */
data class AppDestination(
    val key: AppDestinationKey,
    val label: String,
    val icon: @Composable () -> Unit,
)

/**
 * The adaptive app shell. The navigation component follows the window size: a bottom bar on
 * compact windows (phones) and a navigation rail on wider ones (tablets, desktop windows).
 * It only knows destinations, never features.
 */
@Composable
fun AppNavigationScaffold(
    destinations: List<AppDestination>,
    selectedKey: AppDestinationKey,
    onDestinationSelected: (AppDestinationKey) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            destinations.forEach { destination ->
                item(
                    selected = destination.key == selectedKey,
                    onClick = { onDestinationSelected(destination.key) },
                    icon = destination.icon,
                    label = { Text(destination.label) },
                )
            }
        },
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun AppNavigationScaffoldPreview() {
    // Local keys: Kotlin has no local enums, so these are anonymous objects. They stay inside the preview.
    val first = object : AppDestinationKey {
        override val id = "first"
    }
    val second = object : AppDestinationKey {
        override val id = "second"
    }
    MaterialExpressiveTheme {
        val destinations = listOf(
            AppDestination(key = first, label = "First", icon = { Text("1") }),
            AppDestination(key = second, label = "Second", icon = { Text("2") }),
        )
        AppNavigationScaffold(
            destinations = destinations,
            selectedKey = first,
            onDestinationSelected = {},
        ) {
            Surface { Text("Content") }
        }
    }
}
