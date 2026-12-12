package com.babycatbe.purrmode.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * One user-created action: a local audio file, played with its own volume, once or on repeat.
 * The id is a UUID and never changes, so shortcuts keep pointing at the same action across edits.
 */
data class AudioAction(
    val id: String,
    val name: String,
    val uri: String?,
    val volume: Float = 1f,
    val repeat: Boolean = true,
    val timerMinutes: Int? = null,
) {
    val playShortcutId: String get() = "$PLAY_PREFIX$id"
    val stopShortcutId: String get() = "$STOP_PREFIX$id"

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("uri", uri ?: JSONObject.NULL)
        put("volume", volume.toDouble())
        put("repeat", repeat)
        put("timer", timerMinutes ?: JSONObject.NULL)
    }

    companion object {
        const val PLAY_PREFIX = "play-"
        const val STOP_PREFIX = "stop-"

        fun fromJson(o: JSONObject) = AudioAction(
            id = o.getString("id"),
            name = o.getString("name"),
            uri = if (o.isNull("uri")) null else o.optString("uri").takeIf { it.isNotEmpty() },
            volume = o.optDouble("volume", 1.0).toFloat().coerceIn(0f, 1f),
            repeat = o.optBoolean("repeat", true),
            timerMinutes = if (o.isNull("timer")) null else o.optInt("timer").takeIf { it > 0 },
        )

        fun listFromJson(raw: String?): List<AudioAction> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                (0 until array.length()).map { fromJson(array.getJSONObject(it)) }
            }.getOrDefault(emptyList())
        }

        fun listToJson(actions: List<AudioAction>): String =
            JSONArray().apply { actions.forEach { put(it.toJson()) } }.toString()
    }
}
