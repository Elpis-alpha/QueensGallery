package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object OrderItemQuery {
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}ORDER_ITEM(
            orderItemOrderId,
            orderItemProductId,
            orderItemProductOptionId,
            orderItemProductName,
            orderItemOptionLabel,
            orderItemPrice,
            orderItemQuantity,
            orderItemMaker,
            orderItemChecker,
            orderItemStatus
        ) VALUES (
            :orderItemOrderId,
            :orderItemProductId,
            :orderItemProductOptionId,
            :orderItemProductName,
            :orderItemOptionLabel,
            :orderItemPrice,
            :orderItemQuantity,
            COALESCE(:orderItemMaker, 'SYSTEM'),
            COALESCE(:orderItemChecker, 'SYSTEM'),
            COALESCE(:orderItemStatus, 'ACTIVE')
        )
    """

    const val READ_BY_ORDER_IDS = """
        SELECT * FROM ${PrefixConstant.ENTITY}ORDER_ITEM
        WHERE orderItemOrderId = ANY(:orderIds)
        ORDER BY orderItemOrderId, orderItemId
    """
}
