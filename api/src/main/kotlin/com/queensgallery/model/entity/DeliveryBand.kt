package com.queensgallery.model.entity

import java.math.BigDecimal

/** A pin within [deliveryBandUpToKm] of the shop pays [deliveryBandFee]. */
data class DeliveryBand(
    var deliveryBandId: Int? = null,
    var deliveryBandUpToKm: BigDecimal? = null,
    var deliveryBandFee: BigDecimal? = null,
    var deliveryBandMaker: String? = null,
    var deliveryBandChecker: String? = null,
    var deliveryBandStatus: String? = null,
    var deliveryBandCreatedAt: String? = null,
    var deliveryBandUpdatedAt: String? = null,
)
