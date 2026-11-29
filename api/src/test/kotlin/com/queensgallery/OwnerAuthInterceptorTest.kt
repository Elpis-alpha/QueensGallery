package com.queensgallery

import com.queensgallery.controller.ProductController
import com.queensgallery.exception.GlobalExceptionHandler
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.security.CurrentAdmin
import com.queensgallery.security.OwnerAuthInterceptor
import com.queensgallery.service.AdminAuthService
import com.queensgallery.service.ProductService
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class OwnerAuthInterceptorTest {
    private val auth = mock(AdminAuthService::class.java)
    private val products = mock(ProductService::class.java)
    private val mvc = MockMvcBuilders.standaloneSetup(ProductController(products, mock(com.queensgallery.service.ImageUploadService::class.java)))
        .addInterceptors(OwnerAuthInterceptor(auth))
        .setControllerAdvice(GlobalExceptionHandler())
        .build()
    private val body = """{"name":"Chin Chin","category":"Snacks","options":[{"label":"Jar","price":2000}]}"""

    @Test
    fun `owner routes refuse without a valid token, with 107`() {
        mvc.post("/dev/product/create") { contentType = MediaType.APPLICATION_JSON; content = body }
            .andExpect { status { isOk() }; jsonPath("$.responseCode") { value("107") } }
        mvc.post("/dev/product/create") { contentType = MediaType.APPLICATION_JSON; content = body; header("Authorization", "Bearer forged") }
            .andExpect { jsonPath("$.responseCode") { value("107") } }
    }

    @Test
    fun `a temporary password only opens the routes that allow it`() {
        `when`(auth.authenticate("temp")).thenReturn(CurrentAdmin(100, "owner@example.com", mustChangePassword = true, tokenHash = "h"))
        mvc.post("/dev/product/create") { contentType = MediaType.APPLICATION_JSON; content = body; header("Authorization", "Bearer temp") }
            .andExpect { jsonPath("$.responseCode") { value("107") }; jsonPath("$.responseMessage") { value("Change your temporary password first.") } }
    }

    @Test
    fun `a signed-in owner gets through, and public lists know who is asking`() {
        `when`(auth.authenticate("good")).thenReturn(CurrentAdmin(100, "owner@example.com", mustChangePassword = false, tokenHash = "h"))
        `when`(products.create(any() ?: com.queensgallery.model.request.ProductCreateRequest())).thenReturn(BaseDataResponse("00", "Product created.", "ok"))
        `when`(products.list(true)).thenReturn(BaseDataResponse("00", "Success", "all"))
        `when`(products.list(false)).thenReturn(BaseDataResponse("00", "Success", "visible"))

        mvc.post("/dev/product/create") { contentType = MediaType.APPLICATION_JSON; content = body; header("Authorization", "Bearer good") }
            .andExpect { jsonPath("$.responseCode") { value("00") } }
        mvc.get("/dev/product") { header("Authorization", "Bearer good") }.andExpect { jsonPath("$.data") { value("all") } }
        mvc.get("/dev/product").andExpect { jsonPath("$.data") { value("visible") } }
        verify(products).list(false)
    }
}
