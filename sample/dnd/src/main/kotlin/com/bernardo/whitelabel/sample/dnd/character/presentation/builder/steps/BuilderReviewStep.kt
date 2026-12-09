package com.bernardo.whitelabel.sample.dnd.character.presentation.builder.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.layout.AppLazyColumn
import com.bernardo.whitelabel.core.ui.layout.contentMaxWidth
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderAction
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderUiState
import com.bernardo.whitelabel.sample.dnd.character.presentation.characterSheet
import com.bernardo.whitelabel.sample.dnd.character.presentation.subtitleOf
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_name_label
import org.jetbrains.compose.resources.stringResource

/** The last step: the character's name and the finished sheet. */
@Composable
internal fun ReviewStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val preview = state.preview
    AppLazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        // Room at the bottom so the end of the sheet is not hidden under the save button.
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "name") {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onAction(CharacterBuilderAction.NameChanged(it)) },
                label = { Text(stringResource(Res.string.builder_name_label)) },
                singleLine = true,
                modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp),
            )
        }
        if (preview != null) {
            item(key = "subtitle") {
                Text(
                    text = subtitleOf(preview),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            characterSheet(preview)
        }
    }
}
