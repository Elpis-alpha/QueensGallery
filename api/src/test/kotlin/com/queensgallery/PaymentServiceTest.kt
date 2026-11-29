package com.queensgallery

import com.queensgallery.config.PaystackProps
import com.queensgallery.exception.BadRequestException
import com.queensgallery.model.entity.Order
import com.queensgallery.model.response.paystack.PaystackCheckout
import com.queensgallery.model.response.paystack.PaystackVerification
import com.queensgallery.repository.api.PaystackApi
import com.queensgallery.repository.database.OrderRepository
import com.queensgallery.service.OrderNotificationService
import com.queensgallery.service.PaymentService
import com.queensgallery.support.Fixture
import com.queensgallery.utility.constant.OrderStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyLong
import org.mockito.ArgumentMatchers.anyString
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class PaymentServiceTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-29T09:00:00Z"), ZoneId.of("Africa/Lagos"))
    private val props = PaystackProps(secretKey = "sk_test_secret", callbackUrl = "https://shop.example/#/order/{ref}")
    private val awaiting = Order(
        orderId = 1, orderRef = "QG-12345", orderCustomerEmail = "kemi@example.com",
        orderTotal = BigDecimal("23500.00"), orderStatus = OrderStatus.AWAITING_PAYMENT, orderPaystackReference = "QG-12345-ABC",
    )
    private val success = PaystackVerification(reference = "QG-12345-ABC", status = "success", amountKobo = 2_350_000, currency = "NGN", orderRef = "QG-12345")

    private fun fixture() = Fixture(PaymentService::class.java, real = listOf(clock, props))

    @Test
    fun `start saves a fresh reference and asks Paystack for the exact total in kobo`() {
        val f = fixture()
        val orders = f.dependency(OrderRepository::class.java)
        val api = f.dependency(PaystackApi::class.java)
        `when`(orders.setPaystackReference(anyInt(), anyString())).thenReturn(true)
        `when`(api.initialize(anyString(), anyLong(), anyString(), any(), anyString())).thenReturn(PaystackCheckout("https://checkout.paystack.com/abc", "x"))

        assertEquals("https://checkout.paystack.com/abc", f.service.start(awaiting))

        val reference = ArgumentCaptor.forClass(String::class.java)
        val callback = ArgumentCaptor.forClass(String::class.java)
        verify(api).initialize(eq("kemi@example.com") ?: "", eq(2_350_000L), reference.capture() ?: "", callback.capture(), eq("QG-12345") ?: "")
        assertTrue(reference.value.startsWith("QG-12345-"))
        assertEquals("https://shop.example/#/order/QG-12345", callback.value)
    }

    @Test
    fun `start refuses an order that is no longer awaiting payment`() {
        val f = fixture()
        assertThrows(BadRequestException::class.java) { f.service.start(awaiting) }
    }

    @Test
    fun `a verified payment for the right amount marks the order paid`() {
        val f = fixture()
        val orders = f.dependency(OrderRepository::class.java)
        `when`(f.dependency(PaystackApi::class.java).verify("QG-12345-ABC")).thenReturn(success)
        `when`(orders.readByPaystackReference("QG-12345-ABC")).thenReturn(awaiting)
        `when`(orders.markPaid(1, "QG-12345-ABC")).thenReturn(awaiting.copy(orderStatus = OrderStatus.PAID))

        assertEquals(OrderStatus.PAID, f.service.confirm("QG-12345-ABC")!!.orderStatus)
        verify(f.dependency(OrderNotificationService::class.java)).paid(any() ?: Order())

        // A repeat (the webhook after the buyer came back) finds it already paid: no second email.
        `when`(orders.readByPaystackReference("QG-12345-ABC")).thenReturn(awaiting.copy(orderStatus = OrderStatus.PAID))
        f.service.confirm("QG-12345-ABC")
        verify(f.dependency(OrderNotificationService::class.java)).paid(any() ?: Order())
    }

    @Test
    fun `a payment from an earlier attempt is found through the order ref in its metadata`() {
        val f = fixture()
        val orders = f.dependency(OrderRepository::class.java)
        `when`(f.dependency(PaystackApi::class.java).verify("QG-12345-OLD")).thenReturn(success.copy(reference = "QG-12345-OLD"))
        `when`(orders.readByRef("QG-12345")).thenReturn(awaiting)
        `when`(orders.markPaid(1, "QG-12345-OLD")).thenReturn(awaiting.copy(orderStatus = OrderStatus.PAID))

        assertEquals(OrderStatus.PAID, f.service.confirm("QG-12345-OLD")!!.orderStatus)
    }

    @Test
    fun `a short, foreign-currency or failed payment is never marked paid`() {
        val f = fixture()
        val orders = f.dependency(OrderRepository::class.java)
        val api = f.dependency(PaystackApi::class.java)
        `when`(orders.readByPaystackReference("QG-12345-ABC")).thenReturn(awaiting)

        for (payment in listOf(success.copy(amountKobo = 100), success.copy(currency = "USD"), success.copy(status = "failed"))) {
            `when`(api.verify("QG-12345-ABC")).thenReturn(payment)
            assertEquals(OrderStatus.AWAITING_PAYMENT, f.service.confirm("QG-12345-ABC")!!.orderStatus)
        }
        verify(orders, never()).markPaid(anyInt(), anyString())
    }

    @Test
    fun `the webhook needs a valid signature, and a good one confirms the payment`() {
        val f = fixture()
        val api = f.dependency(PaystackApi::class.java)
        val body = """{"event":"charge.success","data":{"reference":"QG-12345-ABC"}}""".toByteArray()

        assertFalse(f.service.handleWebhook(body, "bad"))
        verify(api, never()).verify(anyString())

        `when`(api.signatureMatches(body, "good")).thenReturn(true)
        assertTrue(f.service.handleWebhook(body, "good"))
        verify(api).verify("QG-12345-ABC")
    }

    @Test
    fun `the signature is the HMAC-SHA512 of the raw body with the secret key`() {
        val body = """{"event":"charge.success","data":{"reference":"QG-12345-ABC"}}""".toByteArray()
        val expected = "6850ede00397f78c29ab015b7a90f2512172becf75660e4ccac3c7a0a6cc80850070f1c4160a4e337beae8fa40ba2b5e2663ba98d2c64cbdb308a59a993d7349"
        assertTrue(PaystackApi.signatureMatches("sk_test_secret", body, expected))
        assertFalse(PaystackApi.signatureMatches("sk_test_other", body, expected))
        assertFalse(PaystackApi.signatureMatches(null, body, expected))
        assertEquals(2_350_000L, PaymentService.kobo(BigDecimal("23500.00")))
    }
}
