package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object ProductQuery {
    /** Returns no row when the product code is already taken. */
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}PRODUCT(
            productCode,
            productName,
            productCategory,
            productBlurb,
            productArt,
            productImageUrl,
            productVisible,
            productMaker,
            productChecker,
            productStatus
        ) VALUES (
            :productCode,
            :productName,
            :productCategory,
            :productBlurb,
            COALESCE(:productArt, 'cake'),
            :productImageUrl,
            COALESCE(:productVisible, TRUE),
            COALESCE(:productMaker, 'SYSTEM'),
            COALESCE(:productChecker, 'SYSTEM'),
            COALESCE(:productStatus, 'ACTIVE')
        )
        ON CONFLICT (productCode) DO NOTHING
        RETURNING *
    """

    const val READ_BY_ID = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT
        WHERE productId = :productId
        AND productStatus <> 'DELETED'
    """

    const val READ_BY_IDS = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT
        WHERE productId = ANY(:productIds)
        AND productStatus <> 'DELETED'
    """

    const val READ_ALL = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT
        WHERE productStatus <> 'DELETED'
        ORDER BY productCategory, productId
    """

    /** The code never changes, so carts and old orders keep pointing at the same product. */
    const val UPDATE = """
        UPDATE ${PrefixConstant.ENTITY}PRODUCT SET
            productName = :productName,
            productCategory = :productCategory,
            productBlurb = :productBlurb,
            productArt = COALESCE(:productArt, productArt),
            productImageUrl = :productImageUrl,
            productVisible = COALESCE(:productVisible, productVisible),
            productUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE productId = :productId
        AND productStatus <> 'DELETED'
        RETURNING *
    """
}
