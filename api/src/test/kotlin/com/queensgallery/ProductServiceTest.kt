package com.queensgallery

import com.queensgallery.exception.BadRequestException
import com.queensgallery.exception.RecordAlreadyExistException
import com.queensgallery.exception.UnableToLocateRecordException
import com.queensgallery.model.entity.Product
import com.queensgallery.model.entity.ProductContent
import com.queensgallery.model.entity.ProductOption
import com.queensgallery.model.request.ProductCreateRequest
import com.queensgallery.model.request.ProductOptionRequest
import com.queensgallery.model.request.ProductUpdateRequest
import com.queensgallery.repository.database.ProductRepository
import com.queensgallery.service.ProductService
import com.queensgallery.support.Fixture
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import java.math.BigDecimal

class ProductServiceTest {
    private val request = ProductCreateRequest(
        name = " Rich Fruity Christmas Cake ", category = "Cakes", art = "cake",
        options = listOf(ProductOptionRequest(label = "Loaf", price = BigDecimal(10000)), ProductOptionRequest(label = "6\" round", price = BigDecimal(20000))),
        contents = listOf(" ", "Holly on top"),
    )

    @Suppress("UNCHECKED_CAST")
    private fun <T> captor(type: Class<*>): ArgumentCaptor<List<T>> = ArgumentCaptor.forClass(type) as ArgumentCaptor<List<T>>

    @Test
    fun `create makes codes from the names, numbers the sizes and drops blank contents`() {
        val f = Fixture(ProductService::class.java)
        val repository = f.dependency(ProductRepository::class.java)
        `when`(repository.create(any() ?: Product(), anyList(), anyList()))
            .thenAnswer { it.getArgument<Product>(0).apply { productId = 100 } }

        f.service.create(request)

        val product = ArgumentCaptor.forClass(Product::class.java)
        val options = captor<ProductOption>(List::class.java)
        val contents = captor<ProductContent>(List::class.java)
        verify(repository).create(product.capture() ?: Product(), options.capture() ?: emptyList(), contents.capture() ?: emptyList())

        assertEquals("rich-fruity-christmas-cake", product.value.productCode)
        assertEquals("Rich Fruity Christmas Cake", product.value.productName)
        assertEquals(listOf("loaf", "6-round"), options.value.map { it.productOptionCode })
        assertEquals(listOf(1, 2), options.value.map { it.productOptionSortOrder })
        assertEquals(listOf("Holly on top"), contents.value.map { it.productContentName })
    }

    @Test
    fun `an existing size keeps its code on update`() {
        val f = Fixture(ProductService::class.java)
        val repository = f.dependency(ProductRepository::class.java)
        `when`(repository.update(any() ?: Product(), anyList(), anyList())).thenReturn(Product(productId = 100))

        f.service.update(
            ProductUpdateRequest(
                productId = 100, name = "Cake", category = "Cakes",
                options = listOf(ProductOptionRequest(code = "loaf", label = "Small loaf", price = BigDecimal(11000))),
            ),
        )

        val options = captor<ProductOption>(List::class.java)
        verify(repository).update(any() ?: Product(), options.capture() ?: emptyList(), anyList())
        assertEquals("loaf", options.value.single().productOptionCode)
        assertEquals("Small loaf", options.value.single().productOptionLabel)
    }

    @Test
    fun `two sizes with one name are 106, a taken name is 117, a missing product is 25`() {
        val f = Fixture(ProductService::class.java)
        val twins = request.copy(options = listOf(ProductOptionRequest(label = "Loaf", price = BigDecimal.ONE), ProductOptionRequest(label = "loaf", price = BigDecimal.TEN)))
        assertThrows(BadRequestException::class.java) { f.service.create(twins) }
        assertThrows(RecordAlreadyExistException::class.java) { f.service.create(request) }
        assertThrows(UnableToLocateRecordException::class.java) { f.service.read(1) }
    }
}
