package mihon.core.migration.migrations

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import eu.kanade.domain.source.service.SourcePreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import mihon.core.migration.Migration
import mihon.core.migration.MigrationContext
import mihon.domain.extension.model.ExtensionStore
import mihon.domain.extension.repository.ExtensionStoreRepository
import tachiyomi.core.common.util.system.logcat

/**
 * Registers the official Keiyoushi extension store once on first launch.
 *
 * Uses `index.pb` because Keiyoushi removed the legacy `index.min.json` and `repo.json` endpoints.
 * Leaves the initialized flag unset on failure so an offline first launch retries next time.
 */
@Inject
@ContributesIntoSet(AppScope::class)
class DefaultExtensionStoreMigration(
    private val sourcePreferences: SourcePreferences,
    private val repository: ExtensionStoreRepository,
) : Migration {
    override val version: Float = Migration.ALWAYS

    override suspend fun invoke(migrationContext: MigrationContext): Boolean = withContext(Dispatchers.IO) {
        ensureDefaultExtensionStore(
            isInitialized = { sourcePreferences.defaultExtensionStoreInitialized.get() },
            markInitialized = { sourcePreferences.defaultExtensionStoreInitialized.set(true) },
            getExistingStores = repository::getAll,
            insertStore = repository::insert,
            onError = { error ->
                this@DefaultExtensionStoreMigration.logcat(LogPriority.ERROR, error) {
                    "Failed to initialize default extension store '$KEIYOUSHI_INDEX_URL'"
                }
            },
        )
    }

    companion object {
        const val KEIYOUSHI_INDEX_URL = "https://github.com/keiyoushi/extensions/raw/repo/index.pb"
    }
}

internal fun isKeiyoushiStoreUrl(url: String): Boolean {
    val normalized = url.lowercase()
    return normalized.contains("github.com/keiyoushi/extensions/") ||
        normalized.contains("raw.githubusercontent.com/keiyoushi/extensions/")
}

internal suspend fun ensureDefaultExtensionStore(
    indexUrl: String = DefaultExtensionStoreMigration.KEIYOUSHI_INDEX_URL,
    isInitialized: () -> Boolean,
    markInitialized: () -> Unit,
    getExistingStores: suspend () -> List<ExtensionStore>,
    insertStore: suspend (String) -> Result<Unit>,
    onError: (Throwable) -> Unit = {},
): Boolean {
    if (isInitialized()) return false

    val existingStores = getExistingStores()
    if (existingStores.any { isKeiyoushiStoreUrl(it.indexUrl) }) {
        markInitialized()
        return false
    }

    return try {
        insertStore(indexUrl)
            .onSuccess { markInitialized() }
            .onFailure(onError)
            .isSuccess
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onError(e)
        false
    }
}
