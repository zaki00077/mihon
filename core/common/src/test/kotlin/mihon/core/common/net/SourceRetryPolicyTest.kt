package mihon.core.common.net

import eu.kanade.tachiyomi.network.HttpException
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLHandshakeException

class SourceRetryPolicyTest {

    @Test
    fun `classifies transient network and server errors correctly`() {
        isTransientNetworkError(SocketTimeoutException("timeout")) shouldBe true
        isTransientNetworkError(ConnectException("refused")) shouldBe true
        isTransientNetworkError(InterruptedIOException("interrupted")) shouldBe true
        isTransientNetworkError(HttpException(429)) shouldBe true
        isTransientNetworkError(HttpException(500)) shouldBe true
        isTransientNetworkError(HttpException(503)) shouldBe true
    }

    @Test
    fun `does not classify permanent client ssl or cancellation errors as transient`() {
        isTransientNetworkError(HttpException(400)) shouldBe false
        isTransientNetworkError(HttpException(403)) shouldBe false
        isTransientNetworkError(HttpException(404)) shouldBe false
        isTransientNetworkError(SSLHandshakeException("cert")) shouldBe false
        isTransientNetworkError(CancellationException("cancelled")) shouldBe false
        isTransientNetworkError(IllegalArgumentException("bad input")) shouldBe false
    }

    @Test
    fun `retries transient failure with exponential backoff and returns success`() = runTest {
        var attempts = 0
        val delays = mutableListOf<Long>()

        val result = withTransientRetry(
            maxRetries = 2,
            initialDelayMs = 100L,
            maxDelayMs = 500L,
            delayFn = { delays.add(it) },
        ) {
            attempts += 1
            if (attempts < 3) throw SocketTimeoutException("transient")
            "ok"
        }

        result shouldBe "ok"
        attempts shouldBe 3
        delays shouldBe listOf(100L, 200L)
    }

    @Test
    fun `does not retry non-transient error`() = runTest {
        var attempts = 0

        assertThrows<HttpException> {
            withTransientRetry(maxRetries = 3, initialDelayMs = 10L, delayFn = {}) {
                attempts += 1
                throw HttpException(404)
            }
        }

        attempts shouldBe 1
    }

    @Test
    fun `rethrows cancellation immediately without retrying`() = runTest {
        var attempts = 0

        assertThrows<CancellationException> {
            withTransientRetry(maxRetries = 3, initialDelayMs = 10L, delayFn = {}) {
                attempts += 1
                throw CancellationException("stop")
            }
        }

        attempts shouldBe 1
    }
}
