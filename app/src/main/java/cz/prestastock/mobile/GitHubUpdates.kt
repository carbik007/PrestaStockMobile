package cz.prestastock.mobile

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

internal data class AppUpdate(val version: String, val apkUrl: String, val notes: String)

internal object GitHubUpdates {
    private const val REPO = "carbik007/PrestaStockMobile"
    private const val ENDPOINT = "https://api.github.com/repos/$REPO/releases/latest"
    private val versionPattern = Regex("""\d+\.\d+\.\d+""")
    private val client = OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .build()
    var dismissedVersion: String? = null

    internal fun isNewer(remote: String, installed: String): Boolean {
        fun parts(value: String): List<Int>? {
            if (!versionPattern.matches(value)) return null
            return value.split('.').map { it.toIntOrNull() ?: return null }
        }
        val a = parts(remote) ?: return false
        val b = parts(installed) ?: return false
        for (i in a.indices) {
            if (a[i] != b[i]) return a[i] > b[i]
        }
        return false
    }

    suspend fun check(): AppUpdate? = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(ENDPOINT)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "PrestaStockMobile/${BuildConfig.VERSION_NAME}")
            .build()
        client.newCall(request).execute().use { response ->
            if (response.code == 404) return@withContext null
            check(response.isSuccessful) { "GitHub HTTP ${response.code}" }
            val release = JSONObject(response.body?.string() ?: error("Empty release"))
            if (release.optBoolean("draft") || release.optBoolean("prerelease")) return@withContext null
            val tag = release.optString("tag_name")
            val version = tag.removePrefix("v")
            if (!isNewer(version, BuildConfig.VERSION_NAME)) return@withContext null
            val assetName = "PrestaStockMobile-$version.apk"
            val expectedUrl = "https://github.com/$REPO/releases/download/$tag/$assetName"
            val assets = release.optJSONArray("assets") ?: error("Missing assets")
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                if (asset.optString("name") == assetName &&
                    asset.optString("browser_download_url") == expectedUrl &&
                    asset.optString("state") == "uploaded") {
                    return@withContext AppUpdate(version, expectedUrl, release.optString("body").take(1500))
                }
            }
            error("Release APK not available")
        }
    }
}
