package com.bernardo.whitelabel.sample.handbook.catalog.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.sample.handbook.catalog.domain.DifficultyLevel
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.generated.resources.difficulty_advanced
import com.bernardo.whitelabel.sample.handbook.generated.resources.difficulty_beginner
import com.bernardo.whitelabel.sample.handbook.generated.resources.difficulty_intermediate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Localized display label for a [DifficultyLevel]. */
@Composable
internal fun DifficultyLevel.label(): String = stringResource(labelRes())

internal fun DifficultyLevel.labelRes(): StringResource = when (this) {
    DifficultyLevel.BEGINNER -> Res.string.difficulty_beginner
    DifficultyLevel.INTERMEDIATE -> Res.string.difficulty_intermediate
    DifficultyLevel.ADVANCED -> Res.string.difficulty_advanced
}

/** Compact tinted badge showing a lesson's [difficulty] using Material theme tokens. */
@Composable
internal fun DifficultyBadge(difficulty: DifficultyLevel, modifier: Modifier = Modifier) {
    val colors = difficulty.badgeColors()
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = colors.container,
        contentColor = colors.content,
    ) {
        Text(
            text = difficulty.label(),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

private data class BadgeColors(val container: Color, val content: Color)

@Composable
private fun DifficultyLevel.badgeColors(): BadgeColors = when (this) {
    DifficultyLevel.BEGINNER -> BadgeColors(
        container = MaterialTheme.colorScheme.primaryContainer,
        content = MaterialTheme.colorScheme.onPrimaryContainer,
    )

    DifficultyLevel.INTERMEDIATE -> BadgeColors(
        container = MaterialTheme.colorScheme.secondaryContainer,
        content = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    DifficultyLevel.ADVANCED -> BadgeColors(
        container = MaterialTheme.colorScheme.tertiaryContainer,
        content = MaterialTheme.colorScheme.onTertiaryContainer,
    )
}
