package io.payfree.logging

import io.payfree.common.payfreeObjectMapper
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.reactor.asFlux
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import mu.KotlinLogging
import org.slf4j.MDC
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.MediaType
import org.springframework.http.server.RequestPath
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.http.server.reactive.SslInfo
import org.springframework.stereotype.Component
import org.springframework.util.MultiValueMap
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import org.springframework.web.server.awaitSession
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.net.InetSocketAddress

@Component
class RequestLogger(private val configuration: RequestLoggerProperties) : WebFilter {
    private val log = KotlinLogging.logger {}
    private val jsonMapper = payfreeObjectMapper()

    private val loggingScope = CoroutineScope(Dispatchers.IO) + SupervisorJob()

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val path = exchange.request.path
        if (path.isExcludedFromLogging())
            return chain.filter(exchange)

        // To allow reading the request body non-destructively
        val request =
            if (exchange.request.headers.contentType?.includes(MediaType.APPLICATION_JSON) == true)
                MultipleReadHttpRequest(exchange.request)
            else
                exchange.request

        loggingScope.launch {

            val loggingInfo = request.asLogInfo(
                exchange.awaitSession().id,
                configuration.logBody
            )

            // log request-details as structured json for improved filtering
            MDC.put("request", jsonMapper.writeValueAsString(loggingInfo))

            log.info { loggingInfo.message() }

            MDC.remove("request")
        }
        return chain.filter(exchange.mutate().request(request).build())
    }

    private fun RequestPath.isExcludedFromLogging(): Boolean {
        val path = toString()
        return path.contains("actuator")
                || path.contains("swagger")
                || path.contains("docs")
                || path.contains("favicon")
    }

    private suspend fun ServerHttpRequest.asLogInfo(
        sessionId: String,
        includeBody: Boolean
    ): HttpRequestLoggingInfo {

        val internalHeaders = headers
            .headerNames()
            .associateWith { headers.getValuesAsList(it) }
            .toMap()

        fun header(key: String) = internalHeaders[key.lowercase()]?.first()

        val body = this.body(includeBody)

        return HttpRequestLoggingInfo(
            allHeaders = internalHeaders,
            content = body,
            requestMethod = method.name(),
            path = path.toString(),
            queryParams = queryParams,
            sessionId = sessionId,
            requestUrl = uri.toString(),
            requestSize = headers.contentLength.toString(),
            userAgent = header("user-agent"),
            remoteIp = remoteAddress?.toString(),
            serverIp = headers.host?.toString(),
            protocol = header("x-forwarded-proto"),
        )
    }

    private suspend fun ServerHttpRequest.body(includeBody: Boolean): HttpRequestLoggingInfo.RequestBody {
        if (!includeBody) return HttpRequestLoggingInfo.BodyNotRecorded

        if (this !is MultipleReadHttpRequest) {
            if (headers.contentLength <= 0)
                return HttpRequestLoggingInfo.EmptyBody
            return HttpRequestLoggingInfo.IncompatibleBody(headers.contentType?.toString())
        }

        val content = DataBufferUtils.join(body)
            .map { buffer ->
                buffer.toString(Charsets.UTF_8)
            }
            .awaitSingleOrNull()
            ?: return HttpRequestLoggingInfo.EmptyBody
        return HttpRequestLoggingInfo.JsonBody(content)
    }
}

private class MultipleReadHttpRequest(private val request: ServerHttpRequest) : ServerHttpRequest by request {

    private val cachedContent = runBlocking { request.body.collectList().awaitSingle() }

    override fun getBody(): Flux<DataBuffer> = cachedContent.asFlow().asFlux()

    override fun getLocalAddress(): InetSocketAddress? = request.localAddress
    override fun getRemoteAddress(): InetSocketAddress? = request.remoteAddress
    override fun getSslInfo(): SslInfo? = request.sslInfo
    override fun mutate(): ServerHttpRequest.Builder = request.mutate()
}

data class HttpRequestLoggingInfo(
    val allHeaders: Map<String, List<String>?>,
    val content: RequestBody,
    val requestMethod: String? = null,
    val path: String? = null,
    val queryParams: MultiValueMap<String, String>? = null,
    val sessionId: String? = null,
    val requestUrl: String? = null,
    val requestSize: String? = null,
    val userAgent: String? = null,
    val remoteIp: String? = null,
    val serverIp: String? = null,
    val protocol: String? = null,
) {
    sealed interface RequestBody
    class IncompatibleBody(val contentType: String?) : RequestBody
    class JsonBody(val content: String) : RequestBody
    data object EmptyBody : RequestBody
    data object BodyNotRecorded : RequestBody

    fun message() = "$requestMethod ${path}${params()}" + when (content) {
        is JsonBody -> ": [${content.content}]"
        is IncompatibleBody -> ": [${content.contentType}]"
        else -> ""
    }

    private fun params() = queryParams
        ?.map { "${it.key}=${it.value}" }
        ?.joinToString(separator = "&")
        ?.let { if (it != "") "?$it" else it } ?: ""
}