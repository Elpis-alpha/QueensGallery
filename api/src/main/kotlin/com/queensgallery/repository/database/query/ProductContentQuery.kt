package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object ProductContentQuery {
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}PRODUCT_CONTENT(
            productContentProductId,
            productContentName,
            productContentSortOrder,
            productContentMaker,
            productContentChecker,
            productContentStatus
        ) VALUES (
            :productContentProductId,
            :productContentName,
            COALESCE(:productContentSortOrder, 0),
            COALESCE(:productContentMaker, 'SYSTEM'),
            COALESCE(:productContentChecker, 'SYSTEM'),
            COALESCE(:productContentStatus, 'ACTIVE')
        )
    """

    /** Contents are replaced as a whole list on update: the old lines are soft-deleted first. */
    const val DELETE_BY_PRODUCT_ID = """
        UPDATE ${PrefixConstant.ENTITY}PRODUCT_CONTENT SET
            productContentStatus = 'DELETED',
            productContentUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE productContentProductId = :productId
        AND productContentStatus <> 'DELETED'
    """

    const val READ_BY_PRODUCT_IDS = """
        SELECT * FROM ${PrefixConstant.ENTITY}PRODUCT_CONTENT
        WHERE productContentProductId = ANY(:productIds)
        AND productContentStatus <> 'DELETED'
        ORDER BY productContentProductId, productContentSortOrder, productContentId
    """
}
