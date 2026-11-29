// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import android.content.Context
import android.content.Intent
import com.donnclab.kinetiframe.core.contracts.StoreResult
import com.donnclab.kinetiframe.data.project.ProjectRepository
import com.donnclab.kinetiframe.project.domain.ProjectTransfers
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Backs projects up to a KinetiFrame folder in the animator's own Google Drive, as `.kframe`
 * files they can see and open anywhere. Access is the `drive.file` scope: the app sees only the
 * files it made. Nothing is sent anywhere else, and a backup never deletes from Drive.
 */
internal class DriveBackup(
    private val context: Context,
    private val projects: ProjectRepository,
    private val transfers: ProjectTransfers,
    private val stateFile: File,
    private val workDir: File,
    private val drive: DriveHttp = DriveHttp(),
) : CloudBackup {
    override val available = true

    @Serializable
    private data class State(val connected: Boolean = false, val lastBackupEpochMs: Long? = null)

    private val json = Json { ignoreUnknownKeys = true }

    private fun state(): State =
        runCatching { json.decodeFromString<State>(stateFile.readText()) }.getOrDefault(State())

    private fun save(state: State) {
        stateFile.parentFile?.mkdirs()
        stateFile.writeText(json.encodeToString(State.serializer(), state))
    }

    override fun isConnected() = state().connected
    override fun lastBackupEpochMs() = state().lastBackupEpochMs

    private val request = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(DRIVE_FILE))).build()

    override suspend fun connect(): ConnectStep = runCatching {
        Identity.getAuthorizationClient(context).authorize(request).await().toStep()
    }.getOrElse { ConnectStep.Failed(it) }

    override suspend fun finishConnect(result: Intent?): ConnectStep = runCatching {
        Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result).toStep()
    }.getOrElse { ConnectStep.Failed(it) }

    private fun AuthorizationResult.toStep(): ConnectStep {
        val consent = pendingIntent
        return when {
            hasResolution() && consent != null -> ConnectStep.NeedsConsent(consent.intentSender)
            accessToken != null -> ConnectStep.Connected.also { save(state().copy(connected = true)) }
            else -> ConnectStep.Failed(IllegalStateException("Google Drive did not grant access"))
        }
    }

    override fun disconnect() = save(State())

    /** A fresh access token. Access already granted needs no screen; otherwise the animator reconnects. */
    private suspend fun token(): String {
        val result = Identity.getAuthorizationClient(context).authorize(request).await()
        val token = result.accessToken
        if (result.hasResolution() || token == null) {
            save(state().copy(connected = false))
            throw IllegalStateException("Connect Google Drive again to back up")
        }
        return token
    }

    override suspend fun backUp(onProgress: (done: Int, total: Int) -> Unit): BackupSummary {
        val token = token()
        val folder = drive.folder(token)
        val local = when (val listed = projects.list()) {
            is StoreResult.Value -> listed.value
            is StoreResult.Failure -> throw IllegalStateException(listed.message, listed.cause)
        }
        val steps = BackupPlan.plan(local, drive.list(token, folder))
        var uploaded = 0
        val failed = mutableListOf<String>()
        steps.forEachIndexed { index, step ->
            onProgress(index, steps.size)
            val fileId = when (step) {
                is BackupPlan.Step.Skip -> return@forEachIndexed
                is BackupPlan.Step.Create -> null
                is BackupPlan.Step.Update -> step.fileId
            }
            val project = step.project
            when (val archive = transfers.projectForSharing(project.projectId)) {
                is StoreResult.Value -> runCatching {
                    drive.upload(
                        token,
                        archive.value,
                        BackupPlan.fileName(project),
                        mapOf(
                            DriveHttp.PROJECT_ID to project.projectId,
                            DriveHttp.UPDATED_AT to project.updatedAtEpochMs.toString(),
                        ),
                        folder,
                        fileId,
                    )
                    uploaded++
                }.onFailure { failed += project.displayName }

                is StoreResult.Failure -> failed += project.displayName
            }
        }
        onProgress(steps.size, steps.size)
        save(state().copy(lastBackupEpochMs = System.currentTimeMillis()))
        return BackupSummary(uploaded, steps.count { it is BackupPlan.Step.Skip }, failed)
    }

    override suspend fun backups(): List<CloudProject> {
        val token = token()
        val here = (projects.list() as? StoreResult.Value)?.value.orEmpty().map { it.projectId }.toSet()
        return drive.list(token, drive.folder(token)).map { it.copy(onDevice = it.projectId in here) }
    }

    override suspend fun restore(backup: CloudProject): Result<String> = runCatching {
        workDir.mkdirs()
        val archive = File(workDir, "restore-${backup.fileId}.kframe")
        try {
            drive.download(token(), backup.fileId, archive)
            when (val imported = transfers.importArchive { archive.inputStream() }) {
                is StoreResult.Value -> imported.value
                is StoreResult.Failure -> throw IllegalStateException(imported.message, imported.cause)
            }
        } finally {
            archive.delete()
        }
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
    }

    private companion object {
        const val DRIVE_FILE = "https://www.googleapis.com/auth/drive.file"
    }
}
