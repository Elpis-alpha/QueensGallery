package com.queensgallery.repository.database

import com.queensgallery.model.entity.Order
import com.queensgallery.model.entity.OrderItem
import com.queensgallery.repository.database.query.OrderItemQuery
import com.queensgallery.repository.database.query.OrderQuery
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository

/** Orders and their lines. Lines are written with their order, never on their own. */
interface OrderRepository {
    /** The order and its lines, in one transaction. Null = the ref is already taken. */
    fun create(order: Order, items: List<OrderItem>): Order?
    fun readByRef(orderRef: String): Order?
    fun readById(orderId: Int): Order?
    fun readByPaystackReference(reference: String): Order?
    /** False = the order isn't awaiting payment any more. */
    fun setPaystackReference(orderId: Int, reference: String): Boolean
    /** Null = the order isn't awaiting payment any more (already paid, or cancelled). */
    fun markPaid(orderId: Int, reference: String): Order?
    fun readAll(): List<Order>
    fun readItems(orderIds: List<Int>): List<OrderItem>
    /** Null = the order isn't in [fromStatus] any more (or doesn't exist). */
    fun updateStatus(orderId: Int, fromStatus: String, toStatus: String): Order?
}

@Repository
class OrderRepositoryImpl(private val jdbi: Jdbi) : OrderRepository {

    override fun create(order: Order, items: List<OrderItem>): Order? {
        return jdbi.inTransaction<Order?, Exception> { handle ->
            val created = handle.createQuery(OrderQuery.INSERT)
                .bindBean(order)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
                ?: return@inTransaction null

            items.forEach { item ->
                item.orderItemOrderId = created.orderId
                handle.createUpdate(OrderItemQuery.INSERT).bindBean(item).execute()
            }
            created
        }
    }

    override fun readByRef(orderRef: String): Order? {
        return jdbi.withHandle<Order?, Exception> { handle ->
            handle.createQuery(OrderQuery.READ_BY_REF)
                .bind("orderRef", orderRef)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readById(orderId: Int): Order? {
        return jdbi.withHandle<Order?, Exception> { handle ->
            handle.createQuery(OrderQuery.READ_BY_ID)
                .bind("orderId", orderId)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readByPaystackReference(reference: String): Order? {
        return jdbi.withHandle<Order?, Exception> { handle ->
            handle.createQuery(OrderQuery.READ_BY_PAYSTACK_REFERENCE)
                .bind("reference", reference)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
        }
    }

    override fun setPaystackReference(orderId: Int, reference: String): Boolean {
        return jdbi.withHandle<Boolean, Exception> { handle ->
            handle.createUpdate(OrderQuery.SET_PAYSTACK_REFERENCE)
                .bind("orderId", orderId)
                .bind("reference", reference)
                .execute() == 1
        }
    }

    override fun markPaid(orderId: Int, reference: String): Order? {
        return jdbi.withHandle<Order?, Exception> { handle ->
            handle.createQuery(OrderQuery.MARK_PAID)
                .bind("orderId", orderId)
                .bind("reference", reference)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readAll(): List<Order> {
        return jdbi.withHandle<List<Order>, Exception> { handle ->
            handle.createQuery(OrderQuery.READ_ALL)
                .mapTo<Order>()
                .list()
        }
    }

    override fun readItems(orderIds: List<Int>): List<OrderItem> {
        if (orderIds.isEmpty()) return emptyList()
        return jdbi.withHandle<List<OrderItem>, Exception> { handle ->
            handle.createQuery(OrderItemQuery.READ_BY_ORDER_IDS)
                .bindArray("orderIds", Int::class.javaObjectType, orderIds)
                .mapTo<OrderItem>()
                .list()
        }
    }

    override fun updateStatus(orderId: Int, fromStatus: String, toStatus: String): Order? {
        return jdbi.withHandle<Order?, Exception> { handle ->
            handle.createQuery(OrderQuery.UPDATE_STATUS)
                .bind("orderId", orderId)
                .bind("fromStatus", fromStatus)
                .bind("toStatus", toStatus)
                .mapTo<Order>()
                .findOne()
                .orElse(null)
        }
    }
}
