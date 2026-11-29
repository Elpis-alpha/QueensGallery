package com.queensgallery.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {

    @Bean
    fun queensgalleryOpenAPI(): OpenAPI {
        val localhost = Server().apply {
            url = "/"
            description = "Localhost"
        }
        return OpenAPI()
            .info(
                Info()
                    .title("Queensgallery API")
                    .description("Queensgallery API Documentation")
                    .version("1.0.0")
            )
            .servers(listOf(localhost))
    }
}
