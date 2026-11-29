package com.queensgallery.security

/**
 * The signed-in owner, put on the request by [OwnerAuthInterceptor] when a valid session token is sent.
 * Read it in a controller with `@RequestAttribute(CurrentAdmin.ATTRIBUTE, required = false) admin: CurrentAdmin?`.
 */
data class CurrentAdmin(
    val adminId: Int,
    val email: String,
    val mustChangePassword: Boolean,
    /** SHA-256 of the token this request came with, so "sign out" and "sign out other devices" know which one. */
    val tokenHash: String,
) {
    companion object {
        const val ATTRIBUTE = "currentAdmin"
    }
}
