// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import android.content.Intent
import android.content.IntentSender

/**
 * Backing projects up to storage the animator owns, such as their Google Drive. The play edition
 * provides one; the open-source edition has none ([NoCloudBackup]) and shows no backup options.
 * Projects travel as ordinary `.kframe` archives, so a backup is something people can see,
 * download and open anywhere. Call the suspending functions from a background dispatcher.
 */
interface CloudBackup {
    /** False in an edition without cloud backup, which then hides every backup option. */
    val available: Boolean

    /** Whether the animator has connected their storage on this device. */
    fun isConnected(): Boolean

    /** When the last backup finished, or null if there hasn't been one. */
    fun lastBackupEpochMs(): Long?

    /** Asks for access. The screen launches [ConnectStep.NeedsConsent] and passes its result to [finishConnect]. */
    suspend fun connect(): ConnectStep

    /** Completes [connect] with what the consent screen returned. */
    suspend fun finishConnect(result: Intent?): ConnectStep

    /** Forgets the connection on this device. Backups already made stay in the animator's storage. */
    fun disconnect()

    /** Uploads every project that changed since it was last backed up. */
    suspend fun backUp(onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }): BackupSummary

    /** The projects in the animator's backup, newest first. */
    suspend fun backups(): List<CloudProject>

    /** Imports [backup] as a project on this device; returns its project ID. */
    suspend fun restore(backup: CloudProject): Result<String>
}

/** Where connecting stands. */
sealed interface ConnectStep {
    data object Connected : ConnectStep

    /** Access needs the animator's consent on a screen the caller launches. */
    data class NeedsConsent(val intent: IntentSender) : ConnectStep

    data class Failed(val reason: Throwable) : ConnectStep
}

/** What a backup did: projects sent, projects already up to date, and names that failed. */
data class BackupSummary(val uploaded: Int, val unchanged: Int, val failed: List<String>)

/**
 * One backed-up project. [projectId] and [updatedAtEpochMs] are what it was when uploaded;
 * [onDevice] means a project with that ID is already here, so restoring it would clash.
 */
data class CloudProject(
    val fileId: String,
    val name: String,
    val projectId: String?,
    val updatedAtEpochMs: Long?,
    val sizeBytes: Long,
    val onDevice: Boolean = false,
)

/** The open-source edition's backup: none, so every backup option stays hidden. */
object NoCloudBackup : CloudBackup {
    override val available = false
    override fun isConnected() = false
    override fun lastBackupEpochMs(): Long? = null
    override suspend fun connect(): ConnectStep = ConnectStep.Failed(UnsupportedOperationException())
    override suspend fun finishConnect(result: Intent?): ConnectStep = connect()
    override fun disconnect() = Unit
    override suspend fun backUp(onProgress: (Int, Int) -> Unit) = BackupSummary(0, 0, emptyList())
    override suspend fun backups(): List<CloudProject> = emptyList()
    override suspend fun restore(backup: CloudProject): Result<String> = Result.failure(UnsupportedOperationException())
}
