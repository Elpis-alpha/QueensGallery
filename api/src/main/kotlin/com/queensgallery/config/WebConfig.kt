package com.queensgallery.config

import com.queensgallery.security.OwnerAuthInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(private val ownerAuthInterceptor: OwnerAuthInterceptor) : WebMvcConfigurer {
    /** Reads the owner session on every route; enforces it on routes marked @OwnerOnly. */
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(ownerAuthInterceptor)
    }

    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedMethods("*")
            .allowedHeaders("*")
            .allowedOrigins("*")
            .exposedHeaders("Access-Control-Allow-Origin")
    }
}
