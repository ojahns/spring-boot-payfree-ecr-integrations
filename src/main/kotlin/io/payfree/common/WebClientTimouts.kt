package io.payfree.common

import java.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

data class WebClientTimeouts(
    val connectSeconds: Int = 10,
    val readSeconds: Int = 10,
    val writeSeconds: Int = 10,
    val responseSeconds: Int = 10,
    val pendingAcquireSeconds: Int = 10,
) {
    val connectMillis : Int get() = connectSeconds.seconds.inWholeMilliseconds.toInt()
    val response : Duration get() = responseSeconds.seconds.toJavaDuration()
    val pendingAcquire : Duration get() = pendingAcquireSeconds.seconds.toJavaDuration()
}