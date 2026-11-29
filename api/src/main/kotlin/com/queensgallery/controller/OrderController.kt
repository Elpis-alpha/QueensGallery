package com.queensgallery.controller

import com.queensgallery.model.request.OrderCreateRequest
import com.queensgallery.model.request.OrderUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.service.OrderService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Order")
@RestController
@RequestMapping("/{stage}/order")
class OrderController(private val orderService: OrderService) {

    /** Checkout: public. */
    @PostMapping("/create")
    fun create(@Valid @RequestBody request: OrderCreateRequest, @PathVariable stage: String): BaseDataResponse {
        return orderService.create(request)
    }

    /** The confirmation page. See the TODO in OrderService.read before launch. */
    @GetMapping("/{orderRef}")
    fun read(@PathVariable orderRef: String, @PathVariable stage: String): BaseDataResponse {
        return orderService.read(orderRef)
    }

    // TODO: owner only. This project has no auth yet, so this route is public. Protect it before it ships.
    @GetMapping
    fun list(@PathVariable stage: String): BaseDataResponse {
        return orderService.list()
    }

    // TODO: owner only. This project has no auth yet, so this route is public. Protect it before it ships.
    @PostMapping("/update")
    fun update(@Valid @RequestBody request: OrderUpdateRequest, @PathVariable stage: String): BaseDataResponse {
        return orderService.update(request)
    }
}
