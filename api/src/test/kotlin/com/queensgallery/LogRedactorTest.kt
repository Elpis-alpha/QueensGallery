package com.queensgallery

import com.queensgallery.utility.LogRedactor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LogRedactorTest {

    @Test
    fun `masks secrets at any depth, whatever the case`() {
        val out = LogRedactor.body("""{"email":"a@b.c","PASSWORD":"s3cret-1","nested":{"pin":"1234"},"list":[{"otp":"999999"}]}""")
        assertFalse(listOf("s3cret-1", "1234", "999999").any { it in out }, out)
        assertTrue("a@b.c" in out)
    }

    @Test
    fun `never falls back to the raw body`() {
        assertEquals("[non-JSON body omitted]", LogRedactor.body("password=s3cret"))
        assertEquals("[unparseable body omitted]", LogRedactor.body("""{"password":"s3cret" """))
    }
}
