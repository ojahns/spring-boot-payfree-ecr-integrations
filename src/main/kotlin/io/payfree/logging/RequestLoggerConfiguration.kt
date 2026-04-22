package io.payfree.logging

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean


@AutoConfiguration
@EnableConfigurationProperties(RequestLoggerProperties::class)
class RequestLoggerConfiguration {
        @Bean
        fun requestLoggerController(properties: RequestLoggerProperties): RequestLoggerController {
            return RequestLoggerController(properties)
        }
}

@ConfigurationProperties(prefix = "logging.requests")
data class RequestLoggerProperties(
    var logBody: Boolean = false
)