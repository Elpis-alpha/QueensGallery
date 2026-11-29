package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object AdminSessionQuery {
    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}ADMIN_SESSION(
            adminSessionAdminId,
            adminSessionTokenHash,
            adminSessionExpiresAt,
            adminSessionUserAgent
        ) VALUES (
            :adminId,
            :tokenHash,
            (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos') + make_interval(days => :days),
            :userAgent
        )
        RETURNING *
    """

    const val READ_ACTIVE_BY_TOKEN_HASH = """
        SELECT * FROM ${PrefixConstant.ENTITY}ADMIN_SESSION
        WHERE adminSessionTokenHash = :tokenHash
        AND adminSessionStatus = 'ACTIVE'
        AND adminSessionExpiresAt > (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
    """

    const val END_BY_TOKEN_HASH = """
        UPDATE ${PrefixConstant.ENTITY}ADMIN_SESSION SET
            adminSessionStatus = 'ENDED',
            adminSessionUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE adminSessionTokenHash = :tokenHash
        AND adminSessionStatus = 'ACTIVE'
    """

    /** Signs the owner out everywhere except the device she is on (after a password change). */
    const val END_OTHERS = """
        UPDATE ${PrefixConstant.ENTITY}ADMIN_SESSION SET
            adminSessionStatus = 'ENDED',
            adminSessionUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE adminSessionAdminId = :adminId
        AND adminSessionTokenHash <> :keepTokenHash
        AND adminSessionStatus = 'ACTIVE'
    """
}
