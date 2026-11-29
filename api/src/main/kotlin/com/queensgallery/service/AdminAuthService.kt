package com.queensgallery.service

import com.queensgallery.exception.BadRequestException
import com.queensgallery.exception.IncorrectPasswordException
import com.queensgallery.exception.UnauthorizedAccessException
import com.queensgallery.model.request.AdminLoginRequest
import com.queensgallery.model.request.AdminPasswordChangeRequest
import com.queensgallery.model.response.AdminLoginResponse
import com.queensgallery.model.response.AdminResponse
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.model.response.BaseResponse
import com.queensgallery.model.entity.Admin
import com.queensgallery.repository.database.AdminRepository
import com.queensgallery.repository.database.AdminSessionRepository
import com.queensgallery.security.CurrentAdmin
import com.queensgallery.utility.bcryptHash
import com.queensgallery.utility.bcryptValidate
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** The owner's sign-in: password, lockout, sessions (one per device), and changing the temporary password. */
@Service
class AdminAuthService(
    private val adminRepository: AdminRepository,
    private val adminSessionRepository: AdminSessionRepository,
) {
    private val logger = KotlinLogging.logger {}

    fun login(request: AdminLoginRequest, userAgent: String?): BaseDataResponse {
        // One message for an unknown email and a wrong password, so the form can't be used to find accounts.
        val wrong = "That email and password don't match."
        val admin = adminRepository.readByEmail(request.email.trim()) ?: throw IncorrectPasswordException(wrong)
        val adminId = admin.adminId!!
        val auth = adminRepository.readAuth(adminId) ?: throw IncorrectPasswordException(wrong)
        if (admin.adminStatus != "ACTIVE") throw UnauthorizedAccessException("This account is switched off.")
        if (auth.adminAuthLocked == true) throw UnauthorizedAccessException("Too many wrong passwords. Try again in $LOCK_MINUTES minutes.")

        if (!(request.password bcryptValidate auth.adminAuthPasswordHash)) {
            adminRepository.recordFailedLogin(adminId, MAX_FAILED_LOGINS, LOCK_MINUTES)
            logger.info { "Wrong password for adminId=$adminId" }
            throw IncorrectPasswordException(wrong)
        }

        adminRepository.recordSuccessfulLogin(adminId)
        val token = newToken()
        val session = adminSessionRepository.create(adminId, hash(token), SESSION_DAYS, userAgent)
        return BaseDataResponse(
            "00", "Signed in.",
            AdminLoginResponse(
                token = token,
                expiresAt = session.adminSessionExpiresAt,
                mustChangePassword = auth.adminAuthMustChangePassword == true,
                admin = admin.toResponse(),
            ),
        )
    }

    fun logout(admin: CurrentAdmin): BaseResponse {
        adminSessionRepository.end(admin.tokenHash)
        return BaseResponse("00", "Signed out.")
    }

    fun me(admin: CurrentAdmin): BaseDataResponse {
        val profile = adminRepository.readById(admin.adminId) ?: throw UnauthorizedAccessException("Please sign in again.")
        return BaseDataResponse("00", "Success", profile.toResponse())
    }

    /** Also signs out her other devices, so a leaked temporary password stops working everywhere. */
    fun changePassword(admin: CurrentAdmin, request: AdminPasswordChangeRequest): BaseResponse {
        val auth = adminRepository.readAuth(admin.adminId) ?: throw UnauthorizedAccessException("Please sign in again.")
        if (!(request.currentPassword bcryptValidate auth.adminAuthPasswordHash)) {
            throw IncorrectPasswordException("Your current password isn't right.")
        }
        if (request.newPassword == request.currentPassword) throw BadRequestException("Choose a password different from the current one.")
        if (request.newPassword.isBlank()) throw BadRequestException("Choose a new password.")
        adminRepository.updatePassword(admin.adminId, request.newPassword.bcryptHash())
        adminSessionRepository.endOthers(admin.adminId, admin.tokenHash)
        return BaseResponse("00", "Password changed.")
    }

    /** The signed-in owner for a session token, or null if it's unknown, ended, expired or her account is off. */
    fun authenticate(token: String): CurrentAdmin? {
        val tokenHash = hash(token)
        val session = adminSessionRepository.readActive(tokenHash) ?: return null
        val adminId = session.adminSessionAdminId ?: return null
        val admin = adminRepository.readById(adminId)?.takeIf { it.adminStatus == "ACTIVE" } ?: return null
        val auth = adminRepository.readAuth(adminId) ?: return null
        return CurrentAdmin(adminId, admin.adminEmail.orEmpty(), auth.adminAuthMustChangePassword == true, tokenHash)
    }

    private fun Admin.toResponse() = AdminResponse(adminId, adminEmail, adminFirstName, adminLastName)

    companion object {
        const val SESSION_DAYS = 30
        const val MAX_FAILED_LOGINS = 5
        const val LOCK_MINUTES = 15
        private val random = SecureRandom()

        /** 32 random bytes, URL-safe: what the browser keeps and sends as the Bearer token. */
        fun newToken(): String = ByteArray(32).also { random.nextBytes(it) }.let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }

        /** What the database keeps instead of the token. */
        fun hash(token: String): String =
            MessageDigest.getInstance("SHA-256").digest(token.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
