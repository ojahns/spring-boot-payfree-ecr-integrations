package io.payfree.common

import java.time.Instant

abstract class ErrorResponse<T>(
    val message: String?,
    val data: T? = null,
    val status: Int,
    val uniqueRequestId: String,
    val timestamp: Instant = Instant.now(),
) {
    abstract val errorType: String
    abstract val path: String
}