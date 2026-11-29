package com.queensgallery.model.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

/** The owner moving an order on, e.g. to OUT_FOR_DELIVERY. */
data class OrderUpdateRequest(
    @field:NotNull(message = "orderId is required")
    val orderId: Int? = null,
    @field:NotBlank(message = "status is required")
    val status: String = "",
)
