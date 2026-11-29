package com.queensgallery.model.entity

/** How the owner signs in. Nothing from here goes in a response. */
data class AdminAuth(
    var adminAuthId: Int? = null,
    var adminAuthAdminId: Int? = null,
    var adminAuthPasswordHash: String? = null,
    var adminAuthMustChangePassword: Boolean? = null,
    var adminAuthFailedLogins: Int? = null,
    var adminAuthLockedUntil: String? = null,
    /** Not a column: worked out by the query against the database clock (lockeduntil is in the future). */
    var adminAuthLocked: Boolean? = null,
    var adminAuthLastLoginAt: String? = null,
    var adminAuthCreatedAt: String? = null,
    var adminAuthUpdatedAt: String? = null,
)
