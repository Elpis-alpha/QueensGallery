package com.queensgallery.model.response

import java.math.BigDecimal

data class ProductResponse(
    val productId: Int? = null,
    val code: String? = null,
    val name: String? = null,
    val category: String? = null,
    val blurb: String? = null,
    val art: String? = null,
    val imageUrl: String? = null,
    val visible: Boolean? = null,
    val options: List<ProductOptionResponse> = emptyList(),
    val contents: List<String> = emptyList(),
)

data class ProductOptionResponse(
    val productOptionId: Int? = null,
    val code: String? = null,
    val label: String? = null,
    val price: BigDecimal? = null,
)
