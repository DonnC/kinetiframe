// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import android.content.Context
import com.donnclab.kinetiframe.data.project.ProjectRepository
import com.donnclab.kinetiframe.project.domain.ProjectTransfers
import java.io.File

/** The open-source edition stays offline: no cloud backup, so its options never show. */
@Suppress("UNUSED_PARAMETER")
fun createCloudBackup(
    context: Context,
    projects: ProjectRepository,
    transfers: ProjectTransfers,
    filesDir: File,
): CloudBackup = NoCloudBackup
