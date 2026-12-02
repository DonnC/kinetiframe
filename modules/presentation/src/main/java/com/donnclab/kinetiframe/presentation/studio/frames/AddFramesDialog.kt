// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.frames

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.donnclab.kinetiframe.designsystem.theme.Dimens
import com.donnclab.kinetiframe.presentation.R

/**
 * Lays a film out to length in one step: a count of blank frames to add after the last, shown in
 * seconds too, up to the 1000-frame limit. Copying and pasting frames to reach 72 took 20 taps.
 */
@Composable
internal fun AddFramesDialog(totalFrames: Int, fps: Int, onAdd: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val room = MAX_FRAMES - totalFrames
    val count = text.toIntOrNull()?.takeIf { it in 1..room }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.frames_add_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { value -> text = value.filter(Char::isDigit).take(DIGITS) },
                    label = { Text(stringResource(R.string.frames_add_count)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = text.isNotEmpty() && count == null,
                )
                val after = totalFrames + (count ?: 0)
                Text(
                    if (text.isNotEmpty() && count == null) {
                        stringResource(R.string.frames_add_limit, room)
                    } else {
                        stringResource(R.string.frames_add_result, after, after.toFloat() / fps.coerceAtLeast(1))
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { count?.let(onAdd) }, enabled = count != null) {
                Text(stringResource(R.string.frames_add_confirm))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private const val MAX_FRAMES = 1000
private const val DIGITS = 4
