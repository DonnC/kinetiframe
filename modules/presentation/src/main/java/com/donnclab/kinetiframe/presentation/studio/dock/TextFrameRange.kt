// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.dock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.donnclab.kinetiframe.core.document.TextNode
import com.donnclab.kinetiframe.designsystem.theme.Dimens
import com.donnclab.kinetiframe.designsystem.theme.EditorTokens
import com.donnclab.kinetiframe.presentation.R
import com.donnclab.kinetiframe.studio.StudioIntent

/**
 * When the selected text is on screen. The frame under the playhead becomes its first or last
 * frame with one tap, the way a title is timed: go to the frame, then Starts here or Ends here.
 * Frames read from 1, as on the timeline.
 */
@Composable
internal fun TextFrameRange(node: TextNode, currentFrame: Int, onIntent: (StudioIntent) -> Unit) {
    fun update(changed: TextNode) = onIntent(StudioIntent.Text.UpdateTextNode(changed))
    val first = node.firstFrame + 1
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
        Text(
            node.lastFrame?.let { stringResource(R.string.text_frames_range, first, it + 1) }
                ?: stringResource(R.string.text_frames_to_end, first),
            style = MaterialTheme.typography.labelMedium,
            color = EditorTokens.muted,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
            OutlinedButton(
                onClick = {
                    // A start after the end moves the end along, so the text never vanishes.
                    val end = node.lastFrame?.coerceAtLeast(currentFrame)
                    update(node.copy(firstFrame = currentFrame, lastFrame = end))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = Dimens.spaceXs),
            ) {
                Text(
                    stringResource(R.string.text_starts_here),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = {
                    update(node.copy(firstFrame = minOf(node.firstFrame, currentFrame), lastFrame = currentFrame))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = Dimens.spaceXs),
            ) {
                Text(
                    stringResource(R.string.text_ends_here),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
        if (node.lastFrame != null) {
            TextButton(onClick = { update(node.copy(lastFrame = null)) }) {
                Text(stringResource(R.string.text_to_the_end))
            }
        }
    }
}
