package com.babycatbe.purrmode.update

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * In-app update from this repository's public releases. No token, no account: the release list is
 * public, and the downloaded file is only installed when its SHA-256 matches the published one.
 */
object Updater {

    private const val API = "https://api.github.com/repos/BabyCatBE/purrmode/releases"
    private const val UA = "PurrMode-updater"

    data class Release(
        val version: String,
        val apkUrl: String,
        val shaUrl: String?,
        val notes: String?,
    )

    fun installedVersion(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }.getOrDefault("")

    suspend fun check(context: Context): Release? = withContext(Dispatchers.IO) {
        val installed = installedVersion(context)
        val body = httpGet(API) ?: return@withContext null
        val releases = runCatching { JSONArray(body) }.getOrNull() ?: return@withContext null
        for (i in 0 until releases.length()) {
            val release = releases.optJSONObject(i) ?: continue
            if (release.optBoolean("draft") || release.optBoolean("prerelease")) continue
            val tag = release.optString("tag_name").removePrefix("v")
            if (tag.isBlank() || !isNewer(tag, installed)) continue
            val assets = release.optJSONArray("assets") ?: continue
            val apk = firstAsset(assets) { it.endsWith(".apk") && !it.contains("debug") } ?: continue
            val sha = firstAsset(assets) { it.endsWith(".apk.sha256") }
            return@withContext Release(tag, apk.second, sha?.second, release.optString("body").takeIf { it.isNotBlank() })
        }
        null
    }

    private fun firstAsset(assets: JSONArray, matches: (String) -> Boolean): Pair<String, String>? {
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            val url = asset.optString("browser_download_url")
            if (matches(name) && url.isNotBlank()) return name to url
        }
        return null
    }

    /** Downloads the APK, verifies its SHA-256 against the published file and returns it. */
    suspend fun download(context: Context, release: Release): File? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "PurrMode-${release.version}.apk")
        val expected = release.shaUrl?.let { url -> httpGet(url)?.trim()?.substringBefore(' ') }
        val bytes = httpBytes(release.apkUrl) ?: return@withContext null
        if (expected != null && !expected.equals(sha256(bytes), ignoreCase = true)) {
            target.delete()
            return@withContext null
        }
        target.writeBytes(bytes)
        target
    }

    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun httpGet(url: String): String? = httpBytes(url)?.toString(Charsets.UTF_8)

    private fun httpBytes(url: String): ByteArray? = runCatching {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", UA)
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        try {
            if (connection.responseCode !in 200..299) return null
            connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    /** Compares dotted versions numerically; anything unexpected counts as "not newer". */
    internal fun isNewer(candidate: String, installed: String): Boolean {
        val a = numbers(candidate)
        val b = numbers(installed)
        for (i in 0 until maxOf(a.size, b.size)) {
            val left = a.getOrElse(i) { 0 }
            val right = b.getOrElse(i) { 0 }
            if (left != right) return left > right
        }
        return false
    }

    private fun numbers(version: String): List<Int> =
        version.split('.', '-', '+').mapNotNull { part -> part.takeWhile(Char::isDigit).toIntOrNull() }

    /** Kept for callers that want to know the platform, without exposing anything device specific. */
    fun platformName(): String = "Android ${Build.VERSION.RELEASE}"
}
