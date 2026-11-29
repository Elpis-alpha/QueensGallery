package com.queensgallery

import com.queensgallery.controller.ProductController
import com.queensgallery.exception.GlobalExceptionHandler
import com.queensgallery.exception.UnableToLocateRecordException
import com.queensgallery.service.ProductService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class GlobalExceptionHandlerTest {
    private val service = mock(ProductService::class.java)
    private val mvc = MockMvcBuilders.standaloneSetup(ProductController(service, mock(com.queensgallery.service.ImageUploadService::class.java)))
        .setControllerAdvice(GlobalExceptionHandler())
        .build()

    @Test
    fun `a failed @Valid is HTTP 200 with 106 and the field message`() {
        mvc.post("/dev/product/create") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name":"","category":"Cakes","options":[{"label":"Loaf","price":10000}]}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.responseCode") { value("106") }
            jsonPath("$.responseMessage") { value("Product name is required") }
        }
    }

    @Test
    fun `exceptions map to their response code, and unknown ones say nothing`() {
        doAnswer { throw UnableToLocateRecordException("Product not found.") }.`when`(service).read(1)
        mvc.get("/dev/product/1").andExpect { status { isOk() }; jsonPath("$.responseCode") { value("25") } }

        doAnswer { throw IllegalStateException("secret internal detail") }.`when`(service).read(2)
        mvc.get("/dev/product/2").andExpect {
            status { isOk() }
            jsonPath("$.responseCode") { value("22") }
            jsonPath("$.responseMessage") { value("Something went wrong") }
        }
    }
}
