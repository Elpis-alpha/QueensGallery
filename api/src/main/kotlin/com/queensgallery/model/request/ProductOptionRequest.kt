package com.queensgallery.model.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

/** A size of a product. Leave [code] out for a new size; send it back unchanged to edit an existing one. */
data class ProductOptionRequest(
    val code: String? = null,
    @field:NotBlank(message = "Every size needs a name")
    val label: String = "",
    @field:NotNull(message = "Every size needs a price")
    @field:DecimalMin(value = "0", message = "Prices can't be negative")
    val price: BigDecimal? = null,
)
