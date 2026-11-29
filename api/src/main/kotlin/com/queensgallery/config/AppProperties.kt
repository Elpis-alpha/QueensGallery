package com.queensgallery.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Bound from Secrets Manager (deployed) or application-dev.properties (local).
 * New key: add a field here, add it to each stage's secret and to application-example.properties.
 */
@ConfigurationProperties(prefix = "datasource")
data class DatasourceProperties(
    val url: String,
    val username: String,
    val password: String,
    val driverClassName: String = "org.postgresql.Driver",
    val defaultAutoCommit: Boolean = true,
    val hikari: HikariProperties = HikariProperties(),
)

data class HikariProperties(
    val connectionTestQuery: String = "SELECT 1",
    val transactionIsolation: String = "TRANSACTION_READ_COMMITTED",
    val maximumPoolSize: Int = 10,
    val minimumIdle: Int = 2,
)

@ConfigurationProperties(prefix = "app")
data class AppProps(
    val stage: String = "dev",
)

@ConfigurationProperties(prefix = "paystack")
data class PaystackProps(
    /** sk_test_… or sk_live_…. Never logged. Also the webhook signing key. */
    val secretKey: String? = null,
    val baseUrl: String = "https://api.paystack.co",
    /** Where Paystack sends the buyer after paying. "{ref}" becomes the order ref. */
    val callbackUrl: String? = null,
)

/**
 * Outgoing email through an SMTP relay (Brevo: smtp-relay.brevo.com, port 587, login and SMTP key from
 * Brevo, Settings, SMTP & API). Any SMTP provider works by changing these. Unset username = mail is skipped.
 */
/** Product photos (Cloudinary: Settings, API Keys). Unset = uploads are refused with a plain message. */
@ConfigurationProperties(prefix = "cloudinary")
data class CloudinaryProps(
    val cloudName: String? = null,
    val apiKey: String? = null,
    /** Signs uploads. Never sent to the browser or logged. */
    val apiSecret: String? = null,
    val folder: String = "queensgallery/products",
)

@ConfigurationProperties(prefix = "smtp")
data class SmtpProps(
    val host: String = "smtp-relay.brevo.com",
    val port: Int = 587,
    val username: String? = null,
    val password: String? = null,
    /** A sender verified in Brevo. Without her own domain, Brevo sends it as …@brevosend.com. */
    val fromEmail: String? = null,
    val fromName: String = "Queensgallery",
    /** Where customer replies go (her Gmail). */
    val replyTo: String? = null,
    /** Who gets the new-order alert. Defaults to [replyTo]. */
    val ownerEmail: String? = null,
)

@ConfigurationProperties(prefix = "scheduler")
data class SchedulerProps(
    /** Shared secret every EventBridge-called route requires in X-Dispatch-Key. Unset = refused. */
    val key: String? = null,
)

@ConfigurationProperties(prefix = "admin")
data class AdminProps(
    val bootstrap: BootstrapSection = BootstrapSection(),
) {
    data class BootstrapSection(
        val email: String? = null,
        val firstName: String? = null,
        val lastName: String? = null,
        /** Optional starting password (she must change it at first sign-in). Unset = a random one, emailed. */
        val password: String? = null,
    )
}
