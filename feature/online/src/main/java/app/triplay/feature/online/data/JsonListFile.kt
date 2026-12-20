package app.triplay.feature.online.data

import android.util.Log
import java.io.File
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Saves a list of items as one JSON file in the app's private storage. */
internal class JsonListFile<T>(itemSerializer: KSerializer<T>, private val tag: String) {
    private val listSerializer = ListSerializer(itemSerializer)
    private val json = Json { ignoreUnknownKeys = true }

    fun read(file: File): List<T> {
        if (!file.exists()) return emptyList()
        return try {
            json.decodeFromString(
                listSerializer,
                file.readText(),
            )
        } catch (exception: Exception) {
            Log.e(
                tag,
                "Could not read ${file.name}",
                exception,
            )
            emptyList()
        }
    }

    fun write(file: File, items: List<T>) {
        try {
            val temporary = File(
                file.parentFile,
                "${file.name}.tmp",
            )
            temporary.writeText(
                json.encodeToString(
                    listSerializer,
                    items,
                ),
            )
            if (!temporary.renameTo(file)) {
                file.writeText(temporary.readText())
                temporary.delete()
            }
        } catch (exception: Exception) {
            Log.e(
                tag,
                "Could not save ${file.name}",
                exception,
            )
        }
    }
}
