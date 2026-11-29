package com.queensgallery.repository.database

import com.queensgallery.repository.database.query.AdminQuery
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository

interface AdminRepository {
    fun countAll(): Int
    fun create(email: String, firstName: String, lastName: String, passwordHash: String): Int
}

@Repository
class AdminRepositoryImpl(private val jdbi: Jdbi) : AdminRepository {

    override fun countAll(): Int {
        return jdbi.withHandle<Int, Exception> { handle ->
            handle.createQuery(AdminQuery.COUNT_ALL)
                .mapTo<Int>()
                .one()
        }
    }

    /** The admin and their credentials, in one transaction. Returns the new id. */
    override fun create(email: String, firstName: String, lastName: String, passwordHash: String): Int {
        return jdbi.inTransaction<Int, Exception> { handle ->
            val adminId = handle.createQuery(AdminQuery.INSERT)
                .bind("email", email)
                .bind("firstName", firstName)
                .bind("lastName", lastName)
                .mapTo<Int>()
                .one()
            handle.createUpdate(AdminQuery.INSERT_AUTH)
                .bind("adminId", adminId)
                .bind("passwordHash", passwordHash)
                .execute()
            adminId
        }
    }
}
