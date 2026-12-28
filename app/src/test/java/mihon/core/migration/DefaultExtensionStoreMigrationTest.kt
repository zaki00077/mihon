package mihon.core.migration

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import mihon.core.migration.migrations.DefaultExtensionStoreMigration
import mihon.core.migration.migrations.ensureDefaultExtensionStore
import mihon.core.migration.migrations.isKeiyoushiStoreUrl
import mihon.domain.extension.model.ExtensionStore
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.IOException

class DefaultExtensionStoreMigrationTest {

    @Test
    fun `inserts Keiyoushi store once on first launch`() = runTest {
        var initialized = false
        val inserted = mutableListOf<String>()

        val result = ensureDefaultExtensionStore(
            isInitialized = { initialized },
            markInitialized = { initialized = true },
            getExistingStores = { emptyList() },
            insertStore = {
                inserted.add(it)
                Result.success(Unit)
            },
        )

        result shouldBe true
        initialized shouldBe true
        inserted shouldBe listOf(DefaultExtensionStoreMigration.KEIYOUSHI_INDEX_URL)
    }

    @Test
    fun `does not re-add Keiyoushi after initialization even if user removed it`() = runTest {
        var insertCalls = 0

        val result = ensureDefaultExtensionStore(
            isInitialized = { true },
            markInitialized = { error("Should not mark again") },
            getExistingStores = { emptyList() },
            insertStore = {
                insertCalls += 1
                Result.success(Unit)
            },
        )

        result shouldBe false
        insertCalls shouldBe 0
    }

    @Test
    fun `preserves existing user repos and adds Keiyoushi when missing`() = runTest {
        var initialized = false
        val inserted = mutableListOf<String>()
        val userStore = fakeStore("https://example.org/extensions/index.pb")

        val result = ensureDefaultExtensionStore(
            isInitialized = { initialized },
            markInitialized = { initialized = true },
            getExistingStores = { listOf(userStore) },
            insertStore = {
                inserted.add(it)
                Result.success(Unit)
            },
        )

        result shouldBe true
        initialized shouldBe true
        inserted shouldBe listOf(DefaultExtensionStoreMigration.KEIYOUSHI_INDEX_URL)
    }

    @Test
    fun `does not duplicate when Keiyoushi store already exists under raw or github URL`() = runTest {
        var initialized = false
        var insertCalls = 0
        val existingKeiyoushi = fakeStore("https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.json")

        val result = ensureDefaultExtensionStore(
            isInitialized = { initialized },
            markInitialized = { initialized = true },
            getExistingStores = { listOf(existingKeiyoushi) },
            insertStore = {
                insertCalls += 1
                Result.success(Unit)
            },
        )

        result shouldBe false
        initialized shouldBe true
        insertCalls shouldBe 0
    }

    @Test
    fun `leaves flag unset on network failure so next launch retries`() = runTest {
        var initialized = false

        val result = ensureDefaultExtensionStore(
            isInitialized = { initialized },
            markInitialized = { initialized = true },
            getExistingStores = { emptyList() },
            insertStore = { Result.failure(IOException("offline")) },
        )

        result shouldBe false
        initialized shouldBe false
    }

    @Test
    fun `rethrows cancellation exception`() = runTest {
        assertThrows<CancellationException> {
            ensureDefaultExtensionStore(
                isInitialized = { false },
                markInitialized = { error("Should not mark on cancel") },
                getExistingStores = { emptyList() },
                insertStore = { throw CancellationException("cancelled") },
            )
        }
    }

    @Test
    fun `recognizes Keiyoushi URL variants case-insensitively`() {
        isKeiyoushiStoreUrl("https://github.com/keiyoushi/extensions/raw/repo/index.pb") shouldBe true
        isKeiyoushiStoreUrl("https://raw.githubusercontent.com/Keiyoushi/Extensions/repo/index.json") shouldBe true
        isKeiyoushiStoreUrl("https://example.org/keiyoushi-mirror/index.pb") shouldBe false
    }

    private fun fakeStore(indexUrl: String) = ExtensionStore(
        indexUrl = indexUrl,
        name = "Test Store",
        badgeLabel = "TST",
        signingKey = "abc",
        contact = ExtensionStore.Contact(website = indexUrl, discord = null),
        isLegacy = false,
        extensionListUrl = null,
        iconUrl = null,
    )
}
