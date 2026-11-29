package com.queensgallery.model.request

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

/** A cart line. Only ids and the quantity: the price always comes from the database. */
data class OrderItemRequest(
    @field:NotNull(message = "productId is required")
    val productId: Int? = null,
    @field:NotNull(message = "productOptionId is required")
    val productOptionId: Int? = null,
    @field:Min(value = 1, message = "Quantity must be at least 1")
    @field:Max(value = 100, message = "For more than 100, contact the shop")
    val quantity: Int = 1,
)
