package com.queensgallery.service

import com.queensgallery.config.AdminProps
import com.queensgallery.repository.database.AdminRepository
import com.queensgallery.utility.bcryptHash
import com.queensgallery.utility.messaging.MailUtil
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import java.util.UUID

private val logger = KotlinLogging.logger {}

/**
 * Creates the first admin, once. Runs at startup and does nothing unless qg_admin has no rows at
 * all, so there is no public enrollment route to abuse. The account gets a generated temporary
 * password by email, and adminauthmustchangepassword is set for the project's own sign-in to honour.
 *
 * Config (Secrets Manager / local properties): admin.bootstrap.email, firstName, lastName.
 *
 * Never fails startup: a misconfiguration or a database hiccup is logged and retried on the next
 * cold start.
 */
@Component
class AdminBootstrapService(
    private val adminProps: AdminProps,
    private val adminRepository: AdminRepository,
    private val mailUtil: MailUtil,
) {

    @EventListener(ApplicationReadyEvent::class)
    fun onReady() {
        try {
            bootstrap()
        } catch (ex: Exception) {
            logger.error { "Admin bootstrap failed (will retry next start): ${ex.javaClass.simpleName}: ${ex.message}" }
        }
    }

    /** Returns true if it created the admin. */
    fun bootstrap(): Boolean {
        if (adminRepository.countAll() > 0) return false
        val config = adminProps.bootstrap
        if (config.email.isNullOrBlank()) {
            logger.warn { "No admin exists and admin.bootstrap.email is not set." }
            return false
        }
        val email = config.email.trim().lowercase()
        val firstName = config.firstName?.trim()?.takeIf { it.isNotEmpty() } ?: "Super"
        val lastName = config.lastName?.trim()?.takeIf { it.isNotEmpty() } ?: "Admin"
        val configured = config.password?.takeIf { it.isNotBlank() }
        val tempPassword = configured ?: UUID.randomUUID().toString()

        val adminId = try {
            adminRepository.create(email, firstName, lastName, tempPassword.bcryptHash())
        } catch (ex: Exception) {
            // Another cold start won the race (unique email index); nothing to do.
            if (adminRepository.countAll() > 0) return false
            throw ex
        }
        // A configured password was given to her directly; only a generated one needs emailing.
        if (configured == null) {
            mailUtil.sendEmail(
                email,
                "<p>Hello $firstName,</p><p>An admin account has been created for you. Your temporary password is:</p><p><b>$tempPassword</b></p>",
                "Your admin account",
            )
        }
        logger.info { "First admin created: adminId=$adminId" }
        return true
    }
}
