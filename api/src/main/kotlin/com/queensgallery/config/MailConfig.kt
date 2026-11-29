package com.queensgallery.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl

/** The SMTP connection, built from [SmtpProps] (stage-aware), not from spring.mail.*. */
@Configuration
class MailConfig {

    @Bean
    fun javaMailSender(smtpProps: SmtpProps): JavaMailSender =
        JavaMailSenderImpl().apply {
            host = smtpProps.host
            port = smtpProps.port
            username = smtpProps.username
            password = smtpProps.password
            defaultEncoding = "UTF-8"
            javaMailProperties.apply {
                put("mail.transport.protocol", "smtp")
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.starttls.required", "true")
                put("mail.smtp.connectiontimeout", "10000")
                put("mail.smtp.timeout", "10000")
                put("mail.smtp.writetimeout", "10000")
            }
        }
}
