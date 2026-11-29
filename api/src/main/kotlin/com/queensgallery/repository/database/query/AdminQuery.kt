package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object AdminQuery {
    const val COUNT_ALL = "SELECT COUNT(*) FROM ${PrefixConstant.ENTITY}ADMIN"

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
