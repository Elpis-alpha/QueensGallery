package com.queensgallery.repository.database

import com.queensgallery.model.entity.Product
import com.queensgallery.model.entity.ProductContent
import com.queensgallery.model.entity.ProductOption
import com.queensgallery.repository.database.query.ProductContentQuery
import com.queensgallery.repository.database.query.ProductOptionQuery
import com.queensgallery.repository.database.query.ProductQuery
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository

/** Products with their sizes and contents. Sizes and contents are written with their product, never on their own. */
interface ProductRepository {
    /** The product, its sizes and contents, in one transaction. Null = the code is already taken. */
    fun create(product: Product, options: List<ProductOption>, contents: List<ProductContent>): Product?
    fun readById(productId: Int): Product?
    fun readByIds(productIds: List<Int>): List<Product>
    fun readAll(): List<Product>
    fun readOptions(productIds: List<Int>): List<ProductOption>
    fun readOptionsByIds(productOptionIds: List<Int>): List<ProductOption>
    fun readContents(productIds: List<Int>): List<ProductContent>
    /**
     * The product, its sizes (matched by code: changed in place, added, or soft-deleted when missing)
     * and its contents (replaced), in one transaction. Null = no such product.
     */
    fun update(product: Product, options: List<ProductOption>, contents: List<ProductContent>): Product?
}

@Repository
class ProductRepositoryImpl(private val jdbi: Jdbi) : ProductRepository {

    override fun create(product: Product, options: List<ProductOption>, contents: List<ProductContent>): Product? {
        return jdbi.inTransaction<Product?, Exception> { handle ->
            val created = handle.createQuery(ProductQuery.INSERT)
                .bindBean(product)
                .mapTo<Product>()
                .findOne()
                .orElse(null)
                ?: return@inTransaction null

            options.forEach { option ->
                option.productOptionProductId = created.productId
                handle.createUpdate(ProductOptionQuery.INSERT).bindBean(option).execute()
            }
            insertContents(handle, created.productId!!, contents)
            created
        }
    }

    override fun readById(productId: Int): Product? {
        return jdbi.withHandle<Product?, Exception> { handle ->
            handle.createQuery(ProductQuery.READ_BY_ID)
                .bind("productId", productId)
                .mapTo<Product>()
                .findOne()
                .orElse(null)
        }
    }

    override fun readByIds(productIds: List<Int>): List<Product> {
        if (productIds.isEmpty()) return emptyList()
        return jdbi.withHandle<List<Product>, Exception> { handle ->
            handle.createQuery(ProductQuery.READ_BY_IDS)
                .bindArray("productIds", Int::class.javaObjectType, productIds)
                .mapTo<Product>()
                .list()
        }
    }

    override fun readAll(): List<Product> {
        return jdbi.withHandle<List<Product>, Exception> { handle ->
            handle.createQuery(ProductQuery.READ_ALL)
                .mapTo<Product>()
                .list()
        }
    }

    override fun readOptions(productIds: List<Int>): List<ProductOption> {
        if (productIds.isEmpty()) return emptyList()
        return jdbi.withHandle<List<ProductOption>, Exception> { handle ->
            handle.createQuery(ProductOptionQuery.READ_BY_PRODUCT_IDS)
                .bindArray("productIds", Int::class.javaObjectType, productIds)
                .mapTo<ProductOption>()
                .list()
        }
    }

    override fun readOptionsByIds(productOptionIds: List<Int>): List<ProductOption> {
        if (productOptionIds.isEmpty()) return emptyList()
        return jdbi.withHandle<List<ProductOption>, Exception> { handle ->
            handle.createQuery(ProductOptionQuery.READ_BY_IDS)
                .bindArray("productOptionIds", Int::class.javaObjectType, productOptionIds)
                .mapTo<ProductOption>()
                .list()
        }
    }

    override fun readContents(productIds: List<Int>): List<ProductContent> {
        if (productIds.isEmpty()) return emptyList()
        return jdbi.withHandle<List<ProductContent>, Exception> { handle ->
            handle.createQuery(ProductContentQuery.READ_BY_PRODUCT_IDS)
                .bindArray("productIds", Int::class.javaObjectType, productIds)
                .mapTo<ProductContent>()
                .list()
        }
    }

    override fun update(product: Product, options: List<ProductOption>, contents: List<ProductContent>): Product? {
        return jdbi.inTransaction<Product?, Exception> { handle ->
            val updated = handle.createQuery(ProductQuery.UPDATE)
                .bindBean(product)
                .mapTo<Product>()
                .findOne()
                .orElse(null)
                ?: return@inTransaction null
            val productId = updated.productId!!

            options.forEach { option ->
                option.productOptionProductId = productId
                val changed = handle.createUpdate(ProductOptionQuery.UPDATE_BY_CODE).bindBean(option).execute()
                if (changed == 0) handle.createUpdate(ProductOptionQuery.INSERT).bindBean(option).execute()
            }
            handle.createUpdate(ProductOptionQuery.DELETE_MISSING)
                .bind("productId", productId)
                .bindArray("codes", String::class.java, options.map { it.productOptionCode })
                .execute()

            handle.createUpdate(ProductContentQuery.DELETE_BY_PRODUCT_ID).bind("productId", productId).execute()
            insertContents(handle, productId, contents)
            updated
        }
    }

    private fun insertContents(handle: Handle, productId: Int, contents: List<ProductContent>) {
        contents.forEach { content ->
            content.productContentProductId = productId
            handle.createUpdate(ProductContentQuery.INSERT).bindBean(content).execute()
        }
    }
}
