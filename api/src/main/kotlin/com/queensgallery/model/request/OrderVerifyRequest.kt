package com.queensgallery.model.request

import jakarta.validation.constraints.NotBlank

/** Sent by the confirmation page with the reference Paystack adds to the callback URL. */
data class OrderVerifyRequest(
    @field:NotBlank(message = "reference is required")
    val reference: String = "",
)
