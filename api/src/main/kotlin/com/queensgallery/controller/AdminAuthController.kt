package com.queensgallery.controller

import com.queensgallery.model.request.AdminLoginRequest
import com.queensgallery.model.request.AdminPasswordChangeRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.model.response.BaseResponse
import com.queensgallery.security.CurrentAdmin
import com.queensgallery.security.OwnerOnly
import com.queensgallery.service.AdminAuthService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Admin")
@RestController
@RequestMapping("/{stage}/admin")
class AdminAuthController(private val adminAuthService: AdminAuthService) {

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: AdminLoginRequest,
        @RequestHeader("User-Agent", required = false) userAgent: String?,
        @PathVariable stage: String,
    ): BaseDataResponse {
        return adminAuthService.login(request, userAgent)
    }

    @OwnerOnly(allowTemporaryPassword = true)
    @PostMapping("/logout")
    fun logout(@RequestAttribute(CurrentAdmin.ATTRIBUTE) admin: CurrentAdmin, @PathVariable stage: String): BaseResponse {
        return adminAuthService.logout(admin)
    }

    @OwnerOnly(allowTemporaryPassword = true)
    @GetMapping("/me")
    fun me(@RequestAttribute(CurrentAdmin.ATTRIBUTE) admin: CurrentAdmin, @PathVariable stage: String): BaseDataResponse {
        return adminAuthService.me(admin)
    }

    @OwnerOnly(allowTemporaryPassword = true)
    @PostMapping("/password")
    fun changePassword(
        @Valid @RequestBody request: AdminPasswordChangeRequest,
        @RequestAttribute(CurrentAdmin.ATTRIBUTE) admin: CurrentAdmin,
        @PathVariable stage: String,
    ): BaseResponse {
        return adminAuthService.changePassword(admin, request)
    }
}
