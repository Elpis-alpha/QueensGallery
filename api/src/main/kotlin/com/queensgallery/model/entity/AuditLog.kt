package com.queensgallery.model.entity

data class AuditLog(
    var auditLogId: Int? = null,
    var auditLogUserId: String? = null,
    var auditLogUserEmail: String? = null,
    var auditLogUserType: String? = null,
    var auditLogAction: String? = null,
    var auditLogRequest: String? = null,
    var auditLogResponse: String? = null,
    var auditLogModule: String? = null,
    var auditLogIpAddress: String? = null,
    var auditLogDeviceInformation: String? = null,
    var auditLogResponseCode: String? = null,
    var auditLogResponseMessage: String? = null,
    var auditLogStatus: String? = null,
    var auditLogCreatedAt: String? = null,
    var auditLogUpdatedAt: String? = null,
)
