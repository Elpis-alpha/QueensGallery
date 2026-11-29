package com.queensgallery.config

import com.queensgallery.utility.ApiUtil
import okhttp3.OkHttpClient
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

@Configuration
@EnableConfigurationProperties(
    AppProps::class,
    SmtpProps::class,
    PaystackProps::class,
    CloudinaryProps::class,
    SchedulerProps::class,
    AdminProps::class,
)
class AppBeansConfig {

    @Bean
    fun apiUtil(okHttpClient: OkHttpClient): ApiUtil = ApiUtil(okHttpClient)

    /** The business clock: "today" means today in Lagos. Tests pass a fixed one. */
    @Bean
    fun clock(): Clock = Clock.system(ZoneId.of("Africa/Lagos"))
}
