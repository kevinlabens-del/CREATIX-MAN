package com.creatix.man.data

import android.content.Context
import androidx.core.content.edit
import com.creatix.man.BuildConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class CatalogRepository(
    private val context: Context,
    private val parser: CatalogParser,
) {
    private val mutex = Mutex()
    private val preferences = context.getSharedPreferences("catalog_state", Context.MODE_PRIVATE)
    private val cacheDirectory = File(context.filesDir, "catalog-cache")
    private val cacheFile = File(cacheDirectory, "animations.json")
    private val _catalog = MutableStateFlow(CatalogSnapshot())

    val catalog: StateFlow<CatalogSnapshot> = _catalog.asStateFlow()

    suspend fun initialize() = mutex.withLock {
        if (_catalog.value.items.isNotEmpty()) return
        val local = loadBundled()
        val cached = loadCachedOrNull()
        _catalog.value = cached?.takeIf { it.catalogVersion >= local.catalogVersion } ?: local
    }

    suspend fun resolve(id: String): AnimationItem? {
        initialize()
        return _catalog.value.find(id)
    }

    suspend fun refreshIfStale(force: Boolean = false): CatalogRefreshResult {
        initialize()
        val lastCheck = preferences.getLong(KEY_LAST_CHECK, 0L)
        if (!force && System.currentTimeMillis() - lastCheck < REFRESH_INTERVAL_MS) {
            return CatalogRefreshResult.AlreadyFresh
        }

        return mutex.withLock {
            try {
                val text = downloadCatalog()
                val parsed = parser.parse(text, CatalogSource.REMOTE)
                persistValidated(text)
                preferences.edit { putLong(KEY_LAST_CHECK, System.currentTimeMillis()) }
                _catalog.value = parsed
                CatalogRefreshResult.Updated(parsed.catalogVersion, parsed.items.size)
            } catch (exception: Exception) {
                val message = exception.message ?: "Mise à jour du catalogue impossible"
                _catalog.value = _catalog.value.copy(errorMessage = message)
                CatalogRefreshResult.Failed(message)
            }
        }
    }

    private suspend fun loadBundled(): CatalogSnapshot = withContext(Dispatchers.IO) {
        val text = context.assets.open("animations.json").bufferedReader().use { it.readText() }
        parser.parse(text, CatalogSource.LOCAL)
    }

    private suspend fun loadCachedOrNull(): CatalogSnapshot? = withContext(Dispatchers.IO) {
        if (!cacheFile.isFile || cacheFile.length() > CatalogParser.MAX_CATALOG_BYTES) return@withContext null
        runCatching { parser.parse(cacheFile.readText(), CatalogSource.CACHE) }.getOrNull()
    }

    private suspend fun downloadCatalog(): String = withContext(Dispatchers.IO) {
        val url = URL(BuildConfig.CATALOG_URL)
        require(url.protocol == "https" && url.host == "raw.githubusercontent.com") {
            "Source de catalogue refusée"
        }
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
            requestMethod = "GET"
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "CREATIX-MAN/${BuildConfig.VERSION_NAME}")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw CatalogException("Serveur catalogue indisponible (${connection.responseCode})")
            }
            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > CatalogParser.MAX_CATALOG_BYTES) {
                        throw CatalogException("Catalogue distant trop volumineux")
                    }
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name())
            }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun persistValidated(text: String) = withContext(Dispatchers.IO) {
        cacheDirectory.mkdirs()
        val temporary = File(cacheDirectory, "animations.json.tmp")
        temporary.writeText(text)
        if (cacheFile.exists() && !cacheFile.delete()) {
            temporary.delete()
            throw CatalogException("Impossible de remplacer le cache")
        }
        if (!temporary.renameTo(cacheFile)) {
            temporary.delete()
            throw CatalogException("Impossible d'enregistrer le catalogue")
        }
    }

    companion object {
        private const val KEY_LAST_CHECK = "last_check"
        private const val REFRESH_INTERVAL_MS = 24L * 60L * 60L * 1_000L
    }
}
