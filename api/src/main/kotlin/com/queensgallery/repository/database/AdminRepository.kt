package com.queensgallery.repository.database

import com.queensgallery.model.entity.Admin
import com.queensgallery.model.entity.AdminAuth
import com.queensgallery.repository.database.query.AdminAuthQuery
import com.queensgallery.repository.database.query.AdminQuery
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository

interface AdminRepository {
    fun countAll(): Int
    fun create(email: String, firstName: String, lastName: String, passwordHash: String): Int
    fun readByEmail(email: String): Admin?
    fun readById(adminId: Int): Admin?
    fun readAuth(adminId: Int): AdminAuth?
    fun recordFailedLogin(adminId: Int, maxFailed: Int, lockMinutes: Int)
    fun recordSuccessfulLogin(adminId: Int)
    /** Also clears the must-change flag. */
    fun updatePassword(adminId: Int, passwordHash: String)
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

    override fun readByEmail(email: String): Admin? {
        return jdbi.withHandle<Admin?, Exception> { handle ->
            handle.createQuery(AdminQuery.READ_BY_EMAIL)
                .bind("email", email)
                .mapTo<Admin>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readById(adminId: Int): Admin? {
        return jdbi.withHandle<Admin?, Exception> { handle ->
            handle.createQuery(AdminQuery.READ_BY_ID)
                .bind("adminId", adminId)
                .mapTo<Admin>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readAuth(adminId: Int): AdminAuth? {
        return jdbi.withHandle<AdminAuth?, Exception> { handle ->
            handle.createQuery(AdminAuthQuery.READ_BY_ADMIN_ID)
                .bind("adminId", adminId)
                .mapTo<AdminAuth>()
                .findOne()
                .orElse(null)
        }
    }

    override fun recordFailedLogin(adminId: Int, maxFailed: Int, lockMinutes: Int) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(AdminAuthQuery.RECORD_FAILED_LOGIN)
                .bind("adminId", adminId)
                .bind("maxFailed", maxFailed)
                .bind("lockMinutes", lockMinutes)
                .execute()
        }
    }

    override fun recordSuccessfulLogin(adminId: Int) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(AdminAuthQuery.RECORD_SUCCESSFUL_LOGIN).bind("adminId", adminId).execute()
        }
    }

    override fun updatePassword(adminId: Int, passwordHash: String) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(AdminAuthQuery.UPDATE_PASSWORD)
                .bind("adminId", adminId)
                .bind("passwordHash", passwordHash)
                .execute()
        }
    }
}
