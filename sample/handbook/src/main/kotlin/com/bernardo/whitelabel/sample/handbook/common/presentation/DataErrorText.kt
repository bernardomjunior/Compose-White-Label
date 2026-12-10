package com.bernardo.whitelabel.sample.handbook.common.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.error_network
import com.bernardo.whitelabel.sample.handbook.generated.resources.error_not_found
import com.bernardo.whitelabel.sample.handbook.generated.resources.error_unexpected
import org.jetbrains.compose.resources.stringResource

/** The localized message shown for a [DataError]. */
@Composable
internal fun DataError.message(): String = stringResource(
    when (this) {
        DataError.Network -> Res.string.error_network
        DataError.NotFound -> Res.string.error_not_found
        DataError.Unexpected -> Res.string.error_unexpected
    },
)
