package com.queensgallery.model.request

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern

/** The whole Settings page as it should be. Bands replace the old list. */
data class SettingUpdateRequest(
    @field:NotNull(message = "Place the shop pin")
    val shopLatitude: Double? = null,
    @field:NotNull(message = "Place the shop pin")
    val shopLongitude: Double? = null,
    @field:NotBlank(message = "Enter the pickup address")
    val pickupAddress: String = "",
    @field:Min(value = 0, message = "Notice needed must be 0 to 60 days")
    @field:Max(value = 60, message = "Notice needed must be 0 to 60 days")
    val noticeDays: Int = 1,
    @field:Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Dates must be yyyy-MM-dd")
    val orderDeadline: String? = null,
    @field:Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Dates must be yyyy-MM-dd")
    val lastDate: String? = null,
    val whatsapp: String? = null,
    val phone: String? = null,
    val instagram: String? = null,
    @field:NotEmpty(message = "Add at least one delivery band, or customers can only pick up")
    @field:Valid
    val bands: List<DeliveryBandRequest> = emptyList(),
)
