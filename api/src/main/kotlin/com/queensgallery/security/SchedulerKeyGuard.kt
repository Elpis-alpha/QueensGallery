package com.queensgallery.security

import com.queensgallery.config.SchedulerProps
import com.queensgallery.exception.UnauthorizedAccessException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import java.security.MessageDigest

private val logger = KotlinLogging.logger {}

/**
 * Gate for routes an external scheduler (EventBridge) calls. They have no user, so they
 * authenticate with the shared secret `scheduler.key` in the [HEADER] header. Constant-time
 * compare; an unset key refuses every call.
 */
@Component
class SchedulerKeyGuard(private val props: SchedulerProps) {

    fun require(key: String?, route: String) {
        val expected = props.key?.takeIf { it.isNotBlank() }
        if (expected == null || key == null || !MessageDigest.isEqual(expected.toByteArray(), key.toByteArray())) {
            logger.warn { "Scheduler route refused ($route): ${if (expected == null) "scheduler.key not configured" else "bad or missing key"}" }
            throw UnauthorizedAccessException("Not allowed.")
        }
    }

    companion object {
        const val HEADER = "X-Dispatch-Key"
    }
}
