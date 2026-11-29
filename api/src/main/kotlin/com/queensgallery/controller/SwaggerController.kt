package com.queensgallery.controller

import io.swagger.v3.oas.annotations.Hidden
import org.springframework.core.io.ClassPathResource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Serves self-contained Swagger UI and Scalar pages that load their assets from a CDN and read the
 * spec from `/v3/api-docs`. springdoc's bundled UI ships its assets via webjars, which fail to
 * render under the AWS Lambda servlet container.
 */
@Hidden
@RestController
class SwaggerController {

    @GetMapping("/swagger-ui.html", produces = [MediaType.TEXT_HTML_VALUE])
    fun swaggerUi(): ResponseEntity<String> = serve()

    @GetMapping("/swagger-ui/index.html", produces = [MediaType.TEXT_HTML_VALUE])
    fun swaggerUiIndex(): ResponseEntity<String> = serve()

    @GetMapping("/docs", produces = [MediaType.TEXT_HTML_VALUE])
    fun scalar(): ResponseEntity<String> = serve("static/scalar.html")

    private fun serve(page: String = "static/swagger-ui.html"): ResponseEntity<String> {
        val content = ClassPathResource(page)
            .inputStream.bufferedReader().use { it.readText() }
        return ResponseEntity.ok(content)
    }
}
