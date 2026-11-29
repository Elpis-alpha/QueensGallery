package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object DeliveryBandQuery {
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}DELIVERY_BAND(
            deliveryBandUpToKm,
            deliveryBandFee,
            deliveryBandMaker,
            deliveryBandChecker,
            deliveryBandStatus
        ) VALUES (
            :deliveryBandUpToKm,
            :deliveryBandFee,
            COALESCE(:deliveryBandMaker, 'SYSTEM'),
            COALESCE(:deliveryBandChecker, 'SYSTEM'),
            COALESCE(:deliveryBandStatus, 'ACTIVE')
        )
    """

    /** Bands are replaced as a whole list from the settings page: the old ones are soft-deleted first. */
    const val DELETE_ALL = """
        UPDATE ${PrefixConstant.ENTITY}DELIVERY_BAND SET
            deliveryBandStatus = 'DELETED',
            deliveryBandUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE deliveryBandStatus <> 'DELETED'
    """

    const val READ_ALL = """
        SELECT * FROM ${PrefixConstant.ENTITY}DELIVERY_BAND
        WHERE deliveryBandStatus <> 'DELETED'
        ORDER BY deliveryBandUpToKm
    """
}
