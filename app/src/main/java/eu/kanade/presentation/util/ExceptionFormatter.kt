package eu.kanade.presentation.util

import android.content.Context
import eu.kanade.tachiyomi.network.HttpException
import eu.kanade.tachiyomi.util.system.isOnline
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.data.source.NoResultsException
import tachiyomi.domain.source.model.SourceNotInstalledException
import tachiyomi.i18n.MR
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

context(context: Context)
val Throwable.formattedMessage: String
    get() {
        when (this) {
            is HttpException -> return when (code) {
                403 -> context.stringResource(MR.strings.exception_http_forbidden)
                404 -> context.stringResource(MR.strings.exception_http_not_found)
                429 -> context.stringResource(MR.strings.exception_http_rate_limited)
                in 500..599 -> context.stringResource(MR.strings.exception_http_server, code)
                else -> context.stringResource(MR.strings.exception_http, code)
            }
            is UnknownHostException -> {
                return if (!context.isOnline()) {
                    context.stringResource(MR.strings.exception_offline)
                } else {
                    context.stringResource(MR.strings.exception_unknown_host, message ?: "")
                }
            }
            is SocketTimeoutException -> return context.stringResource(MR.strings.exception_timeout)
            is SSLException -> return context.stringResource(MR.strings.exception_ssl)
            is NoResultsException -> return context.stringResource(MR.strings.no_results_found)
            is SourceNotInstalledException -> return context.stringResource(MR.strings.loader_not_implemented_error)
        }
        return when (val className = this::class.simpleName) {
            "Exception", "IOException" -> message ?: className
            else -> "$className: $message"
        }
    }

/**
 * Formats [this] with the originating [sourceName] so users know which source failed.
 */
context(context: Context)
fun Throwable.formatWithSource(sourceName: String?): String {
    val base = formattedMessage
    if (sourceName.isNullOrBlank() || this is NoResultsException) return base
    return context.stringResource(MR.strings.exception_source_context, sourceName, base)
}
