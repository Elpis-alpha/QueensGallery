package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object AdminAuthQuery {
    const val READ_BY_ADMIN_ID = """
        SELECT *,
            COALESCE(adminAuthLockedUntil > (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos'), FALSE) AS adminAuthLocked
        FROM ${PrefixConstant.ENTITY}ADMIN_AUTH
        WHERE adminAuthAdminId = :adminId
    """

    /** Counts a wrong password; the one that reaches :maxFailed locks the account for :lockMinutes. */
    const val RECORD_FAILED_LOGIN = """
        UPDATE ${PrefixConstant.ENTITY}ADMIN_AUTH SET
            adminAuthFailedLogins = adminAuthFailedLogins + 1,
            adminAuthLockedUntil = CASE
                WHEN adminAuthFailedLogins + 1 >= :maxFailed
                THEN (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos') + make_interval(mins => :lockMinutes)
                ELSE adminAuthLockedUntil
            END,
            adminAuthUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE adminAuthAdminId = :adminId
    """

    const val RECORD_SUCCESSFUL_LOGIN = """
        UPDATE ${PrefixConstant.ENTITY}ADMIN_AUTH SET
            adminAuthFailedLogins = 0,
            adminAuthLockedUntil = NULL,
            adminAuthLastLoginAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos'),
            adminAuthUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE adminAuthAdminId = :adminId
    """

    const val UPDATE_PASSWORD = """
        UPDATE ${PrefixConstant.ENTITY}ADMIN_AUTH SET
            adminAuthPasswordHash = :passwordHash,
            adminAuthMustChangePassword = FALSE,
            adminAuthUpdatedAt = (CURRENT_TIMESTAMP AT TIME ZONE 'Africa/Lagos')
        WHERE adminAuthAdminId = :adminId
    """
}
