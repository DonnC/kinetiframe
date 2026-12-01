// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.workspace

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.Lucide
import com.donnclab.kinetiframe.designsystem.theme.Dimens
import com.donnclab.kinetiframe.designsystem.theme.EditorTokens
import com.donnclab.kinetiframe.presentation.R
import kotlin.math.roundToInt

/**
 * Stands in for the hidden tools panel: a small eye over the canvas that brings the panel back.
 * It can be dragged out of the way of the drawing, and stays inside the canvas area.
 */
@Composable
internal fun WorkspaceToolsHandle(position: MutableState<Offset>, onShow: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().padding(Dimens.spaceS)) {
        val density = LocalDensity.current
        val maxX = with(density) { (maxWidth - Dimens.touchTarget).toPx() }.coerceAtLeast(0f)
        val maxY = with(density) { (maxHeight - Dimens.touchTarget).toPx() }.coerceAtLeast(0f)
        val clamped = Offset(position.value.x.coerceIn(0f, maxX), position.value.y.coerceIn(0f, maxY))
        Surface(
            onClick = onShow,
            modifier = Modifier
                .offset { IntOffset(clamped.x.roundToInt(), clamped.y.roundToInt()) }
                .size(Dimens.touchTarget)
                .pointerInput(maxX, maxY) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        val next = position.value + drag
                        position.value = Offset(next.x.coerceIn(0f, maxX), next.y.coerceIn(0f, maxY))
                    }
                },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = Dimens.elevationRaised,
            shadowElevation = Dimens.elevationRaised,
        ) {
            Icon(
                Lucide.Eye,
                stringResource(R.string.workspace_tools_show),
                Modifier.padding(Dimens.spaceM).size(Dimens.iconM),
                tint = EditorTokens.dark,
            )
        }
    }
}
