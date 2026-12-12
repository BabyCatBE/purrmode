package com.babycatbe.purrmode.data

import android.content.Context
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Small on-device log, used to see what Samsung actually did. Never leaves the phone. */
object EventLog {
    private const val MAX_LINES = 300
    private val format = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss")

    private fun file(context: Context) = File(context.filesDir, "events.log")

    @Synchronized
    fun add(context: Context, message: String) {
        val line = "${LocalDateTime.now().format(format)}  $message"
        val lines = (read(context) + line).takeLast(MAX_LINES)
        file(context).writeText(lines.joinToString("\n"))
    }

    @Synchronized
    fun read(context: Context): List<String> =
        file(context).takeIf { it.exists() }?.readLines().orEmpty()

    @Synchronized
    fun clear(context: Context) {
        file(context).delete()
    }
}
