package com.babycatbe.purrmode.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns

/** Storage Access Framework helpers: persistent access to the file the owner picked. */
object AudioStore {

    fun takePersistentAccess(context: Context, uri: Uri): Boolean = runCatching {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        true
    }.getOrDefault(false)

    fun releaseAccess(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** True when the app still holds a read grant for this uri (survives restarts, as the system persists it). */
    fun hasAccess(context: Context, uri: Uri?): Boolean {
        if (uri == null) return false
        return context.contentResolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
    }

    fun displayName(context: Context, uri: Uri?): String? {
        if (uri == null) return null
        val fromProvider = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull()
        return fromProvider ?: uri.lastPathSegment
    }

    /** Usable = the app can open it right now. Missing files and lost grants both fail here. */
    fun isReadable(context: Context, uri: Uri?): Boolean {
        if (uri == null) return false
        if (!hasAccess(context, uri)) return false
        return runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
        }.getOrDefault(false)
    }

    fun uriOf(action: AudioAction): Uri? = action.uri?.let(Uri::parse)
}
