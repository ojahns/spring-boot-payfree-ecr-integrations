package io.payfree.common

import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.MapperFeature
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.jacksonMapperBuilder


/**
 * This [ObjectMapper] is configured the same way as documented by
 * [spring-boot](https://docs.spring.io/spring-boot/docs/2.3.4.RELEASE/reference/htmlsingle/#howto-customize-the-jackson-objectmapper).
 *
 * Defining it here allows to get an identical configured mapper without the need
 * to inject it (which makes UnitTests and extension-methods easier).
 */
fun payfreeObjectMapper(): ObjectMapper = jacksonMapperBuilder()
    .disable(MapperFeature.DEFAULT_VIEW_INCLUSION)
    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
    .findAndAddModules()
    .build()
