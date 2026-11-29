package com.queensgallery.model.response

import java.math.BigDecimal

data class SettingResponse(
    val shopLatitude: Double? = null,
    val shopLongitude: Double? = null,
    val pickupAddress: String? = null,
    val noticeDays: Int? = null,
    val orderDeadline: String? = null,
    val lastDate: String? = null,
    val whatsapp: String? = null,
    val phone: String? = null,
    val instagram: String? = null,
    val bands: List<DeliveryBandResponse> = emptyList(),
)

data class DeliveryBandResponse(
    val upToKm: BigDecimal? = null,
    val fee: BigDecimal? = null,
)
