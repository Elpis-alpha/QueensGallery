package com.queensgallery.repository.database

import com.queensgallery.model.entity.AdminSession
import com.queensgallery.repository.database.query.AdminSessionQuery
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository

/** The owner's signed-in devices. Tokens are looked up by their SHA-256 hash only. */
interface AdminSessionRepository {
    fun create(adminId: Int, tokenHash: String, days: Int, userAgent: String?): AdminSession
    /** Null = no such session, or it has ended or expired. */
    fun readActive(tokenHash: String): AdminSession?
    fun end(tokenHash: String)
    fun endOthers(adminId: Int, keepTokenHash: String)
}

@Repository
class AdminSessionRepositoryImpl(private val jdbi: Jdbi) : AdminSessionRepository {

    override fun create(adminId: Int, tokenHash: String, days: Int, userAgent: String?): AdminSession {
        return jdbi.withHandle<AdminSession, Exception> { handle ->
            handle.createQuery(AdminSessionQuery.INSERT)
                .bind("adminId", adminId)
                .bind("tokenHash", tokenHash)
                .bind("days", days)
                .bind("userAgent", userAgent?.take(300))
                .mapTo<AdminSession>()
                .one()
        }
    }

    override fun readActive(tokenHash: String): AdminSession? {
        return jdbi.withHandle<AdminSession?, Exception> { handle ->
            handle.createQuery(AdminSessionQuery.READ_ACTIVE_BY_TOKEN_HASH)
                .bind("tokenHash", tokenHash)
                .mapTo<AdminSession>()
                .findOne()
                .orElse(null)
        }
    }

    override fun end(tokenHash: String) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(AdminSessionQuery.END_BY_TOKEN_HASH).bind("tokenHash", tokenHash).execute()
        }
    }

    override fun endOthers(adminId: Int, keepTokenHash: String) {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate(AdminSessionQuery.END_OTHERS)
                .bind("adminId", adminId)
                .bind("keepTokenHash", keepTokenHash)
                .execute()
        }
    }
}
