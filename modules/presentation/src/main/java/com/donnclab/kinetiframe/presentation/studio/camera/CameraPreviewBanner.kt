// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.camera

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.donnclab.kinetiframe.designsystem.theme.Dimens
import com.donnclab.kinetiframe.presentation.R

/**
 * Says the canvas is showing the camera, where strokes do nothing, with the way back. Without it a
 * swipe after saving a camera effect drew nothing and nothing said why.
 */
@Composable
internal fun CameraPreviewBanner(onDraw: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.padding(Dimens.spaceS),
        shape = RoundedCornerShape(Dimens.radiusPill),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Row(Modifier.padding(start = Dimens.spaceM), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.camera_preview_banner), style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = onDraw) {
                Text(
                    stringResource(R.string.camera_preview_back_to_drawing),
                    color = MaterialTheme.colorScheme.inversePrimary,
                )
            }
        }
    }
}
