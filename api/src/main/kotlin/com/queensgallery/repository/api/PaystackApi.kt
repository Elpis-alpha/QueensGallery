package com.queensgallery.repository.api

import com.queensgallery.config.PaystackProps
import com.queensgallery.exception.ApiErrorException
import com.queensgallery.model.response.paystack.PaystackCheckout
import com.queensgallery.model.response.paystack.PaystackVerification
import com.queensgallery.utility.ApiUtil
import io.github.oshai.kotlinlogging.KotlinLogging
import org.json.JSONObject
import org.springframework.stereotype.Repository
import java.net.URLEncoder
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Paystack's Transactions API: https://paystack.com/docs/api/transaction/ */
@Repository
class PaystackApi(
    private val apiUtil: ApiUtil,
    private val paystackProps: PaystackProps,
) {
    private val logger = KotlinLogging.logger {}

    /** Starts a payment and returns the page the buyer pays on. Throws [ApiErrorException] if Paystack refuses. */
    fun initialize(email: String, amountKobo: Long, reference: String, callbackUrl: String?, orderRef: String): PaystackCheckout {
        val body = JSONObject()
            .put("email", email)
            .put("amount", amountKobo)
            .put("currency", "NGN")
            .put("reference", reference)
            .put("metadata", JSONObject().put("orderRef", orderRef))
        callbackUrl?.let { body.put("callback_url", it) }

        val response = call { apiUtil.post(headers(), body.toString(), "${paystackProps.baseUrl}/transaction/initialize") }
        val data = response?.optJSONObject("data")
        if (response?.optBoolean("status") != true || data == null) {
            logger.warn { "Paystack refused to start a payment: ${response?.optString("message")}" }
            throw ApiErrorException("We couldn't start the payment. Please try again.")
        }
        return PaystackCheckout(authorizationUrl = data.getString("authorization_url"), reference = data.getString("reference"))
    }

    /** Paystack's record of a payment, or null if it can't be read (unknown reference, network error). */
    fun verify(reference: String): PaystackVerification? {
        val encoded = URLEncoder.encode(reference, Charsets.UTF_8)
        val response = call { apiUtil.get(headers(), "${paystackProps.baseUrl}/transaction/verify/$encoded") }
        val data = response?.optJSONObject("data")
        if (response?.optBoolean("status") != true || data == null) return null
        return PaystackVerification(
            reference = data.optString("reference", reference),
            status = data.optString("status"),
            amountKobo = data.optLong("amount"),
            currency = data.optString("currency"),
            paidAt = data.optString("paid_at").ifEmpty { null },
            orderRef = data.optJSONObject("metadata")?.optString("orderRef")?.ifEmpty { null },
        )
    }

    /** True when [signature] (the x-paystack-signature header) is the HMAC-SHA512 of the raw body with our secret key. */
    fun signatureMatches(body: ByteArray, signature: String?): Boolean =
        signatureMatches(paystackProps.secretKey, body, signature)

    private fun headers(): HashMap<String, String> {
        val key = paystackProps.secretKey ?: throw ApiErrorException("Payments aren't set up yet.")
        return hashMapOf("Authorization" to "Bearer $key", "Content-Type" to "application/json")
    }

    private fun call(request: () -> String): JSONObject? =
        try {
            JSONObject(request())
        } catch (e: ApiErrorException) {
            throw e
        } catch (e: Exception) {
            logger.error { "Paystack call failed: ${e.javaClass.simpleName}: ${e.message}" }
            null
        }

    companion object {
        fun signatureMatches(secretKey: String?, body: ByteArray, signature: String?): Boolean {
            if (secretKey.isNullOrBlank() || signature.isNullOrBlank()) return false
            val mac = Mac.getInstance("HmacSHA512").apply { init(SecretKeySpec(secretKey.toByteArray(), "HmacSHA512")) }
            val expected = mac.doFinal(body).joinToString("") { "%02x".format(it) }
            return MessageDigest.isEqual(expected.toByteArray(), signature.lowercase().toByteArray())
        }
    }
}
