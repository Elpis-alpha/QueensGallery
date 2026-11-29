package com.queensgallery.utility.messaging

import com.queensgallery.config.SmtpProps
import com.queensgallery.utility.constant.GSON
import io.github.oshai.kotlinlogging.KotlinLogging
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.stereotype.Component

private val logger = KotlinLogging.logger {}

/**
 * Sends email through SendGrid and swallows errors, so a mail problem never fails a request.
 * Not through ApiUtil, because ApiUtil logs request bodies and emails carry temporary passwords.
 */
@Component
class MailUtil(
    private val smtpProps: SmtpProps,
    private val okHttpClient: OkHttpClient,
) {
    fun sendEmail(email: String?, body: String?, subject: String?) {
        try {
            val payload = mapOf(
                "personalizations" to listOf(mapOf("to" to listOf(mapOf("email" to email)))),
                "from" to mapOf("email" to smtpProps.fromEmail, "name" to smtpProps.fromName),
                "subject" to subject,
                "content" to listOf(mapOf("type" to "text/html", "value" to body)),
            )
            val request = Request.Builder()
                .url(SENDGRID_URL)
                .header("Authorization", "Bearer ${smtpProps.apikey}")
                .post(GSON.toJson(payload).toRequestBody("application/json".toMediaType()))
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) logger.info { "Email sent to $email, for $subject" }
                else logger.error { "Email to $email failed: status ${response.code}" }
            }
        } catch (error: Exception) {
            logger.error { "Email to $email failed: ${error.message}" }
        }
    }

    private companion object {
        const val SENDGRID_URL = "https://api.sendgrid.com/v3/mail/send"
    }
}
