package com.queensgallery.utility.constant

/** The values of qg_order.orderstatus (see its check constraint in V8). */
object OrderStatus {
    const val AWAITING_PAYMENT = "AWAITING_PAYMENT"
    const val PAID = "PAID"
    const val OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY"
    const val DELIVERED = "DELIVERED"
    const val READY_FOR_PICKUP = "READY_FOR_PICKUP"
    const val COLLECTED = "COLLECTED"
    const val CANCELLED = "CANCELLED"

    /** The owner's next steps for an order. PAID is set by the payment, never by hand. */
    private val NEXT = mapOf(
        Fulfilment.DELIVERY to mapOf(
            PAID to setOf(OUT_FOR_DELIVERY, CANCELLED),
            OUT_FOR_DELIVERY to setOf(DELIVERED),
            AWAITING_PAYMENT to setOf(CANCELLED),
        ),
        Fulfilment.PICKUP to mapOf(
            PAID to setOf(READY_FOR_PICKUP, CANCELLED),
            READY_FOR_PICKUP to setOf(COLLECTED),
            AWAITING_PAYMENT to setOf(CANCELLED),
        ),
    )

    fun canMove(fulfilment: String?, from: String?, to: String): Boolean =
        NEXT[fulfilment]?.get(from)?.contains(to) == true
}

/** The values of qg_order.orderfulfilment. */
object Fulfilment {
    const val DELIVERY = "DELIVERY"
    const val PICKUP = "PICKUP"
}
