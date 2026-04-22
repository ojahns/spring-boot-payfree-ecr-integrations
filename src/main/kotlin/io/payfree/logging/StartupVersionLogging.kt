package io.payfree.logging

import mu.KotlinLogging
import org.springframework.boot.info.BuildProperties
import org.springframework.context.ApplicationListener
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.stereotype.Component

@Component
class StartupVersionLogging(
    private val buildProperties: BuildProperties
) : ApplicationListener<ContextRefreshedEvent> {
    private val log = KotlinLogging.logger {}

    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        log.info { "Application [${buildProperties.name}] started with version [${buildProperties.version}] at [${buildProperties.time}]." }
    }
}