package com.queensgallery.service

import com.queensgallery.config.CloudinaryProps
import com.queensgallery.exception.ApiErrorException
import com.queensgallery.exception.BadRequestException
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.model.response.UploadSignatureResponse
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.time.Clock

/**
 * Product photos go straight from the owner's browser to Cloudinary; they never pass through this API.
 * This service signs each upload (so only the signed-in owner can upload to our account) and checks
 * that a product's image URL points at our own Cloudinary account.
 */
@Service
class ImageUploadService(
    private val cloudinaryProps: CloudinaryProps,
    private val clock: Clock,
) {

    /** The fields the admin page posts to Cloudinary with the file. Valid for about an hour. */
    fun signature(): BaseDataResponse {
        val cloudName = cloudinaryProps.cloudName ?: throw ApiErrorException("Photo uploads aren't set up yet.")
        val apiKey = cloudinaryProps.apiKey ?: throw ApiErrorException("Photo uploads aren't set up yet.")
        val secret = cloudinaryProps.apiSecret ?: throw ApiErrorException("Photo uploads aren't set up yet.")
        val timestamp = clock.instant().epochSecond
        val params = sortedMapOf(
            "allowed_formats" to ALLOWED_FORMATS,
            "folder" to cloudinaryProps.folder,
            "timestamp" to timestamp.toString(),
        )
        return BaseDataResponse(
            "00", "Success",
            UploadSignatureResponse(
                uploadUrl = "https://api.cloudinary.com/v1_1/$cloudName/image/upload",
                cloudName = cloudName,
                apiKey = apiKey,
                timestamp = timestamp,
                folder = cloudinaryProps.folder,
                allowedFormats = ALLOWED_FORMATS,
                signature = sign(params, secret),
            ),
        )
    }

    /** Null or blank = no photo. Otherwise it must be an https image in our Cloudinary account. */
    fun checkImageUrl(url: String?): String? {
        val trimmed = url?.trim()?.ifEmpty { null } ?: return null
        val cloudName = cloudinaryProps.cloudName
        val ours = if (cloudName != null) trimmed.startsWith("https://res.cloudinary.com/$cloudName/") else trimmed.startsWith("https://")
        if (!ours || trimmed.length > 500) throw BadRequestException("Upload the photo from the product page.")
        return trimmed
    }

    companion object {
        const val ALLOWED_FORMATS = "jpg,jpeg,png,webp,heic"

        /** Cloudinary's upload signature: params sorted by name, joined as a=b&c=d, the secret appended, SHA-1 in hex. */
        fun sign(params: Map<String, String>, secret: String): String {
            val toSign = params.toSortedMap().entries.joinToString("&") { "${it.key}=${it.value}" } + secret
            return MessageDigest.getInstance("SHA-1").digest(toSign.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }
}
