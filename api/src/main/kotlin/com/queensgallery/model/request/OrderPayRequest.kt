package com.queensgallery.model.request

import jakarta.validation.constraints.NotBlank

/** Try paying again for an order still awaiting payment (e.g. the buyer closed Paystack's page). */
data class OrderPayRequest(
    @field:NotBlank(message = "orderRef is required")
    val orderRef: String = "",
)
