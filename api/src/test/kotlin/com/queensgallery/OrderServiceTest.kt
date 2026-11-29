package com.queensgallery

import com.queensgallery.exception.BadRequestException
import com.queensgallery.model.entity.DeliveryBand
import com.queensgallery.model.entity.Order
import com.queensgallery.model.entity.OrderItem
import com.queensgallery.model.entity.Product
import com.queensgallery.model.entity.ProductOption
import com.queensgallery.model.entity.Setting
import com.queensgallery.model.request.OrderCreateRequest
import com.queensgallery.model.request.OrderItemRequest
import com.queensgallery.model.request.OrderUpdateRequest
import com.queensgallery.model.response.OrderResponse
import com.queensgallery.repository.database.OrderRepository
import com.queensgallery.repository.database.ProductRepository
import com.queensgallery.repository.database.SettingRepository
import com.queensgallery.service.PaymentService
import com.queensgallery.service.OrderService
import com.queensgallery.support.Fixture
import com.queensgallery.utility.constant.OrderStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mockito.`when`
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class OrderServiceTest {
    // 29 Nov 2026, 10:00 in Lagos.
    private val clock = Clock.fixed(Instant.parse("2026-11-29T09:00:00Z"), ZoneId.of("Africa/Lagos"))
    private val shop = Setting(
        settingId = 100, settingShopLatitude = 7.496556, settingShopLongitude = 4.518722,
        settingPickupAddress = "Ibadan-Ife Road", settingNoticeDays = 1, settingOrderDeadline = "2026-12-20",
    )
    private val bands = listOf(
        DeliveryBand(deliveryBandUpToKm = BigDecimal(3), deliveryBandFee = BigDecimal(1000)),
        DeliveryBand(deliveryBandUpToKm = BigDecimal(15), deliveryBandFee = BigDecimal(3500)),
    )
    private val request = OrderCreateRequest(
        customerName = "Kemi Ade", customerPhone = "0803 123 4567", customerEmail = " Kemi@Example.com ",
        fulfilment = "DELIVERY", latitude = 7.4762, longitude = 4.5701, address = "Blue gate after the mosque",
        date = "2026-12-01", items = listOf(OrderItemRequest(productId = 100, productOptionId = 200, quantity = 2)),
    )

    private fun fixture(): Fixture<OrderService> {
        val f = Fixture(OrderService::class.java, real = listOf(clock))
        val settings = f.dependency(SettingRepository::class.java)
        `when`(settings.read()).thenReturn(shop)
        `when`(settings.readBands()).thenReturn(bands)
        val products = f.dependency(ProductRepository::class.java)
        `when`(products.readByIds(anyList())).thenReturn(listOf(Product(productId = 100, productName = "Christmas Cake", productVisible = true)))
        `when`(products.readOptionsByIds(anyList())).thenReturn(
            listOf(ProductOption(productOptionId = 200, productOptionProductId = 100, productOptionLabel = "Loaf", productOptionPrice = BigDecimal(10000))),
        )
        `when`(f.dependency(OrderRepository::class.java).create(any() ?: Order(), anyList()))
            .thenAnswer { it.getArgument<Order>(0).apply { orderId = 1 } }
        `when`(f.dependency(PaymentService::class.java).start(any() ?: Order())).thenReturn("https://checkout.paystack.com/abc")
        return f
    }

    @Test
    fun `prices come from the database, the fee from the pin, and phones are stored as +234`() {
        val data = fixture().service.create(request).data as OrderResponse

        assertEquals(BigDecimal(20000), data.subtotal)
        assertEquals(6.1, data.distanceKm)
        assertEquals(BigDecimal(3500), data.deliveryFee)
        assertEquals(BigDecimal(23500), data.total)
        assertEquals("+2348031234567", data.customerPhone)
        assertEquals("kemi@example.com", data.customerEmail)
        assertEquals(OrderStatus.AWAITING_PAYMENT, data.status)
        assertTrue(data.ref!!.matches(Regex("QG-\\d{5}")))
        assertEquals("Loaf", data.items.single().optionLabel)
        assertEquals("https://checkout.paystack.com/abc", data.paymentUrl)
    }

    @Test
    fun `pickup has no fee and no pin`() {
        val data = fixture().service.create(request.copy(fulfilment = "PICKUP", latitude = null, longitude = null)).data as OrderResponse
        assertEquals(BigDecimal.ZERO, data.deliveryFee)
        assertEquals(null, data.latitude)
    }

    @Test
    fun `a far pin, a date too soon, a passed deadline and a gift without a Nigerian number are refused`() {
        val f = fixture()
        assertThrows(BadRequestException::class.java) { f.service.create(request.copy(latitude = 7.75, longitude = 4.56)) }
        assertThrows(BadRequestException::class.java) { f.service.create(request.copy(date = "2026-11-29")) }
        assertThrows(BadRequestException::class.java) {
            f.service.create(request.copy(isGift = true, recipientName = "Aunty Bisi", recipientPhone = "+44 7700 900123"))
        }
        `when`(f.dependency(SettingRepository::class.java).read()).thenReturn(shop.copy(settingOrderDeadline = "2026-11-28"))
        assertThrows(BadRequestException::class.java) { f.service.create(request) }
    }

    @Test
    fun `a hidden product or a size from another product is refused`() {
        val f = fixture()
        `when`(f.dependency(ProductRepository::class.java).readOptionsByIds(anyList())).thenReturn(
            listOf(ProductOption(productOptionId = 200, productOptionProductId = 999, productOptionPrice = BigDecimal.ONE)),
        )
        assertThrows(BadRequestException::class.java) { f.service.create(request) }
    }

    @Test
    fun `an order is read by its ref only with the email or phone it was placed with, unless by the owner`() {
        val f = Fixture(OrderService::class.java, real = listOf(clock))
        val orders = f.dependency(OrderRepository::class.java)
        `when`(orders.readByRef("QG-12345")).thenReturn(Order(orderId = 1, orderRef = "QG-12345", orderCustomerEmail = "kemi@example.com", orderCustomerPhone = "+2348031234567"))
        `when`(orders.readItems(anyList())).thenReturn(emptyList<OrderItem>())

        f.service.read("QG-12345", "KEMI@example.com", isOwner = false)
        f.service.read("QG-12345", "0803 123 4567", isOwner = false)
        f.service.read("QG-12345", null, isOwner = true)
        assertThrows(com.queensgallery.exception.UnableToLocateRecordException::class.java) { f.service.read("QG-12345", "other@example.com", isOwner = false) }
        assertThrows(com.queensgallery.exception.UnableToLocateRecordException::class.java) { f.service.read("QG-12345", null, isOwner = false) }
    }

    @Test
    fun `pickup orders go ready then collected, and steps can't be skipped`() {
        val f = Fixture(OrderService::class.java, real = listOf(clock))
        val orders = f.dependency(OrderRepository::class.java)
        val paidPickup = Order(orderId = 1, orderFulfilment = "PICKUP", orderStatus = OrderStatus.PAID)
        `when`(orders.readById(1)).thenReturn(paidPickup)
        `when`(orders.updateStatus(1, OrderStatus.PAID, OrderStatus.READY_FOR_PICKUP)).thenReturn(paidPickup.copy(orderStatus = OrderStatus.READY_FOR_PICKUP))
        `when`(orders.readItems(anyList())).thenReturn(emptyList<OrderItem>())

        val data = f.service.update(OrderUpdateRequest(orderId = 1, status = "ready_for_pickup")).data as OrderResponse
        assertEquals(OrderStatus.READY_FOR_PICKUP, data.status)

        assertThrows(BadRequestException::class.java) { f.service.update(OrderUpdateRequest(orderId = 1, status = OrderStatus.OUT_FOR_DELIVERY)) }
        assertThrows(BadRequestException::class.java) { f.service.update(OrderUpdateRequest(orderId = 1, status = OrderStatus.COLLECTED)) }
        assertThrows(BadRequestException::class.java) { f.service.update(OrderUpdateRequest(orderId = 1, status = OrderStatus.PAID)) }
    }
}
