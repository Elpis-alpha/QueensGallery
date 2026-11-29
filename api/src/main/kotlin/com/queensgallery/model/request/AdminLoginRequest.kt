package com.queensgallery.model.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class AdminLoginRequest(
    @field:NotBlank(message = "Enter your email")
    @field:Email(message = "Check the email address")
    val email: String = "",
    @field:NotBlank(message = "Enter your password")
    val password: String = "",
)
