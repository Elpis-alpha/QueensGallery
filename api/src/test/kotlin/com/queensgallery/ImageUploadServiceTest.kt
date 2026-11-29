package com.queensgallery

import com.queensgallery.config.CloudinaryProps
import com.queensgallery.exception.ApiErrorException
import com.queensgallery.exception.BadRequestException
import com.queensgallery.model.response.UploadSignatureResponse
import com.queensgallery.service.ImageUploadService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class ImageUploadServiceTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-29T09:00:00Z"), ZoneId.of("Africa/Lagos"))
    private val props = CloudinaryProps(cloudName = "queensgallery", apiKey = "123456", apiSecret = "test-secret")

    @Test
    fun `the signature is Cloudinary's SHA-1 of the sorted params plus the secret, and the secret never leaves`() {
        val data = ImageUploadService(props, clock).signature().data as UploadSignatureResponse
        assertEquals(1795942800L, data.timestamp)
        assertEquals("queensgallery/products", data.folder)
        // Worked out independently: sha1("allowed_formats=jpg,jpeg,png,webp,heic&folder=queensgallery/products&timestamp=1795942800" + "test-secret")
        assertEquals("e705baba1ae81ada775a7b4febcf24b99daaf700", data.signature)
        assertEquals("https://api.cloudinary.com/v1_1/queensgallery/image/upload", data.uploadUrl)
        assertEquals(false, data.toString().contains("test-secret"))
    }

    @Test
    fun `uploads are refused until Cloudinary is set up`() {
        assertThrows(ApiErrorException::class.java) { ImageUploadService(CloudinaryProps(), clock).signature() }
    }

    @Test
    fun `a product image must be in our Cloudinary account`() {
        val service = ImageUploadService(props, clock)
        val ours = "https://res.cloudinary.com/queensgallery/image/upload/v1/queensgallery/products/cake.jpg"
        assertEquals(ours, service.checkImageUrl(" $ours "))
        assertNull(service.checkImageUrl(""))
        assertNull(service.checkImageUrl(null))
        assertThrows(BadRequestException::class.java) { service.checkImageUrl("https://res.cloudinary.com/someone-else/image/upload/x.jpg") }
        assertThrows(BadRequestException::class.java) { service.checkImageUrl("http://example.com/x.jpg") }
        assertThrows(BadRequestException::class.java) { service.checkImageUrl("javascript:alert(1)") }
    }
}
