package io.payfree.logging

import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.boot.actuate.endpoint.web.annotation.WebEndpoint
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody

@Component
@WebEndpoint(id = "requestlogger")
@Tag(name = "request-logger", description = "Request logger Controller.")
class RequestLoggerController(
    val configuration: RequestLoggerProperties,
) {

    @GetMapping
    fun get() = configuration

    @PutMapping
    fun update(@RequestBody new: RequestLoggerProperties) {
        configuration.apply {
            logBody = new.logBody
        }
    }
}