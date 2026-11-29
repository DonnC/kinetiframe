// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.settings

import android.content.Intent
import android.content.IntentSender
import androidx.lifecycle.viewModelScope
import com.donnclab.kinetiframe.backup.CloudBackup
import com.donnclab.kinetiframe.backup.CloudProject
import com.donnclab.kinetiframe.backup.ConnectStep
import com.donnclab.kinetiframe.presentation.R
import com.donnclab.kinetiframe.presentation.common.UiText
import com.donnclab.kinetiframe.ui.BaseViewModel
import com.donnclab.kinetiframe.ui.ViewEffect
import com.donnclab.kinetiframe.ui.ViewIntent
import com.donnclab.kinetiframe.ui.ViewState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CloudBackupState(
    val connected: Boolean = false,
    val lastBackupEpochMs: Long? = null,
    /** What's running, such as "Backing up 2 of 5"; null when idle. */
    val working: UiText? = null,
    val message: UiText? = null,
    /** The backups to restore from, while that list is open. */
    val backups: List<CloudProject>? = null,
) : ViewState

sealed interface CloudBackupIntent : ViewIntent {
    data object Connect : CloudBackupIntent

    /** What the consent screen returned. */
    data class Consented(val result: Intent?) : CloudBackupIntent

    data object BackUp : CloudBackupIntent

    data object ShowBackups : CloudBackupIntent

    data object HideBackups : CloudBackupIntent

    data class Restore(val backup: CloudProject) : CloudBackupIntent

    data object Disconnect : CloudBackupIntent
}

sealed interface CloudBackupEffect : ViewEffect {
    /** Show Google's consent screen; its result comes back as [CloudBackupIntent.Consented]. */
    data class AskConsent(val intent: IntentSender) : CloudBackupEffect
}

/** Settings' Google Drive backup: connect, back up now, restore a project and disconnect. */
class CloudBackupViewModel(private val backup: CloudBackup, private val io: CoroutineDispatcher = Dispatchers.IO) :
    BaseViewModel<CloudBackupState, CloudBackupIntent, CloudBackupEffect>(CloudBackupState()) {
    init {
        refresh()
    }

    private fun refresh() =
        updateState { it.copy(connected = backup.isConnected(), lastBackupEpochMs = backup.lastBackupEpochMs()) }

    override fun handleIntent(intent: CloudBackupIntent) {
        when (intent) {
            CloudBackupIntent.Connect -> run(R.string.backup_connecting) { step(backup.connect()) }

            is CloudBackupIntent.Consented -> run(R.string.backup_connecting) {
                step(backup.finishConnect(intent.result))
            }

            CloudBackupIntent.BackUp -> run(R.string.backup_working) { backUp() }

            CloudBackupIntent.ShowBackups -> run(R.string.backup_loading) {
                val list = backup.backups()
                updateState { it.copy(backups = list) }
            }

            CloudBackupIntent.HideBackups -> updateState { it.copy(backups = null) }

            is CloudBackupIntent.Restore -> run(R.string.backup_restoring) {
                backup.restore(intent.backup).getOrThrow()
                updateState {
                    it.copy(
                        backups = null,
                        message = UiText.Resource(R.string.backup_restored, listOf(intent.backup.name)),
                    )
                }
            }

            CloudBackupIntent.Disconnect -> {
                backup.disconnect()
                updateState { it.copy(message = null, backups = null) }
                refresh()
            }
        }
    }

    private fun step(step: ConnectStep) {
        when (step) {
            ConnectStep.Connected -> updateState { it.copy(message = null) }
            is ConnectStep.NeedsConsent -> sendEffect(CloudBackupEffect.AskConsent(step.intent))
            is ConnectStep.Failed -> throw step.reason
        }
    }

    private suspend fun backUp() {
        val summary = backup.backUp { done, total ->
            updateState { it.copy(working = UiText.Resource(R.string.backup_progress, listOf(done + 1, total))) }
        }
        val message = if (summary.failed.isEmpty()) {
            UiText.Resource(R.string.backup_done, listOf(summary.uploaded, summary.unchanged))
        } else {
            UiText.Resource(R.string.backup_some_failed, listOf(summary.failed.joinToString(", ")))
        }
        updateState { it.copy(message = message) }
    }

    /** Runs [work] off the main thread with [label] showing; any failure becomes a message. */
    private fun run(label: Int, work: suspend () -> Unit) {
        if (currentState.working != null) return
        updateState { it.copy(working = UiText.Resource(label), message = null) }
        viewModelScope.launch {
            try {
                withContext(io) { work() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateState { it.copy(message = UiText.Resource(R.string.backup_failed)) }
            } finally {
                updateState { it.copy(working = null) }
                refresh()
            }
        }
    }
}
