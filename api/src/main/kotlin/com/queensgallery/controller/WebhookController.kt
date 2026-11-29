package com.queensgallery.controller

import com.queensgallery.service.PaymentService
import io.swagger.v3.oas.annotations.Hidden
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Called by Paystack, not the website, so it has no /{stage} prefix (StageEnforcementFilter skips /webhook).
 * Set the URL in the Paystack dashboard: Settings, API Keys & Webhooks.
 */
@Hidden
@RestController
@RequestMapping("/webhook")
class WebhookController(private val paymentService: PaymentService) {

    /** The raw bytes are needed: the signature is over the body exactly as Paystack sent it. */
    @PostMapping("/paystack")
    fun paystack(
        @RequestBody body: ByteArray,
        @RequestHeader("x-paystack-signature", required = false) signature: String?,
    ): ResponseEntity<Void> {
        return if (paymentService.handleWebhook(body, signature)) ResponseEntity.ok().build() else ResponseEntity.status(401).build()
    }
}
