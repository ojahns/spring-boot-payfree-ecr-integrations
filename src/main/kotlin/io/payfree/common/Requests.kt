package io.payfree.common

import kotlinx.coroutines.reactor.awaitSingle
import mu.KLogger
import reactor.core.publisher.Mono
import kotlin.time.measureTimedValue

fun <T : Any> Mono<T>.logRequest(log: KLogger, action: String, path: String): Mono<T> = this
    .doOnSubscribe { log.debug { "Started [$action] ($path)" } }
    .doOnSuccess { log.debug { "Finished [$action]".appendIf(log.isTraceEnabled, " with result: [${maskSensitiveData(it)}]") } }
    .doOnError { log.error("[$action] failed: $it") }

suspend fun <T : Any> Mono<T>.awaitSingleLoggingRequestDuration(log: KLogger, path: String): T =
    measureTimedValue { awaitSingle() }
        .also { log.trace { "Requesting [$path] took ${it.duration}" } }
        .value

private fun String.appendIf(condition: Boolean, suffix: String): String = if (condition) this + suffix else this

private fun maskSensitiveData(input: Any?): String = maskPassword(input.toString())

internal fun maskPassword(value: String): String {
    val regex = Regex("(password|secret)(\\s*)([:=])(\\s*)(\\S+)", RegexOption.IGNORE_CASE)
    return regex.replace(value) { matchResult ->
        val word = matchResult.groupValues[1]
        val space1 = matchResult.groupValues[2]
        val separator = matchResult.groupValues[3]
        val space2 = matchResult.groupValues[4]
        val sensitivePart = "****" + matchResult.groupValues[5].takeLast(3)
        word + space1 + separator + space2 + sensitivePart
    }
}