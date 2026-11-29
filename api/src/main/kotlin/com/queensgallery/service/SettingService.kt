package com.queensgallery.service

import com.queensgallery.exception.BadRequestException
import com.queensgallery.exception.SuspectedMalfunction
import com.queensgallery.model.entity.DeliveryBand
import com.queensgallery.model.entity.Setting
import com.queensgallery.model.request.SettingUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.model.response.DeliveryBandResponse
import com.queensgallery.model.response.SettingResponse
import com.queensgallery.repository.database.SettingRepository
import com.queensgallery.utility.PhoneUtil
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeParseException

@Service
class SettingService(
    private val settingRepository: SettingRepository,
) {

    fun read(): BaseDataResponse {
        val setting = settingRepository.read() ?: throw SuspectedMalfunction("Shop settings are missing.")
        return BaseDataResponse("00", "Success", toResponse(setting, settingRepository.readBands()))
    }

    // TODO: owner only, once auth exists.
    fun update(request: SettingUpdateRequest): BaseDataResponse {
        val current = settingRepository.read() ?: throw SuspectedMalfunction("Shop settings are missing.")

        val deadline = parseDate(request.orderDeadline)
        val lastDate = parseDate(request.lastDate)
        if (deadline != null && lastDate != null && lastDate < deadline) {
            throw BadRequestException("The last delivery day is before the last day to order.")
        }
        val upToKms = request.bands.map { it.upToKm!!.stripTrailingZeros() }
        if (upToKms.toSet().size != upToKms.size) throw BadRequestException("Two bands have the same distance.")

        val whatsapp = request.whatsapp?.trim()?.ifEmpty { null }?.let {
            PhoneUtil.any(it) ?: throw BadRequestException("Check the WhatsApp number, e.g. 0803 123 4567.")
        }
        val phone = request.phone?.trim()?.ifEmpty { null }?.let {
            PhoneUtil.any(it) ?: throw BadRequestException("Check the phone number, e.g. 0803 123 4567.")
        }

        val setting = Setting(
            settingId = current.settingId,
            settingShopLatitude = request.shopLatitude,
            settingShopLongitude = request.shopLongitude,
            settingPickupAddress = request.pickupAddress.trim(),
            settingNoticeDays = request.noticeDays,
            settingOrderDeadline = deadline?.toString(),
            settingLastDate = lastDate?.toString(),
            settingWhatsapp = whatsapp,
            settingPhone = phone,
            settingInstagram = instagramHandle(request.instagram),
        )
        val bands = request.bands.sortedBy { it.upToKm }.map { DeliveryBand(deliveryBandUpToKm = it.upToKm, deliveryBandFee = it.fee) }
        val updated = settingRepository.update(setting, bands) ?: throw SuspectedMalfunction("Shop settings are missing.")
        return BaseDataResponse("00", "Settings saved.", toResponse(updated, settingRepository.readBands()))
    }

    private fun parseDate(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null
        return try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            throw BadRequestException("$value isn't a real date.")
        }
    }

    /** Accepts "@name", "name" or a pasted profile link. */
    private fun instagramHandle(raw: String?): String? =
        raw?.trim()
            ?.replace(Regex("^https?://(www\\.)?instagram\\.com/", RegexOption.IGNORE_CASE), "")
            ?.removePrefix("@")
            ?.substringBefore("/")
            ?.ifEmpty { null }

    private fun toResponse(setting: Setting, bands: List<DeliveryBand>) = SettingResponse(
        shopLatitude = setting.settingShopLatitude,
        shopLongitude = setting.settingShopLongitude,
        pickupAddress = setting.settingPickupAddress,
        noticeDays = setting.settingNoticeDays,
        orderDeadline = setting.settingOrderDeadline,
        lastDate = setting.settingLastDate,
        whatsapp = setting.settingWhatsapp,
        phone = setting.settingPhone,
        instagram = setting.settingInstagram,
        bands = bands.map { DeliveryBandResponse(it.deliveryBandUpToKm, it.deliveryBandFee) },
    )
}
