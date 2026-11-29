package com.queensgallery.controller

import com.queensgallery.model.request.SettingUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.service.SettingService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/** The one settings row. It is seeded by a migration, so there is no create. */
@Tag(name = "Setting")
@RestController
@RequestMapping("/{stage}/setting")
class SettingController(private val settingService: SettingService) {

    /** Public: the shop needs the delivery bands, dates and contact details. */
    @GetMapping
    fun read(@PathVariable stage: String): BaseDataResponse {
        return settingService.read()
    }

    // TODO: owner only. This project has no auth yet, so this route is public. Protect it before it ships.
    @PostMapping("/update")
    fun update(@Valid @RequestBody request: SettingUpdateRequest, @PathVariable stage: String): BaseDataResponse {
        return settingService.update(request)
    }
}
