package com.queensgallery.repository.database.query

import com.queensgallery.utility.constant.PrefixConstant

object AuditTrailQuery {

    const val INSERT_LOG = """
        INSERT INTO ${PrefixConstant.ENTITY}AUDIT_LOG(
            auditloguserid,
            auditloguseremail,
            auditlogusertype,
            auditlogaction,
            auditlogrequest,
            auditlogresponse,
            auditlogmodule,
            auditlogipaddress,
            auditlogdeviceinformation,
            auditlogresponsecode,
            auditlogresponsemessage,
            auditlogstatus
        ) VALUES (
            :auditLogUserId,
            :auditLogUserEmail,
            :auditLogUserType,
            :auditLogAction,
            :auditLogRequest,
            :auditLogResponse,
            :auditLogModule,
            :auditLogIpAddress,
            :auditLogDeviceInformation,
            :auditLogResponseCode,
            :auditLogResponseMessage,
            COALESCE(:auditLogStatus, 'ACTIVE')
        )
    """
}
