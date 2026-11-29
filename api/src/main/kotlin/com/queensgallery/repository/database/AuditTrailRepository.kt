package com.queensgallery.repository.database

import com.queensgallery.model.entity.AuditLog
import com.queensgallery.repository.database.query.AuditTrailQuery
import org.jdbi.v3.core.Jdbi
import org.springframework.stereotype.Repository

interface AuditTrailRepository {
    fun createLog(auditLog: AuditLog): Long
}

@Repository
class AuditTrailRepositoryImpl(private val jdbi: Jdbi) : AuditTrailRepository {

    override fun createLog(auditLog: AuditLog): Long {
        return jdbi.withHandle<Long, Exception> { handle ->
            handle.createUpdate(AuditTrailQuery.INSERT_LOG)
                .bindBean(auditLog)
                .executeAndReturnGeneratedKeys("auditlogid")
                .mapTo(Long::class.java)
                .one()
        }
    }
}
