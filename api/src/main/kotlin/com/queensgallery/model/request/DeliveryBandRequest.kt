package com.queensgallery.model.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class DeliveryBandRequest(
    @field:NotNull(message = "Every band needs a distance")
    @field:DecimalMin(value = "0.1", message = "Every band needs a distance above 0 km")
    val upToKm: BigDecimal? = null,
    @field:NotNull(message = "Every band needs a fee")
    @field:DecimalMin(value = "0", message = "Fees can't be negative")
    val fee: BigDecimal? = null,
)
