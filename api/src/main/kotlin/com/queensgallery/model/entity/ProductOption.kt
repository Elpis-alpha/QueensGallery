package com.queensgallery.model.entity

import java.math.BigDecimal

/** A size of a product and its price. */
data class ProductOption(
    var productOptionId: Int? = null,
    var productOptionProductId: Int? = null,
    var productOptionCode: String? = null,
    var productOptionLabel: String? = null,
    var productOptionPrice: BigDecimal? = null,
    var productOptionSortOrder: Int? = null,
    var productOptionMaker: String? = null,
    var productOptionChecker: String? = null,
    var productOptionStatus: String? = null,
    var productOptionCreatedAt: String? = null,
    var productOptionUpdatedAt: String? = null,
)
