package com.queensgallery.service

import com.queensgallery.config.PaystackProps
import com.queensgallery.exception.BadRequestException
import com.queensgallery.model.entity.Order
import com.queensgallery.repository.api.PaystackApi
import com.queensgallery.repository.database.OrderRepository
import com.queensgallery.utility.constant.OrderStatus
import io.github.oshai.kotlinlogging.KotlinLogging
import org.json.JSONObject
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.security.SecureRandom

/**
 * Paystack payments for orders. An order turns PAID only after Paystack's own verify endpoint says the payment
 * succeeded for the order's exact total in naira, whether the buyer came back to the site or the webhook arrived.
 */
@Service
class PaymentService(
    private val orderRepository: OrderRepository,
    private val paystackApi: PaystackApi,
    private val paystackProps: PaystackProps,
    private val orderNotificationService: OrderNotificationService,
) {
    private val logger = KotlinLogging.logger {}

    /** Starts a payment for an order awaiting payment and returns the page the buyer pays on. */
    fun start(order: Order): String {
        val orderRef = order.orderRef!!
        // A new reference per attempt (Paystack refuses one it has seen), random so it can't be guessed:
        // the confirmation page looks the order up by it.
        val reference = "$orderRef-${randomSuffix()}"
        if (!orderRepository.setPaystackReference(order.orderId!!, reference)) {
            throw BadRequestException("This order is no longer awaiting payment.")
        }
        val callbackUrl = paystackProps.callbackUrl?.replace("{ref}", orderRef)
        return paystackApi.initialize(order.orderCustomerEmail!!, kobo(order.orderTotal!!), reference, callbackUrl, orderRef).authorizationUrl
    }

    /**
     * Checks a payment with Paystack and marks its order PAID if it succeeded for the right amount.
     * Safe to call any number of times. Returns the order as it now stands, or null if the payment or order is unknown.
     */
    fun confirm(reference: String): Order? {
        val payment = paystackApi.verify(reference) ?: return orderRepository.readByPaystackReference(reference)
        val order = orderRepository.readByPaystackReference(reference)
            ?: payment.orderRef?.let { orderRepository.readByRef(it) }
            ?: run {
                logger.warn { "Paystack payment $reference matches no order" }
                return null
            }
        if (payment.status != "success") return order

        val expected = kobo(order.orderTotal!!)
        if (payment.currency != "NGN" || payment.amountKobo != expected) {
            logger.error { "Payment $reference for ${order.orderRef} was ${payment.amountKobo} ${payment.currency}, expected $expected NGN. Not marked paid." }
            return order
        }
        return when (order.orderStatus) {
            OrderStatus.AWAITING_PAYMENT -> orderRepository.markPaid(order.orderId!!, reference)
                ?.also { orderNotificationService.paid(it) } // only the call that actually marked it paid emails
                ?: orderRepository.readById(order.orderId!!)
            OrderStatus.CANCELLED -> {
                logger.warn { "Order ${order.orderRef} was paid after it was cancelled ($reference). Refund it from Paystack." }
                order
            }
            else -> order
        }
    }

    /** Paystack's webhook. False = the signature is wrong, so the caller refuses it. */
    fun handleWebhook(body: ByteArray, signature: String?): Boolean {
        if (!paystackApi.signatureMatches(body, signature)) {
            logger.warn { "Refused a Paystack webhook with a bad signature" }
            return false
        }
        val event = try {
            JSONObject(String(body, Charsets.UTF_8))
        } catch (_: Exception) {
            return true
        }
        if (event.optString("event") == "charge.success") {
            event.optJSONObject("data")?.optString("reference")?.ifEmpty { null }?.let { confirm(it) }
        }
        return true
    }

    companion object {
        private val random = SecureRandom()
        private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

        /** 10 characters from a 32-letter alphabet: about 50 bits, no 0/O or 1/I to misread. */
        private fun randomSuffix(): String = (1..10).map { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")

        /** Naira to kobo, the unit Paystack counts in. */
        fun kobo(naira: BigDecimal): Long = naira.movePointRight(2).setScale(0).longValueExact()
    }
}
