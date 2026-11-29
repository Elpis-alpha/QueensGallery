package com.queensgallery.config

import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.core.task.SyncTaskExecutor
import org.springframework.core.task.TaskExecutor
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

private val logger = KotlinLogging.logger {}

@Configuration
@EnableAsync
class AsyncConfig {

    /**
     * Lambda profile: SyncTaskExecutor. Background threads inside Lambda may be
     * frozen the moment the request handler returns, so async work must run on
     * the request thread to guarantee completion.
     */
    @Bean("taskExecutor")
    @Profile("lambda")
    fun lambdaTaskExecutor(): TaskExecutor {
        logger.info { "Configuring SyncTaskExecutor for Lambda environment" }
        return SyncTaskExecutor()
    }

    @Bean("taskExecutor")
    @Profile("!lambda")
    fun defaultTaskExecutor(): TaskExecutor {
        logger.info { "Configuring ThreadPoolTaskExecutor for standard environment" }
        return ThreadPoolTaskExecutor().apply {
            corePoolSize = 2
            maxPoolSize = 5
            queueCapacity = 100
            setThreadNamePrefix("async-")
            initialize()
        }
    }
}
