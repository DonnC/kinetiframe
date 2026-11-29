// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.presentation.settings

import android.app.Activity
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.donnclab.kinetiframe.backup.CloudProject
import com.donnclab.kinetiframe.designsystem.theme.Dimens
import com.donnclab.kinetiframe.presentation.R
import com.donnclab.kinetiframe.presentation.common.asString

/**
 * Settings' Google Drive backup, in the play edition only. Projects go to a KinetiFrame folder in
 * the animator's own Drive as `.kframe` files; connecting asks Google for access to only the files
 * the app makes.
 */
@Composable
fun CloudBackupSection(model: CloudBackupViewModel) {
    val state by model.state.collectAsState()
    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        // Backing out of Google's screen is a choice, not an error: nothing to report.
        if (it.resultCode == Activity.RESULT_OK) model.handleIntent(CloudBackupIntent.Consented(it.data))
    }
    LaunchedEffect(model) {
        model.effect.collect { effect ->
            when (effect) {
                is CloudBackupEffect.AskConsent -> consent.launch(IntentSenderRequest.Builder(effect.intent).build())
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
        Text(stringResource(R.string.backup_title), style = MaterialTheme.typography.titleSmall)
        Text(
            if (state.connected) lastBackup(state.lastBackupEpochMs) else stringResource(R.string.backup_intro),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.working?.let {
            Text(it.asString(), style = MaterialTheme.typography.bodySmall)
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        state.message?.let { Text(it.asString(), style = MaterialTheme.typography.bodyMedium) }
        val idle = state.working == null
        if (state.connected) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                Button(onClick = { model.handleIntent(CloudBackupIntent.BackUp) }, enabled = idle) {
                    Text(stringResource(R.string.backup_now))
                }
                OutlinedButton(onClick = { model.handleIntent(CloudBackupIntent.ShowBackups) }, enabled = idle) {
                    Text(stringResource(R.string.backup_restore))
                }
                TextButton(onClick = { model.handleIntent(CloudBackupIntent.Disconnect) }, enabled = idle) {
                    Text(stringResource(R.string.backup_disconnect))
                }
            }
        } else {
            Button(onClick = { model.handleIntent(CloudBackupIntent.Connect) }, enabled = idle) {
                Text(stringResource(R.string.backup_connect))
            }
        }
    }
    state.backups?.let { backups ->
        RestoreDialog(backups, { model.handleIntent(CloudBackupIntent.Restore(it)) }) {
            model.handleIntent(CloudBackupIntent.HideBackups)
        }
    }
}

@Composable
private fun lastBackup(epochMs: Long?): String = if (epochMs == null) {
    stringResource(R.string.backup_never)
} else {
    stringResource(R.string.backup_last, DateUtils.getRelativeTimeSpanString(epochMs).toString())
}

/** The backed-up projects; one already on this device can't be restored over it. */
@Composable
private fun RestoreDialog(backups: List<CloudProject>, onRestore: (CloudProject) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_restore_title)) },
        text = {
            if (backups.isEmpty()) {
                Text(stringResource(R.string.backup_empty))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                    items(backups, key = { it.fileId }) { backup ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                backup.name.removeSuffix(".kframe"),
                                Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (backup.onDevice) {
                                Text(
                                    stringResource(R.string.backup_on_device),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                TextButton(onClick = { onRestore(backup) }) {
                                    Text(stringResource(R.string.backup_restore_one))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}
