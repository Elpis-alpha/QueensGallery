package com.queensgallery.model.response

/**
 * Post the photo to [uploadUrl] as multipart form data with `file` plus these fields:
 * `api_key`, `timestamp`, `folder`, `allowed_formats`, `signature`. Cloudinary answers with `secure_url`.
 */
data class UploadSignatureResponse(
    val uploadUrl: String,
    val cloudName: String,
    val apiKey: String,
    val timestamp: Long,
    val folder: String,
    val allowedFormats: String,
    val signature: String,
)
