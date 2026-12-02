// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.project

import com.donnclab.kinetiframe.core.document.StageDimensions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** R3-33: Custom starts from the size already picked, so its fields and label agree. */
class CanvasSizeSelectionTest {
    @Test fun `switching to Custom keeps the size already chosen`() {
        val custom = CanvasSizeSelection(preset = CanvasPresets.TikTok).choose(CanvasPresets.Custom)
        assertEquals(CanvasPresets.TikTok.dimensions, custom.dimensions)
    }

    @Test fun `picking Custom again keeps the typed size`() {
        val typed = CanvasSizeSelection(preset = CanvasPresets.Custom, customDimensions = StageDimensions(800, 600))
        assertEquals(StageDimensions(800, 600), typed.choose(CanvasPresets.Custom).dimensions)
    }

    @Test fun `a named size is its own size`() {
        val youtube = CanvasSizeSelection().choose(CanvasPresets.YouTube)
        assertEquals(CanvasPresets.YouTube.dimensions, youtube.dimensions)
    }

    @Test fun `a new project's canvas follows the orientation setting, then how the device is held`() {
        val device = com.donnclab.kinetiframe.preferences.model.StudioOrientation.DEVICE
        val landscape = com.donnclab.kinetiframe.preferences.model.StudioOrientation.LANDSCAPE
        val portrait = com.donnclab.kinetiframe.preferences.model.StudioOrientation.PORTRAIT
        assertEquals(CanvasPresets.YouTube, defaultCanvasFor(device, heldLandscape = true))
        assertEquals(CanvasPresets.TikTok, defaultCanvasFor(device, heldLandscape = false))
        assertEquals(CanvasPresets.YouTube, defaultCanvasFor(landscape, heldLandscape = false))
        assertEquals(CanvasPresets.TikTok, defaultCanvasFor(portrait, heldLandscape = true))
    }
}

class AddProjectLengthTest {
    @Test
    fun `a typed length becomes frames at the chosen rate, within limits`() {
        assertEquals(1, AddProjectFormState().startFrames)
        assertEquals(72, AddProjectFormState(fps = 12, length = "6").startFrames)
        assertEquals(1, AddProjectFormState(length = "0").startFrames)
        assertEquals(1000, AddProjectFormState(fps = 24, length = "999").startFrames)
    }
}
