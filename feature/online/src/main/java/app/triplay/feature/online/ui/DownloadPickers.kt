package app.triplay.feature.online.ui

import android.text.format.Formatter
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.triplay.feature.online.R
import app.triplay.feature.online.data.CaptionChoice
import app.triplay.feature.online.data.DownloadChoice
import app.triplay.feature.online.data.DownloadOptions

internal enum class DownloadKind { VIDEO, AUDIO, CAPTIONS }

/** One line of the quality list: either a stream choice or a caption file. */
internal data class DownloadEntryOption(
    val choice: DownloadChoice? = null,
    val caption: CaptionChoice? = null,
    val bytes: Long? = null,
)

/** The lines for [kind]. A joined video counts both of its parts in its size. */
internal fun downloadEntries(
    options: DownloadOptions,
    kind: DownloadKind,
    sizes: Map<String, Long>,
): List<DownloadEntryOption> {
    if (kind == DownloadKind.CAPTIONS) {
        return options.captions.map { DownloadEntryOption(caption = it) }
    }
    val wantsVideo = kind == DownloadKind.VIDEO
    return options.choices.filter { it.isVideo == wantsVideo }.map { choice ->
        val main = sizes[choice.stream.url]
        val sound = choice.audio?.let { sizes[it.url] ?: 0L } ?: 0L
        DownloadEntryOption(
            choice = choice,
            bytes = main?.plus(sound),
        )
    }
}

@Composable
internal fun DownloadKindPicker(selected: DownloadKind, onSelect: (DownloadKind) -> Unit) {
    Row {
        DownloadKind.entries.forEach { kind ->
            Row(
                modifier = Modifier.selectable(
                    selected = kind == selected,
                    onClick = { onSelect(kind) },
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = kind == selected,
                    onClick = null,
                )
                Text(text = stringResource(kindLabel(kind)))
            }
        }
    }
}

@Composable
internal fun DownloadQualityPicker(
    entries: List<DownloadEntryOption>,
    selected: DownloadEntryOption,
    onSelect: (index: Int) -> Unit,
) {
    var isOpen by remember { mutableStateOf(value = false) }
    Box {
        OutlinedButton(
            onClick = { isOpen = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = entryLabel(selected))
        }
        DropdownMenu(
            expanded = isOpen,
            onDismissRequest = { isOpen = false },
        ) {
            entries.forEachIndexed { index, entry ->
                DropdownMenuItem(
                    text = { Text(text = entryLabel(entry)) },
                    onClick = {
                        isOpen = false
                        onSelect(index)
                    },
                )
            }
        }
    }
}

private fun kindLabel(kind: DownloadKind): Int = when (kind) {
    DownloadKind.VIDEO -> R.string.online_download_video_kind
    DownloadKind.AUDIO -> R.string.online_download_audio_kind
    DownloadKind.CAPTIONS -> R.string.online_download_captions_kind
}

@Composable
private fun entryLabel(entry: DownloadEntryOption): String {
    entry.caption?.let { return "${it.language} · ${it.extension}" }
    val choice = entry.choice ?: return ""
    val format = choice.stream.extension
    val quality = if (choice.isVideo) {
        "${choice.stream.height}p"
    } else {
        "${choice.stream.bitrate} kbps"
    }
    val context = LocalContext.current
    val size = entry.bytes?.let {
        " · " + Formatter.formatShortFileSize(
            context,
            it,
        )
    }.orEmpty()
    return "$format · $quality$size"
}
