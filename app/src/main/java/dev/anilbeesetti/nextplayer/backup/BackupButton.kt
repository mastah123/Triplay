package dev.anilbeesetti.nextplayer.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.R

private const val FILE_NAME = "triplay-backup.json"

/** One button that offers to save a backup or to restore one. */
@Composable
fun BackupButton() {
    val context = LocalContext.current
    var isOpen by remember { mutableStateOf(value = false) }
    var source by remember { mutableStateOf<Uri?>(value = null) }
    val create = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            save(
                context,
                uri,
            )
        }
    }
    val open = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> source = uri }

    FilledTonalButton(
        onClick = { isOpen = true },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = stringResource(R.string.backup_title))
    }

    if (isOpen) {
        AlertDialog(
            onDismissRequest = { isOpen = false },
            title = { Text(text = stringResource(R.string.backup_title)) },
            text = { Text(text = stringResource(R.string.backup_description)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isOpen = false
                        create.launch(FILE_NAME)
                    },
                ) {
                    Text(text = stringResource(R.string.backup_save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isOpen = false
                        open.launch(arrayOf("*/*"))
                    },
                ) {
                    Text(text = stringResource(R.string.backup_restore))
                }
            },
        )
    }

    source?.let { uri ->
        AlertDialog(
            onDismissRequest = { source = null },
            title = { Text(text = stringResource(R.string.backup_restore)) },
            text = { Text(text = stringResource(R.string.backup_replace_warning)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        source = null
                        restore(
                            context,
                            uri,
                        )
                    },
                ) {
                    Text(text = stringResource(R.string.backup_restore))
                }
            },
            dismissButton = {
                TextButton(onClick = { source = null }) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

private fun save(context: Context, target: Uri) {
    val message = try {
        val text = BackupStorage.read(context).encode()
        checkNotNull(
            context.contentResolver.openOutputStream(
                target,
                "wt",
            ),
        ).use { it.write(text.toByteArray()) }
        R.string.backup_saved
    } catch (exception: Exception) {
        Log.e(
            "Backup",
            "Could not save a backup",
            exception,
        )
        R.string.backup_failed
    }
    Toast.makeText(
        context,
        message,
        Toast.LENGTH_SHORT,
    ).show()
}

/** Writes the backup over the current data, then restarts so nothing overwrites it. */
private fun restore(context: Context, source: Uri) {
    try {
        val text = checkNotNull(context.contentResolver.openInputStream(source)).use {
            it.bufferedReader().readText()
        }
        BackupStorage.restore(
            context,
            BackupArchive.decode(text),
        )
    } catch (exception: Exception) {
        Log.e(
            "Backup",
            "Could not restore a backup",
            exception,
        )
        Toast.makeText(
            context,
            R.string.backup_failed,
            Toast.LENGTH_SHORT,
        ).show()
        return
    }
    val restart = context.packageManager.getLaunchIntentForPackage(context.packageName)
    restart?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    if (restart != null) context.startActivity(restart)
    Runtime.getRuntime().exit(0)
}
