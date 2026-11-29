package com.queensgallery.model.entity

/** A cake or hamper. Sizes are [ProductOption]; hamper contents are [ProductContent]. */
data class Product(
    var productId: Int? = null,
    var productCode: String? = null,
    var productName: String? = null,
    var productCategory: String? = null,
    var productBlurb: String? = null,
    var productArt: String? = null,
    var productImageUrl: String? = null,
    var productVisible: Boolean? = null,
    var productMaker: String? = null,
    var productChecker: String? = null,
    var productStatus: String? = null,
    var productCreatedAt: String? = null,
    var productUpdatedAt: String? = null,
)
