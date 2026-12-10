package com.bernardo.whitelabel.sample.handbook.common.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_handbook_logo
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_placeholder_message
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_placeholder_title
import com.bernardo.whitelabel.sample.handbook.generated.resources.practice_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Placeholder screen for tabs whose full features arrive in upcoming phases.
 *
 * @param topBarTitle title shown in the top app bar.
 * @param title headline shown in the center of the page.
 * @param message short description of what will live in this section.
 * @param modifier applied to the root layout.
 * @param logo optional brand emblem rendered above [title].
 * @param onOpenSettings when non-null, adds a settings button to the top bar.
 */
@Composable
fun PlaceholderTabScreen(
    topBarTitle: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    logo: DrawableResource? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    AppTopBarLayout(
        title = topBarTitle,
        actions = { SettingsActionIcon(onOpenSettings) },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 12.dp, alignment = Alignment.CenterVertically),
        ) {
            if (logo != null) {
                Image(
                    painter = painterResource(logo),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.contentMaxWidth(),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.contentMaxWidth(),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PlaceholderTabScreenWithLogoPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaceholderTabScreen(
                topBarTitle = stringResource(Res.string.practice_title),
                title = stringResource(Res.string.practice_placeholder_title),
                message = stringResource(Res.string.practice_placeholder_message),
                logo = Res.drawable.ic_handbook_logo,
                onOpenSettings = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PlaceholderTabScreenTextOnlyPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaceholderTabScreen(
                topBarTitle = stringResource(Res.string.practice_title),
                title = stringResource(Res.string.practice_placeholder_title),
                message = stringResource(Res.string.practice_placeholder_message),
            )
        }
    }
}
