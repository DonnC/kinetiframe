package com.donnclab.kinetiframe.presentation.project

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.donnclab.kinetiframe.presentation.common.FullScreenDialog
import com.donnclab.kinetiframe.presentation.common.LocalAppPreferences

/**
 * Hosts Home's "New Project" flow as its own full screen: [AddProjectFormState] lives here for
 * the flow's lifetime, and [showCanvasSize] opens [CanvasSizeSheet] over the form, so the form
 * stays in view while a size is picked.
 */
@Composable
fun AddProjectRoute(
    onDismiss: () -> Unit,
    onCreate: (name: String, canvas: CanvasSizeSelection, fps: Int, frames: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val orientation = LocalAppPreferences.current.orientation
    val heldLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var formState by remember {
        mutableStateOf(
            AddProjectFormState(canvasSelection = CanvasSizeSelection(defaultCanvasFor(orientation, heldLandscape))),
        )
    }
    var showCanvasSize by remember { mutableStateOf(false) }

    FullScreenDialog(onDismiss = onDismiss) {
        AddProjectScreen(
            state = formState,
            callbacks = AddProjectCallbacks(
                onStateChange = { formState = it },
                onOpenCanvasSize = { showCanvasSize = true },
                onBack = onDismiss,
                onCreate = {
                    onCreate(formState.name, formState.canvasSelection, formState.fps, formState.startFrames)
                },
            ),
            modifier = modifier,
        )
        if (showCanvasSize) {
            CanvasSizeSheet(
                selection = formState.canvasSelection,
                onChange = { formState = formState.copy(canvasSelection = it) },
                onDismiss = { showCanvasSize = false },
            )
        }
    }
}
