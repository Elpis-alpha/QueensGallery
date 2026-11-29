package com.queensgallery.controller

import io.swagger.v3.oas.annotations.Hidden
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * For Docker's healthcheck and a quick look from the server: is the app up and can it reach the database?
 * No /{stage} prefix, and skipped by the audit log (StageEnforcementFilter and RequestResponseLoggingFilter
 * both exclude /health), so a check every 30 seconds doesn't fill qg_audit_log.
 */
@Hidden
@RestController
class HealthController(private val jdbi: Jdbi) {

    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, String>> {
        val database = try {
            jdbi.withHandle<Int, Exception> { it.createQuery("SELECT 1").mapTo<Int>().one() }
            "UP"
        } catch (_: Exception) {
            "DOWN"
        }
        val body = mapOf("status" to if (database == "UP") "UP" else "DEGRADED", "database" to database)
        return if (database == "UP") ResponseEntity.ok(body) else ResponseEntity.status(503).body(body)
    }
}
