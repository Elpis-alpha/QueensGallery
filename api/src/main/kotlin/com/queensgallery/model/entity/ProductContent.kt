package com.queensgallery.model.entity

/** One line of what is inside a hamper. */
data class ProductContent(
    var productContentId: Int? = null,
    var productContentProductId: Int? = null,
    var productContentName: String? = null,
    var productContentSortOrder: Int? = null,
    var productContentMaker: String? = null,
    var productContentChecker: String? = null,
    var productContentStatus: String? = null,
    var productContentCreatedAt: String? = null,
    var productContentUpdatedAt: String? = null,
)
