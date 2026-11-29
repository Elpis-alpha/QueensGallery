package com.queensgallery.model.entity

import java.math.BigDecimal

/** A line of an order. Name, size and price are copies taken when the order was placed. */
data class OrderItem(
    var orderItemId: Int? = null,
    var orderItemOrderId: Int? = null,
    var orderItemProductId: Int? = null,
    var orderItemProductOptionId: Int? = null,
    var orderItemProductName: String? = null,
    var orderItemOptionLabel: String? = null,
    var orderItemPrice: BigDecimal? = null,
    var orderItemQuantity: Int? = null,
    var orderItemMaker: String? = null,
    var orderItemChecker: String? = null,
    var orderItemStatus: String? = null,
    var orderItemCreatedAt: String? = null,
    var orderItemUpdatedAt: String? = null,
)
