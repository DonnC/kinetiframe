// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.donnclab.kinetiframe.presentation.studio.StudioViewModel
import com.donnclab.kinetiframe.studio.StudioMode
import com.donnclab.kinetiframe.studio.StudioState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce

/** How long editing must pause before an autosave. Long enough not to save mid-gesture. */
private const val AUTOSAVE_PAUSE_MS = 4_000L

/**
 * The most work an autosave can lose. A pause alone wasn't enough: state that keeps changing for
 * other reasons can postpone it indefinitely, and a force-stop skips the background save, which
 * lost a whole 84-frame session (T-052).
 */
private const val AUTOSAVE_INTERVAL_MS = 20_000L

/**
 * Saves a gallery project on its own when [enabled]: after a pause in editing, at least every
 * [AUTOSAVE_INTERVAL_MS] while there are changes, and when the app is paused or goes to the background. Saves wait while something is half done, such as a floating selection, a fill
 * preview or playback, so an autosave never commits or interrupts work in progress.
 */
@Composable
@OptIn(FlowPreview::class)
internal fun EditorAutosave(viewModel: StudioViewModel, saves: EditorSaveActions, enabled: Boolean) {
    if (!enabled) return
    LaunchedEffect(viewModel) {
        viewModel.state.debounce(AUTOSAVE_PAUSE_MS).collect { state ->
            if (state.isSettled()) saves.autosave()
        }
    }
    // autosave() skips when nothing changed, so a steady tick costs nothing while idle.
    LaunchedEffect(viewModel) {
        while (true) {
            delay(AUTOSAVE_INTERVAL_MS)
            if (viewModel.state.value.isSettled()) saves.autosave()
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (viewModel.state.value.isSettled()) saves.autosave()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (viewModel.state.value.isSettled()) saves.autosave()
    }
}

private fun StudioState.isSettled(): Boolean = !animation.isPlaying &&
    selection.selectedContent == null &&
    !fill.previewActive &&
    !constructionShape.previewActive &&
    scene.studioMode == StudioMode.RASTER_DRAWING
