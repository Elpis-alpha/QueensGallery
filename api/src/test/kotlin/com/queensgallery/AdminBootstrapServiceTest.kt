package com.queensgallery

import com.queensgallery.config.AdminProps
import com.queensgallery.repository.database.AdminRepository
import com.queensgallery.service.AdminBootstrapService
import com.queensgallery.support.Fixture
import com.queensgallery.utility.bcryptValidate
import com.queensgallery.utility.messaging.MailUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.`when`
import org.mockito.Mockito.never
import org.mockito.Mockito.verify

class AdminBootstrapServiceTest {
    private fun fixture(email: String? = "First.Admin@example.com") = Fixture(
        AdminBootstrapService::class.java,
        real = listOf(AdminProps(AdminProps.BootstrapSection(email = email))),
    )

    @Test
    fun `creates the first admin and emails the password that was hashed`() {
        val f = fixture()
        assertTrue(f.service.bootstrap())

        val hash = ArgumentCaptor.forClass(String::class.java)
        verify(f.dependency(AdminRepository::class.java)).create(anyString(), anyString(), anyString(), hash.capture() ?: "")
        val body = ArgumentCaptor.forClass(String::class.java)
        val to = ArgumentCaptor.forClass(String::class.java)
        verify(f.dependency(MailUtil::class.java)).sendEmail(to.capture(), body.capture(), anyString())

        assertEquals("first.admin@example.com", to.value)
        val tempPassword = Regex("<b>(.+)</b>").find(body.value)!!.groupValues[1]
        assertTrue(tempPassword bcryptValidate hash.value)
    }

    @Test
    fun `a configured starting password is used and not emailed`() {
        val f = Fixture(
            AdminBootstrapService::class.java,
            real = listOf(AdminProps(AdminProps.BootstrapSection(email = "owner@example.com", password = "start-here-2026"))),
        )
        assertTrue(f.service.bootstrap())
        val hash = ArgumentCaptor.forClass(String::class.java)
        verify(f.dependency(AdminRepository::class.java)).create(anyString(), anyString(), anyString(), hash.capture() ?: "")
        assertTrue("start-here-2026" bcryptValidate hash.value)
        verify(f.dependency(MailUtil::class.java), never()).sendEmail(anyString(), anyString(), anyString())
    }

    @Test
    fun `does nothing once an admin exists, or with no email configured`() {
        val existing = fixture()
        `when`(existing.dependency(AdminRepository::class.java).countAll()).thenReturn(1)
        assertFalse(existing.service.bootstrap())
        verify(existing.dependency(MailUtil::class.java), never()).sendEmail(anyString(), anyString(), anyString())

        assertFalse(fixture(email = null).service.bootstrap())
    }
}
