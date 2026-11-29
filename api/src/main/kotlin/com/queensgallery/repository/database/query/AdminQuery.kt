package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object AdminQuery {
    const val COUNT_ALL = "SELECT COUNT(*) FROM ${PrefixConstant.ENTITY}ADMIN"

    const val READ_BY_EMAIL = """
        SELECT * FROM ${PrefixConstant.ENTITY}ADMIN
        WHERE adminEmail = CAST(:email AS CITEXT)
    """

    const val READ_BY_ID = """
        SELECT * FROM ${PrefixConstant.ENTITY}ADMIN
        WHERE adminId = :adminId
    """

    const val INSERT = """
        INSERT INTO ${PrefixConstant.ENTITY}ADMIN (adminemail, adminfirstname, adminlastname)
        VALUES (:email, :firstName, :lastName)
        RETURNING adminid
    """

    const val INSERT_AUTH = """
        INSERT INTO ${PrefixConstant.ENTITY}ADMIN_AUTH (adminauthadminid, adminauthpasswordhash)
        VALUES (:adminId, :passwordHash)
    """
}
