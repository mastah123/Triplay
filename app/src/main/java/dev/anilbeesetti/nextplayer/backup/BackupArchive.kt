package dev.anilbeesetti.nextplayer.backup

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

private const val APP_NAME = "triplay"
private const val VERSION = 1

/** Stored files and settings, by name. Setting values keep their type. */
data class BackupArchive(
    val files: Map<String, String>,
    val settings: Map<String, Map<String, Any>>,
) {

    fun encode(): String {
        val root = mapOf(
            "app" to JsonPrimitive(APP_NAME),
            "version" to JsonPrimitive(VERSION),
            "files" to JsonObject(files.mapValues { JsonPrimitive(it.value) }),
            "settings" to JsonObject(
                settings.mapValues { group ->
                    JsonObject(group.value.mapValues { typed(it.value) })
                },
            ),
        )
        return JsonObject(root).toString()
    }

    companion object {

        /** Throws when the text is not a backup of this app. */
        fun decode(text: String): BackupArchive {
            val root = Json.parseToJsonElement(text).jsonObject
            require(root["app"]?.jsonPrimitive?.content == APP_NAME) { "Not a Triplay backup" }
            val files = root.getValue("files").jsonObject
            val settings = root.getValue("settings").jsonObject
            return BackupArchive(
                files = files.mapValues { it.value.jsonPrimitive.content },
                settings = settings.mapValues { group ->
                    group.value.jsonObject.mapValues { value(it.value) }
                },
            )
        }

        private fun typed(value: Any): JsonElement {
            val (type, content) = when (value) {
                is Boolean -> "boolean" to JsonPrimitive(value)

                is Int -> "int" to JsonPrimitive(value)

                is Long -> "long" to JsonPrimitive(value)

                is Float -> "float" to JsonPrimitive(value)

                else -> "string" to JsonPrimitive(value.toString())
            }
            return JsonObject(
                mapOf(
                    "type" to JsonPrimitive(type),
                    "value" to content,
                ),
            )
        }

        private fun value(element: JsonElement): Any {
            val entry = element.jsonObject
            val content = entry.getValue("value").jsonPrimitive
            return when (entry.getValue("type").jsonPrimitive.content) {
                "boolean" -> content.boolean

                "int" -> content.int

                "long" -> content.long

                "float" -> content.float

                else -> content.content
            }
        }
    }
}
