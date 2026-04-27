package io.payfree.common

import org.springframework.http.HttpStatus
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@Component
@RestControllerAdvice
internal class ExceptionHandlers {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidLoyaltyException(
        ex: InvalidLoyaltyException,
        request: ServerHttpRequest,
    ) = InvalidLoyaltyResponse(ex, request)

    class InvalidLoyaltyResponse(
        errorDescription: String?,
        invalidLoyaltyCodes: Collection<InvalidLoyaltyCode>,
        status: Int,
        uniqueRequestId: String,
        override val path: String,
    ) : ErrorResponse<Collection<InvalidLoyaltyCode>>(errorDescription, invalidLoyaltyCodes, status, uniqueRequestId) {
        override val errorType: String = "invalidLoyalty"

        constructor(exception: InvalidLoyaltyException, request: ServerHttpRequest) : this(
            exception.message,
            exception.invalidLoyaltyCodes,
            HttpStatus.BAD_REQUEST.value(),
            request.headers.getFirst("X-Request-ID") ?: request.headers.getFirst("x-request-id") ?: "unknown",
            request.path.toString(),
        )
    }
}