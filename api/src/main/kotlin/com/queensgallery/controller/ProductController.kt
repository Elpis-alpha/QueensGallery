package com.queensgallery.controller

import com.queensgallery.model.request.ProductCreateRequest
import com.queensgallery.model.request.ProductUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.security.CurrentAdmin
import com.queensgallery.security.OwnerOnly
import com.queensgallery.service.ImageUploadService
import com.queensgallery.service.ProductService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Product")
@RestController
@RequestMapping("/{stage}/product")
class ProductController(
    private val productService: ProductService,
    private val imageUploadService: ImageUploadService,
) {

    @OwnerOnly
    @PostMapping("/create")
    fun create(@Valid @RequestBody request: ProductCreateRequest, @PathVariable stage: String): BaseDataResponse {
        return productService.create(request)
    }

    /** Hidden products are visible to the signed-in owner only. */
    @GetMapping("/{productId}")
    fun read(
        @PathVariable productId: Int,
        @RequestAttribute(CurrentAdmin.ATTRIBUTE, required = false) admin: CurrentAdmin?,
        @PathVariable stage: String,
    ): BaseDataResponse {
        return productService.read(productId, includeHidden = admin != null)
    }

    /** The shop sees visible products; the signed-in owner sees all of them. */
    @GetMapping
    fun list(
        @RequestAttribute(CurrentAdmin.ATTRIBUTE, required = false) admin: CurrentAdmin?,
        @PathVariable stage: String,
    ): BaseDataResponse {
        return productService.list(includeHidden = admin != null)
    }

    /** Signs one photo upload, which the admin page then sends straight to Cloudinary. */
    @OwnerOnly
    @PostMapping("/upload-signature")
    fun uploadSignature(@PathVariable stage: String): BaseDataResponse {
        return imageUploadService.signature()
    }

    @OwnerOnly
    @PostMapping("/update")
    fun update(@Valid @RequestBody request: ProductUpdateRequest, @PathVariable stage: String): BaseDataResponse {
        return productService.update(request)
    }
}
