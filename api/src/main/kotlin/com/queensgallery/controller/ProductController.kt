package com.queensgallery.controller

import com.queensgallery.model.request.ProductCreateRequest
import com.queensgallery.model.request.ProductUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.service.ProductService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Product")
@RestController
@RequestMapping("/{stage}/product")
class ProductController(private val productService: ProductService) {

    // TODO: owner only. This project has no auth yet, so this route is public. Protect it before it ships.
    @PostMapping("/create")
    fun create(@Valid @RequestBody request: ProductCreateRequest, @PathVariable stage: String): BaseDataResponse {
        return productService.create(request)
    }

    @GetMapping("/{productId}")
    fun read(@PathVariable productId: Int, @PathVariable stage: String): BaseDataResponse {
        return productService.read(productId)
    }

    @GetMapping
    fun list(@PathVariable stage: String): BaseDataResponse {
        return productService.list()
    }

    // TODO: owner only. This project has no auth yet, so this route is public. Protect it before it ships.
    @PostMapping("/update")
    fun update(@Valid @RequestBody request: ProductUpdateRequest, @PathVariable stage: String): BaseDataResponse {
        return productService.update(request)
    }
}
