package com.queensgallery.model.response.paystack

/** Paystack's own record of a payment, from its verify endpoint. Amounts are in kobo. */
data class PaystackVerification(
    val reference: String,
    /** "success", "failed", "abandoned", … Only "success" means the money arrived. */
    val status: String,
    val amountKobo: Long,
    val currency: String,
    val paidAt: String? = null,
    /** The order ref we put in the metadata when starting the payment. */
    val orderRef: String? = null,
)
