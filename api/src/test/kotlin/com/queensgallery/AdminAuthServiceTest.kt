package com.queensgallery

import com.queensgallery.exception.BadRequestException
import com.queensgallery.exception.IncorrectPasswordException
import com.queensgallery.exception.UnauthorizedAccessException
import com.queensgallery.model.entity.Admin
import com.queensgallery.model.entity.AdminAuth
import com.queensgallery.model.entity.AdminSession
import com.queensgallery.model.request.AdminLoginRequest
import com.queensgallery.model.request.AdminPasswordChangeRequest
import com.queensgallery.model.response.AdminLoginResponse
import com.queensgallery.repository.database.AdminRepository
import com.queensgallery.repository.database.AdminSessionRepository
import com.queensgallery.security.CurrentAdmin
import com.queensgallery.service.AdminAuthService
import com.queensgallery.support.Fixture
import com.queensgallery.utility.bcryptHash
import com.queensgallery.utility.bcryptValidate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class AdminAuthServiceTest {
    private val owner = Admin(adminId = 100, adminEmail = "owner@example.com", adminFirstName = "Queen", adminStatus = "ACTIVE")
    private val passwordHash = "temporary-pass".bcryptHash()

    private fun fixture(mustChange: Boolean = true, locked: Boolean = false): Fixture<AdminAuthService> {
        val f = Fixture(AdminAuthService::class.java)
        val admins = f.dependency(AdminRepository::class.java)
        `when`(admins.readByEmail("owner@example.com")).thenReturn(owner)
        `when`(admins.readById(100)).thenReturn(owner)
        `when`(admins.readAuth(100)).thenReturn(
            AdminAuth(adminAuthAdminId = 100, adminAuthPasswordHash = passwordHash, adminAuthMustChangePassword = mustChange, adminAuthLocked = locked),
        )
        `when`(f.dependency(AdminSessionRepository::class.java).create(anyInt(), anyString(), anyInt(), any()))
            .thenReturn(AdminSession(adminSessionExpiresAt = "2026-12-29 10:00:00"))
        return f
    }

    @Test
    fun `signing in stores only the hash of a fresh token and says the temporary password must change`() {
        val f = fixture()
        val data = f.service.login(AdminLoginRequest("owner@example.com", "temporary-pass"), "phone").data as AdminLoginResponse

        val hash = ArgumentCaptor.forClass(String::class.java)
        verify(f.dependency(AdminSessionRepository::class.java)).create(anyInt(), hash.capture() ?: "", anyInt(), any())
        assertEquals(AdminAuthService.hash(data.token), hash.value)
        assertNotEquals(data.token, hash.value)
        assertTrue(data.token.length >= 40)
        assertTrue(data.mustChangePassword)
        verify(f.dependency(AdminRepository::class.java)).recordSuccessfulLogin(100)
    }

    @Test
    fun `a wrong password counts towards the lockout, and an unknown email gets the same answer`() {
        val f = fixture()
        val wrong = assertThrows(IncorrectPasswordException::class.java) { f.service.login(AdminLoginRequest("owner@example.com", "nope"), null) }
        val unknown = assertThrows(IncorrectPasswordException::class.java) { f.service.login(AdminLoginRequest("someone@example.com", "nope"), null) }
        assertEquals(wrong.message, unknown.message)
        verify(f.dependency(AdminRepository::class.java)).recordFailedLogin(100, AdminAuthService.MAX_FAILED_LOGINS, AdminAuthService.LOCK_MINUTES)
    }

    @Test
    fun `a locked account is refused even with the right password`() {
        val f = fixture(locked = true)
        assertThrows(UnauthorizedAccessException::class.java) { f.service.login(AdminLoginRequest("owner@example.com", "temporary-pass"), null) }
        verify(f.dependency(AdminSessionRepository::class.java), never()).create(anyInt(), anyString(), anyInt(), any())
    }

    @Test
    fun `changing the password checks the current one and signs out other devices`() {
        val f = fixture()
        val me = CurrentAdmin(100, "owner@example.com", mustChangePassword = true, tokenHash = "this-device")

        assertThrows(IncorrectPasswordException::class.java) { f.service.changePassword(me, AdminPasswordChangeRequest("wrong", "new-password-1")) }
        assertThrows(BadRequestException::class.java) { f.service.changePassword(me, AdminPasswordChangeRequest("temporary-pass", "temporary-pass")) }

        f.service.changePassword(me, AdminPasswordChangeRequest("temporary-pass", "new-password-1"))
        val newHash = ArgumentCaptor.forClass(String::class.java)
        verify(f.dependency(AdminRepository::class.java)).updatePassword(org.mockito.ArgumentMatchers.eq(100), newHash.capture() ?: "")
        assertTrue("new-password-1" bcryptValidate newHash.value)
        verify(f.dependency(AdminSessionRepository::class.java)).endOthers(100, "this-device")
    }

    @Test
    fun `a token works only while its session is active and the account is on`() {
        val f = fixture(mustChange = false)
        val sessions = f.dependency(AdminSessionRepository::class.java)
        `when`(sessions.readActive(AdminAuthService.hash("good-token"))).thenReturn(AdminSession(adminSessionAdminId = 100))

        val admin = f.service.authenticate("good-token")!!
        assertEquals(100, admin.adminId)
        assertEquals(false, admin.mustChangePassword)
        assertNull(f.service.authenticate("unknown-token"))

        `when`(f.dependency(AdminRepository::class.java).readById(100)).thenReturn(owner.copy(adminStatus = "INACTIVE"))
        assertNull(f.service.authenticate("good-token"))
    }
}
