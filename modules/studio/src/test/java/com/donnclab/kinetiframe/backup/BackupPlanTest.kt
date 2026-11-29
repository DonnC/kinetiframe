// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import com.donnclab.kinetiframe.core.document.ProjectManifest
import com.donnclab.kinetiframe.core.document.StageDimensions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BackupPlanTest {
    private fun project(id: String, updated: Long, name: String = id) = ProjectManifest(
        projectId = id,
        displayName = name,
        stage = StageDimensions.LandscapeHd,
        fps = 12,
        createdAtEpochMs = 0,
        updatedAtEpochMs = updated,
    )

    private fun backup(id: String?, updated: Long?, fileId: String = "file-$id") =
        CloudProject(fileId, "$id.kframe", id, updated, 10)

    @Test fun `new projects are created, changed ones updated and unchanged ones skipped`() {
        val steps = BackupPlan.plan(
            listOf(project("new", 5), project("changed", 20), project("same", 10)),
            listOf(backup("changed", 10), backup("same", 10), backup(null, null, "stranger")),
        )
        assertEquals(BackupPlan.Step.Create(project("new", 5)), steps[0])
        assertEquals(BackupPlan.Step.Update(project("changed", 20), "file-changed"), steps[1])
        assertEquals(BackupPlan.Step.Skip(project("same", 10)), steps[2])
    }

    @Test fun `a renamed project keeps its backup, matched by ID`() {
        val steps = BackupPlan.plan(listOf(project("p", 30, "New name")), listOf(backup("p", 10)))
        assertEquals(BackupPlan.Step.Update(project("p", 30, "New name"), "file-p"), steps.single())
    }

    @Test fun `file names are safe on any file system`() {
        assertEquals("Tavi_ take 2_.kframe", BackupPlan.fileName(project("p", 0, "Tavi: take 2?")))
        assertEquals("p.kframe", BackupPlan.fileName(project("p", 0, "  ")))
    }
}
