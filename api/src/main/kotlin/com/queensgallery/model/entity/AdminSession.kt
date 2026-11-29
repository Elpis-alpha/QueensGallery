package com.queensgallery.model.entity

/** One signed-in device. Holds the SHA-256 of the session token, never the token itself. */
data class AdminSession(
    var adminSessionId: Int? = null,
    var adminSessionAdminId: Int? = null,
    var adminSessionTokenHash: String? = null,
    var adminSessionExpiresAt: String? = null,
    var adminSessionUserAgent: String? = null,
    var adminSessionMaker: String? = null,
    var adminSessionChecker: String? = null,
    /** ACTIVE or ENDED. */
    var adminSessionStatus: String? = null,
    var adminSessionCreatedAt: String? = null,
    var adminSessionUpdatedAt: String? = null,
)
