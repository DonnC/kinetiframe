// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import android.content.Context
import com.donnclab.kinetiframe.data.project.ProjectRepository
import com.donnclab.kinetiframe.project.domain.ProjectTransfers
import java.io.File

/** The play edition backs projects up to the animator's own Google Drive. */
fun createCloudBackup(
    context: Context,
    projects: ProjectRepository,
    transfers: ProjectTransfers,
    filesDir: File,
): CloudBackup = DriveBackup(
    context.applicationContext,
    projects,
    transfers,
    File(filesDir, "drive-backup.json"),
    File(context.cacheDir, "drive"),
)
