package com.queensgallery.model.request

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/** The whole product as it should be: sizes are matched by code, contents replaced. */
data class ProductUpdateRequest(
    @field:NotNull(message = "productId is required")
    val productId: Int? = null,
    @field:NotBlank(message = "Product name is required")
    @field:Size(max = 80, message = "Keep the name under 80 characters")
    val name: String = "",
    @field:NotBlank(message = "Section is required")
    val category: String = "",
    @field:Size(max = 400, message = "Keep the description under 400 characters")
    val blurb: String? = null,
    @field:Pattern(regexp = "cake|hamper|basket", message = "Art must be cake, hamper or basket")
    val art: String? = null,
    val imageUrl: String? = null,
    val visible: Boolean = true,
    @field:NotEmpty(message = "Add at least one size and price")
    @field:Valid
    val options: List<ProductOptionRequest> = emptyList(),
    val contents: List<String> = emptyList(),
)
