// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.studio.editor

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import com.donnclab.kinetiframe.core.document.ProjectDocument
import com.donnclab.kinetiframe.core.document.StageDimensions
import com.donnclab.kinetiframe.library.model.PackTrayItem
import com.donnclab.kinetiframe.studio.CanvasState
import com.donnclab.kinetiframe.studio.StudioIntent
import com.donnclab.kinetiframe.studio.StudioState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** T-002: tapping a pack drawing places it in the middle of what the canvas shows. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class PackTrayPlaceTest {
    private val item = PackTrayItem("a.png", "A", Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888))
    private val stage = StageDimensions(1920, 1080)

    private fun state(scale: Float, dx: Float, dy: Float) = StudioState(
        project = ProjectDocument(stage = stage),
        canvas = CanvasState(matrixValues = floatArrayOf(scale, 0f, dx, 0f, scale, dy, 0f, 0f, 1f)),
    )

    private fun placed(tray: PackTrayState, state: StudioState): Pair<Float?, Float?> {
        val stamp = tray.place(item, state) as StudioIntent.Selection.StampBitmap
        return stamp.centerX to stamp.centerY
    }

    @Test fun `a tap lands in the middle of the visible canvas`() {
        val tray = PackTrayState().apply { canvasRootSize = Size(1000f, 600f) }
        // Zoomed 2x and panned so the view's centre (500, 300) shows stage point (400, 250).
        assertEquals(Pair<Float?, Float?>(400f, 250f), placed(tray, state(2f, -300f, -200f)))
    }

    @Test fun `a view panned off the stage places at the stage's centre`() {
        val tray = PackTrayState().apply { canvasRootSize = Size(1000f, 600f) }
        assertEquals(Pair<Float?, Float?>(960f, 540f), placed(tray, state(1f, 5000f, 5000f)))
    }

    @Test fun `before the canvas is measured it places at the stage's centre`() {
        assertEquals(Pair<Float?, Float?>(960f, 540f), placed(PackTrayState(), state(1f, 0f, 0f)))
    }
}
