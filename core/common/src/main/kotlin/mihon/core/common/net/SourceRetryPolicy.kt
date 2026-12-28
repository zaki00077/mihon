package mihon.core.common.net

import eu.kanade.tachiyomi.network.HttpException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

/**
 * Classifies whether a network or source error is likely transient and worth retrying.
 * Never retries cancellation, client errors (except 429 rate-limit), or TLS certificate errors.
 */
fun isTransientNetworkError(throwable: Throwable): Boolean = when (throwable) {
    is CancellationException -> false
    is SSLException -> false
    is HttpException -> throwable.code == 429 || throwable.code in 500..504
    is SocketTimeoutException,
    is ConnectException,
    is SocketException,
    is InterruptedIOException,
    -> true
    else -> false
}

/**
 * Executes [block] with bounded exponential backoff retries for transient failures.
 * Always rethrows [CancellationException] immediately.
 */
suspend fun <T> withTransientRetry(
    maxRetries: Int = 2,
    initialDelayMs: Long = 350L,
    maxDelayMs: Long = 2_000L,
    shouldRetry: (Throwable) -> Boolean = ::isTransientNetworkError,
    delayFn: suspend (Long) -> Unit = { delay(it) },
    block: suspend () -> T,
): T {
    require(maxRetries >= 0) { "maxRetries must be >= 0" }
    var attempt = 0
    var currentDelayMs = initialDelayMs.coerceAtLeast(0L)
    while (true) {
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (attempt >= maxRetries || !shouldRetry(e)) {
                throw e
            }
            if (currentDelayMs > 0L) {
                delayFn(currentDelayMs)
            }
            currentDelayMs = (currentDelayMs * 2L).coerceAtMost(maxDelayMs)
            attempt += 1
        }
    }
}
