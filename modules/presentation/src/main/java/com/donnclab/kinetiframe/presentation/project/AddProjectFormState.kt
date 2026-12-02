package com.donnclab.kinetiframe.presentation.project

/** Everything New Project's form screen collects, bundled into one value so
 *  [AddProjectScreen] and its host never need more than one parameter to read or update it.
 *  Export format isn't part of this form because
 *  [com.donnclab.kinetiframe.export.data.ProjectExporter] only produces MP4. */
data class AddProjectFormState(
    val name: String = "",
    val canvasSelection: CanvasSizeSelection = CanvasSizeSelection(),
    val fps: Int = 12,
    /** Optional length in seconds, as typed; empty starts with one frame and grows as you add. */
    val length: String = "",
) {
    /** Frames to start with: the length at the frame rate, within the 1000-frame limit. */
    val startFrames: Int
        get() = length.toIntOrNull()?.let { (it * fps).coerceIn(1, MAX_PROJECT_FRAMES) } ?: 1
}

private const val MAX_PROJECT_FRAMES = 1000

/** Callbacks [AddProjectScreen] needs, bundled so the composable itself takes state + one
 *  callbacks value rather than four separate lambda parameters. */
data class AddProjectCallbacks(
    val onStateChange: (AddProjectFormState) -> Unit,
    val onOpenCanvasSize: () -> Unit,
    val onBack: () -> Unit,
    val onCreate: () -> Unit,
)
