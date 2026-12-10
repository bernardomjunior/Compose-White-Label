package com.bernardo.whitelabel.sample.handbook.common.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.action_open_settings
import com.bernardo.whitelabel.sample.handbook.generated.resources.ic_settings
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Settings action button for a top bar, shown only when [onOpenSettings] is non-null. */
@Composable
internal fun SettingsActionIcon(onOpenSettings: (() -> Unit)?) {
    if (onOpenSettings == null) return
    IconButton(onClick = onOpenSettings) {
        Icon(
            painter = painterResource(Res.drawable.ic_settings),
            contentDescription = stringResource(Res.string.action_open_settings),
        )
    }
}
