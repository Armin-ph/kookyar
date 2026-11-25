package com.kookyar.app.core.updater

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.kookyar.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight in-app update infrastructure for Kookyar, built directly on
 * the GitHub **Releases** API — no update.json to maintain anymore.
 *
 * How it works:
 *  1. `check()` GETs [RELEASES_LATEST_URL] (GitHub's `/releases/latest`,
 *     i.e. the most recent published, non-draft, non-prerelease release).
 *  2. The release tag (`vX.Y.Z`) is parsed into a version and compared
 *     numerically with the installed `BuildConfig.VERSION_NAME`.
 *  3. The release **body** — whatever the maintainer typed on the GitHub
 *     release page — is shown as the changelog in the update banner.
 *  4. The first `*.apk` asset attached to the release (preferring one whose
 *     name contains "kookyar") powers the direct in-app download & install;
 *     market buttons (bazaar/myket/play) are always available too.
 *
 * Publishing a new version therefore only requires creating a GitHub
 * Release with:
 *   - tag `vX.Y.Z` (must match the app's versionName)
 *   - the signed `kookyar-vX.Y.Z.apk` attached as an asset
 *   - the fa/en changelog pasted into the release body
 *
 * Notes:
 *  - The repository must stay public (unauthenticated API access).
 *  - GitHub allows 60 unauthenticated requests/hour per IP — plenty for a
 *    manual «بررسی به‌روزرسانی» button.
 */
object UpdateChecker {

    /**
     * The LIVE GitHub Releases API endpoint of the app. If the repository
     * ever moves, only this constant changes (requires a new build) —
     * future releases themselves need no app-side changes.
     */
    const val RELEASES_LATEST_URL =
        "https://api.github.com/repos/Armin-ph/kookyar/releases/latest"

    /**
     * The server answered with a non-2xx status.
     * code 404 → the repository has no published release at all (or the
     * repo was renamed/made private) — different from a device-side
     * connection problem.
     */
    class UpdateHttpException(val code: Int, message: String) : IOException(message)

    // ---- GitHub API DTOs ----------------------------------------------------

    @Serializable
    data class GithubRelease(
        @SerialName("tag_name") val tagName: String = "",
        @SerialName("name") val name: String? = null,
        @SerialName("body") val body: String? = null,
        @SerialName("html_url") val htmlUrl: String = "",
        @SerialName("published_at") val publishedAt: String? = null,
        val assets: List<GithubAsset> = emptyList()
    )

    @Serializable
    data class GithubAsset(
        val name: String = "",
        @SerialName("browser_download_url") val browserDownloadUrl: String = ""
    )

    /** UI-facing snapshot of the latest GitHub release. */
    data class RemoteRelease(
        /** "1.2.3" — parsed from the release tag (without the v prefix). */
        val version: String,
        /** Release title (e.g. "kookyar-v1.2.3") or the raw tag. */
        val title: String,
        /** Changelog lines extracted from the release body. */
        val notes: List<String>,
        /** Publication date as "YYYY-MM-DD" (UTC). */
        val date: String,
        /** Direct download URL of the attached APK asset (null = none). */
        val apkUrl: String?,
        /** The release page on github.com. */
        val htmlUrl: String
    )

    private val json = Json { ignoreUnknownKeys = true }

    // ---- version handling ---------------------------------------------------

    /**
     * Extracts the version from a release tag: "v1.2.3" → "1.2.3",
     * "1.2.3-beta" → "1.2.3". Returns "" when the tag carries no
     * dotted-numeric version (such tags are never treated as updates).
     */
    fun parseVersion(tag: String): String {
        val t = tag.trim().removePrefix("v").removePrefix("V")
        val core = t.substringBefore('-').trim()
        return if (core.matches(Regex("""\d+(\.\d+)*"""))) core else ""
    }

    /** Numeric, segment-by-segment compare: true when [remote] > [current]. */
    fun isNewer(remote: String, current: String): Boolean {
        val r = segmentsOf(remote)
        val c = segmentsOf(current)
        val n = maxOf(r.size, c.size)
        for (i in 0 until n) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }

    /** Convenience: compares a fetched release against the installed app. */
    fun isNewer(release: RemoteRelease): Boolean =
        release.version.isNotEmpty() && isNewer(release.version, BuildConfig.VERSION_NAME)

    private fun segmentsOf(version: String): List<Int> =
        version.split('.').map { seg ->
            seg.trim().filter(Char::isDigit).ifEmpty { "0" }.toInt()
        }

    // ---- release body → changelog lines --------------------------------------

    /**
     * Turns the raw GitHub release body into clean display lines: blank
     * lines are dropped and leading markdown markers (bullets `- ` / `* `,
     * heading `#`s) are stripped, so the banner stays tidy.
     */
    fun notesFrom(body: String?): List<String> {
        if (body.isNullOrBlank()) return emptyList()
        return body.split('\n').mapNotNull { raw ->
            val t = raw.trim().trimEnd('\r')
            if (t.isEmpty()) return@mapNotNull null
            val cleaned = t.trimStart('-', '*', '#', ' ').trim()
            if (cleaned.isEmpty()) null else cleaned
        }
    }

    /** Picks the APK asset to offer as the direct download. */
    private fun apkAssetOf(release: GithubRelease): String? =
        release.assets
            .filter { it.name.endsWith(".apk", ignoreCase = true) && it.browserDownloadUrl.isNotBlank() }
            .let { apks ->
                apks.firstOrNull { it.name.contains("kookyar", ignoreCase = true) } ?: apks.firstOrNull()
            }
            ?.browserDownloadUrl

    // ---- fetch ---------------------------------------------------------------

    /**
     * Fetches and parses the latest GitHub release.
     * @return Result with a [RemoteRelease] or a network/parse failure.
     */
    suspend fun check(): Result<RemoteRelease> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = URL(RELEASES_LATEST_URL).openConnection() as HttpURLConnection
            conn.connectTimeout = 8_000
            conn.readTimeout = 8_000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "kookyar-app")
            conn.setRequestProperty("Cache-Control", "no-cache")
            try {
                val code = conn.responseCode
                if (code !in 200..299) throw UpdateHttpException(code, "HTTP $code for $RELEASES_LATEST_URL")
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val release = json.decodeFromString(GithubRelease.serializer(), body)
                RemoteRelease(
                    version = parseVersion(release.tagName),
                    title = release.name?.takeIf { it.isNotBlank() } ?: release.tagName,
                    notes = notesFrom(release.body),
                    date = release.publishedAt?.take(10).orEmpty(),
                    apkUrl = apkAssetOf(release),
                    htmlUrl = release.htmlUrl
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    // ---- market intents ----------------------------------------------------

    /** Opens the app page on Cafe Bazaar, falling back to the web link. */
    fun openBazaar(context: Context, webUrl: String? = null) = openMarket(
        context,
        deepLink = "bazaar://details?id=${BuildConfig.APPLICATION_ID}",
        fallback = webUrl ?: "https://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}"
    )

    /** Opens the app page on Myket, falling back to the web link. */
    fun openMyket(context: Context, webUrl: String? = null) = openMarket(
        context,
        deepLink = "myket://details?id=${BuildConfig.APPLICATION_ID}",
        fallback = webUrl ?: "https://myket.ir/app/${BuildConfig.APPLICATION_ID}"
    )

    /** Opens the app page on Google Play, falling back to the web link. */
    fun openGooglePlay(context: Context, webUrl: String? = null) = openMarket(
        context,
        deepLink = "market://details?id=${BuildConfig.APPLICATION_ID}",
        fallback = webUrl ?: "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
    )

    private fun openMarket(context: Context, deepLink: String, fallback: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(deepLink))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(fallback))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Throwable) {
            }
        }
    }

    // ---- direct APK download & install --------------------------------------

    /**
     * Downloads [apkUrl] and suspends until it finishes.
     * [onProgress] reports 0..100 percent (or -1 when the size is unknown).
     * Returns the downloaded file or null on failure.
     */
    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        versionName: String,
        onProgress: (Int) -> Unit = {}
    ): File? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates"
            ).apply { mkdirs() }
            val name = "kookyar-$versionName.apk"
            val out = File(dir, name)
            if (out.exists()) out.delete()

            val conn = URL(apkUrl).openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("User-Agent", "kookyar-app")
            try {
                val total = conn.contentLengthLong
                val tmp = File(dir, "$name.part")
                conn.inputStream.use { input ->
                    tmp.outputStream().use { output ->
                        val buf = ByteArray(64 * 1024)
                        var readTotal = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            readTotal += n
                            if (total > 0) {
                                onProgress(((readTotal * 100) / total).toInt().coerceIn(0, 100))
                            } else {
                                onProgress(-1)
                            }
                        }
                    }
                }
                tmp.renameTo(out)
                out
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /** Installs an APK via the system installer (FileProvider URI). */
    fun installApk(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context, "${BuildConfig.APPLICATION_ID}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /** True when the user has allowed installing unknown apps for this package. */
    fun canInstall(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    /** Opens the system page where the user can allow unknown-app installs. */
    fun requestInstallPermission(context: Context) {
        runCatching {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                    .setData(Uri.parse("package:${BuildConfig.APPLICATION_ID}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
