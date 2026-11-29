package com.queensgallery.model.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AdminPasswordChangeRequest(
    @field:NotBlank(message = "Enter your current password")
    val currentPassword: String = "",
    @field:Size(min = 8, max = 64, message = "Use 8 to 64 characters for the new password")
    val newPassword: String = "",
)
