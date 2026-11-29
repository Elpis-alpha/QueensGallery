package com.queensgallery.model.response

/** What the admin pages see of the owner. Nothing from AdminAuth belongs here. */
data class AdminResponse(
    val adminId: Int? = null,
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
)

data class AdminLoginResponse(
    /** Send as `Authorization: Bearer <token>` on owner routes. Shown once; the server keeps only its hash. */
    val token: String,
    val expiresAt: String? = null,
    /** True while she still has the temporary password: only "change password", "me" and "sign out" work. */
    val mustChangePassword: Boolean,
    val admin: AdminResponse,
)
