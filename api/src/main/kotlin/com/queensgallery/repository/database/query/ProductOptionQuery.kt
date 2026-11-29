package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object ProductOptionQuery {
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}PRODUCT_OPTION(
            productOptionProductId,
            productOptionCode,
            productOptionLabel,
            productOptionPrice,
            productOptionSortOrder,
            productOptionMaker,
            productOptionChecker,
            productOptionStatus
        ) VALUES (
            :productOptionProductId,
            :productOptionCode,
            :productOptionLabel,
            :productOptionPrice,
            COALESCE(:productOptionSortOrder, 0),
            COALESCE(:productOptionMaker, 'SYSTEM'),
            COALESCE(:productOptionChecker, 'SYSTEM'),
            COALESCE(:productOptionStatus, 'ACTIVE')
        )
    """

    /** Updates a size in place, by its code, so its id (held in carts and old orders) stays the same. */
    const val UPDATE_BY_CODE = """
        UPDATE ${PrefixConstant.ENTITY}PRODUCT_OPTION SET
            productOptionLabel = :productOptionLabel,
            productOptionPrice = :productOptionPrice,
            productOptionSortOrder = COALESCE(:productOptionSortOrder, productOptionSortOrder),
            productOptionUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE productOptionProductId = :productOptionProductId
        AND productOptionCode = :productOptionCode
        AND productOptionStatus <> 'DELETED'
    """

    /** Soft-deletes the sizes of a product that are no longer in its list of codes. */
    const val DELETE_MISSING = """
        UPDATE ${PrefixConstant.ENTITY}PRODUCT_OPTION SET
            productOptionStatus = 'DELETED',
            productOptionUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE productOptionProductId = :productId
        AND productOptionStatus <> 'DELETED'
        AND NOT (CAST(productOptionCode AS TEXT) = ANY(:codes))
    """

    const val READ_BY_PRODUCT_IDS = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT_OPTION
        WHERE productOptionProductId = ANY(:productIds)
        AND productOptionStatus <> 'DELETED'
        ORDER BY productOptionProductId, productOptionSortOrder, productOptionId
    """

    const val READ_BY_IDS = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT_OPTION
        WHERE productOptionId = ANY(:productOptionIds)
        AND productOptionStatus <> 'DELETED'
    """
}
