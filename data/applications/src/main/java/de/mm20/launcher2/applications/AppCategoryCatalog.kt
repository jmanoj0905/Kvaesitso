package de.mm20.launcher2.applications

import android.content.Context
import android.content.pm.ApplicationInfo
import de.mm20.launcher2.search.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json as KotlinJson
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PushbackInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.GZIPInputStream

enum class AppCategory {
    SOCIAL, GAMES, ENTERTAINMENT, CREATIVITY, PRODUCTIVITY, FINANCE, SHOPPING,
    TRAVEL_MAPS, NEWS, UTILITIES, HEALTH_FITNESS, EDUCATION, DEVELOPER_TOOLS, OTHER
}

/** Shared local package-to-category catalog. Refreshes never include installed app information. */
class AppCategoryCatalog(private val context: Context) {
    private val prefs = context.getSharedPreferences("app_category_catalog", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheLoaded = CompletableDeferred<Unit>()
    private val cacheFile = File(context.filesDir, "app-category-catalog.json")
    private val mutableCategories = MutableStateFlow<Map<String, AppCategory>>(emptyMap())
    val categories: StateFlow<Map<String, AppCategory>> = mutableCategories.asStateFlow()
    private var bundled = emptyMap<String, AppCategory>()
    private var refreshScheduled = false

    init {
        scope.launch {
            bundled = runCatching {
                context.assets.open("app-category-catalog.json").bufferedReader().use {
                    parseCatalog(it.readText())
                }
            }.getOrNull().orEmpty()
            val cached = loadCachedCatalog()
            mutableCategories.value = cached.orEmpty() + bundled
            if (cached == null) prefs.edit().remove(KEY_ETAG).remove(KEY_ETAG_URL).commit()
            cacheLoaded.complete(Unit)
        }
    }

    fun classify(app: Application, catalog: Map<String, AppCategory>): AppCategory =
        classifyPackage(
            app.componentName.packageName,
            app.androidCategory,
            (app as? LauncherApp)?.isSystemApp == true,
            catalog,
        )

    /** Schedules a throttled refresh; safe to call whenever the app browser is opened. */
    fun refreshIfStale() {
        val url = BuildConfig.APP_CATEGORY_CATALOG_URL
        if (url.isBlank()) return
        synchronized(this) {
            val elapsed = System.currentTimeMillis() - prefs.getLong(KEY_LAST_ATTEMPT, 0L)
            if (refreshScheduled || elapsed in 0L until DAY_MS) return
            refreshScheduled = true
        }
        scope.launch {
            try {
                cacheLoaded.await()
                prefs.edit().putLong(KEY_LAST_ATTEMPT, System.currentTimeMillis()).apply()
                refresh(url)
            } finally {
                synchronized(this@AppCategoryCatalog) { refreshScheduled = false }
            }
        }
    }

    private fun refresh(url: String) {
        var connection: HttpURLConnection? = null
        try {
            val activeConnection = openHttpsConnection(
                url,
                prefs.getString(KEY_ETAG, null),
                prefs.getString(KEY_ETAG_URL, null),
            )
            connection = activeConnection
            if (activeConnection.responseCode == HttpURLConnection.HTTP_NOT_MODIFIED) return
            if (activeConnection.responseCode != HttpURLConnection.HTTP_OK) return
            val raw = activeConnection.inputStream
            val bytes = decodeCatalogStream(raw, activeConnection.contentEncoding)
            val parsed = parseCatalog(bytes.toString(Charsets.UTF_8)) ?: return

            // Write a sibling temporary file then rename so readers only see a complete last-good copy.
            val temp = File(cacheFile.parentFile, cacheFile.name + ".tmp")
            temp.writeBytes(bytes)
            Files.move(temp.toPath(), cacheFile.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            mutableCategories.value = parsed + bundled
            prefs.edit()
                .putString(KEY_ETAG, activeConnection.getHeaderField("ETag"))
                .putString(KEY_ETAG_URL, activeConnection.url.catalogResource())
                .apply()
        } catch (_: Exception) {
            // Keep the last valid catalog on all network and parse failures.
        } finally {
            connection?.disconnect()
        }
    }

    private fun openHttpsConnection(initialUrl: String, etag: String?, etagUrl: String?): HttpURLConnection {
        var current = URL(initialUrl)
        require(current.protocol.equals("https", ignoreCase = true)) { "Catalog URL must use HTTPS" }
        repeat(MAX_REDIRECTS + 1) {
            val next = current.openConnection() as HttpURLConnection
            next.instanceFollowRedirects = false
            next.connectTimeout = 10_000
            next.readTimeout = 15_000
            next.setRequestProperty("Accept-Encoding", "gzip")
            if (etag != null && current.catalogResource() == etagUrl) next.setRequestProperty("If-None-Match", etag)
            when (next.responseCode) {
                HttpURLConnection.HTTP_MOVED_PERM,
                HttpURLConnection.HTTP_MOVED_TEMP,
                HttpURLConnection.HTTP_SEE_OTHER,
                307,
                308 -> {
                    val location = next.getHeaderField("Location")
                    next.disconnect()
                    val redirected = URL(current, requireNotNull(location))
                    require(redirected.protocol.equals("https", ignoreCase = true)) { "Catalog redirect must use HTTPS" }
                    current = redirected
                }
                else -> return next
            }
        }
        error("Too many catalog redirects")
    }

    // Release downloads redirect to signed URLs whose query changes on each request.
    private fun URL.catalogResource(): String = "$protocol://$authority$path"

    private fun loadCachedCatalog(): Map<String, AppCategory>? = try {
        if (!cacheFile.exists()) null
        else if (cacheFile.length() > MAX_DECODED_BYTES) null
        else parseCatalog(cacheFile.readText())
    } catch (_: Exception) { null }

    companion object {
        private const val KEY_LAST_ATTEMPT = "last_attempt"
        private const val KEY_ETAG = "etag"
        private const val KEY_ETAG_URL = "etag_url"
        private const val DAY_MS = 24 * 60 * 60 * 1000L
        const val MAX_TRANSFER_BYTES = 512 * 1024
        const val MAX_DECODED_BYTES = 2 * 1024 * 1024
        private const val MAX_REDIRECTS = 5

        fun parseCatalog(json: String): Map<String, AppCategory>? {
            return try {
                if (json.toByteArray(Charsets.UTF_8).size > MAX_DECODED_BYTES) return null
                val payload = CatalogJson.decodeFromString<CatalogPayload>(json)
                if (payload.version != 1 || payload.categories.size > 50_000) return null
                val output = LinkedHashMap<String, AppCategory>()
                for ((packageName, categoryName) in payload.categories) {
                    if (!PACKAGE_PATTERN.matches(packageName)) return null
                    val category = categoriesByName[categoryName] ?: return null
                    if (category == AppCategory.OTHER) return null
                    output[packageName] = category
                }
                output
            } catch (_: Exception) { null }
        }

        internal fun classifyPackage(
            packageName: String,
            androidCategory: Int?,
            isSystemApp: Boolean,
            catalog: Map<String, AppCategory>,
        ): AppCategory {
            catalog[packageName]?.let { return it }
            fromAndroidCategory(androidCategory)?.let { return it }
            // OEMs use different package prefixes for the same built-in tools.
            if (!isSystemApp) return AppCategory.OTHER
            return when (packageName.substringAfterLast('.').lowercase()) {
                "calculator", "calculator2", "clock", "deskclock", "alarmclock", "compass",
                "documentsui", "filemanager", "myfiles", "files", "phonemanager", "safecenter",
                "settings", "irremote", "soundrecorder", "recorder" -> AppCategory.UTILITIES
                "camera", "camera2", "gallery", "gallery3d", "photos" -> AppCategory.CREATIVITY
                "notes", "note", "notepad", "calendar" -> AppCategory.PRODUCTIVITY
                else -> AppCategory.OTHER
            }
        }

        private fun fromAndroidCategory(category: Int?): AppCategory? = when (category) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> AppCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.CREATIVITY
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_NEWS -> AppCategory.NEWS
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.TRAVEL_MAPS
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.UTILITIES
            else -> null
        }

        private val categoriesByName = AppCategory.entries.associateBy { it.name }
        private val PACKAGE_PATTERN = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")
        private val CatalogJson = KotlinJson { ignoreUnknownKeys = false }
        private fun readBounded(input: java.io.InputStream, limit: Int): ByteArray {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (out.size() + count > limit) throw IllegalArgumentException("Catalog too large")
                out.write(buffer, 0, count)
            }
            return out.toByteArray()
        }

        internal fun decodeCatalogStream(input: java.io.InputStream, encoding: String?): ByteArray {
            val limited = LimitedInputStream(input, MAX_TRANSFER_BYTES)
            val probe = PushbackInputStream(limited, 2)
            val first = probe.read()
            val second = probe.read()
            if (second >= 0) probe.unread(second)
            if (first >= 0) probe.unread(first)
            val stream = if (encoding.equals("gzip", true) || first == 0x1f && second == 0x8b) {
                GZIPInputStream(probe)
            } else probe
            return stream.use { readBounded(it, MAX_DECODED_BYTES) }
        }
    }
}

@Serializable
private data class CatalogPayload(val version: Int, val categories: Map<String, String>)

private class LimitedInputStream(input: java.io.InputStream, private val maxBytes: Int) : java.io.FilterInputStream(input) {
    private var count = 0
    override fun read(): Int {
        val value = super.read()
        if (value >= 0 && ++count > maxBytes) throw IllegalArgumentException("Catalog transfer too large")
        return value
    }
    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        val value = super.read(buffer, offset, minOf(length, maxBytes - count + 1))
        if (value > 0) {
            count += value
            if (count > maxBytes) throw IllegalArgumentException("Catalog transfer too large")
        }
        return value
    }
}
