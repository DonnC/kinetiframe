// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import com.donnclab.kinetiframe.core.document.ProjectManifest

/**
 * Decides what a backup uploads. A project is matched to its backup by project ID, not name, so
 * renaming keeps one backup. It uploads when there's no backup yet or the project changed since,
 * and is skipped when its backup is as new. Nothing is ever deleted from the animator's storage.
 */
object BackupPlan {
    sealed interface Step {
        val project: ProjectManifest

        data class Create(override val project: ProjectManifest) : Step

        data class Update(override val project: ProjectManifest, val fileId: String) : Step

        data class Skip(override val project: ProjectManifest) : Step
    }

    fun plan(local: List<ProjectManifest>, remote: List<CloudProject>): List<Step> {
        val byProject = remote.filter { it.projectId != null }.associateBy { it.projectId }
        return local.map { project ->
            val backup = byProject[project.projectId]
            when {
                backup == null -> Step.Create(project)
                (backup.updatedAtEpochMs ?: 0L) >= project.updatedAtEpochMs -> Step.Skip(project)
                else -> Step.Update(project, backup.fileId)
            }
        }
    }

    /** The backup file's name: the project's name, safe for any file system, as a `.kframe`. */
    fun fileName(project: ProjectManifest): String =
        project.displayName.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().ifBlank { project.projectId } + ".kframe"
}
