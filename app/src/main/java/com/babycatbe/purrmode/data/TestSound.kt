package com.babycatbe.purrmode.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

/** The audio the diagnostic plays: the file picked by the user, or a short generated chime. */
object TestSound {
    private const val PREFS = "diagnostic"
    private const val KEY_URI = "uri"
    private const val RATE = 22_050

    fun picked(context: Context): Uri? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_URI, null)?.let(Uri::parse)

    fun pick(context: Context, uri: Uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_URI, uri.toString()).apply()
    }

    fun current(context: Context): Uri = picked(context) ?: Uri.fromFile(chime(context))

    /** Four seconds: a soft note followed by silence, so a loop is clearly audible. */
    private fun chime(context: Context): File {
        val file = File(context.filesDir, "chime.wav")
        if (file.exists()) return file
        val samples = RATE * 4
        val buffer = ByteBuffer.allocate(44 + samples * 2).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray()).putInt(36 + samples * 2).put("WAVEfmt ".toByteArray())
        buffer.putInt(16).putShort(1).putShort(1).putInt(RATE).putInt(RATE * 2).putShort(2).putShort(16)
        buffer.put("data".toByteArray()).putInt(samples * 2)
        for (i in 0 until samples) {
            val t = i.toDouble() / RATE
            val envelope = if (t < 1.5) sin(PI * t / 1.5) else 0.0
            buffer.putShort((sin(2 * PI * 440 * t) * envelope * 9000).toInt().toShort())
        }
        file.writeBytes(buffer.array())
        return file
    }
}
