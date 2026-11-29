package com.queensgallery.model.response.paystack

/** What Paystack returns when a payment is started: the page the buyer pays on. */
data class PaystackCheckout(
    val authorizationUrl: String,
    val reference: String,
)
