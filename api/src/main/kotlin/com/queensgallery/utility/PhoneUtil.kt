package com.queensgallery.utility

/**
 * Phone numbers, the same rules as the website (web/src/phone.ts).
 * Nigerian mobiles: 0803 123 4567, 803 123 4567, +234 803 123 4567, 2348031234567. Stored as +234…
 */
object PhoneUtil {
    private val separators = Regex("[\\s\\-().]")
    private val nigerianIntl = Regex("^\\+?234[789][01]\\d{8}$")
    private val nigerianLocal = Regex("^0[789][01]\\d{8}$")
    private val nigerianBare = Regex("^[789][01]\\d{8}$")
    private val international = Regex("^\\+[1-9]\\d{7,14}$")
    private val internationalZeros = Regex("^00[1-9]\\d{7,14}$")

    /** A Nigerian mobile number as +234…, or null if it isn't one. */
    fun nigerian(raw: String?): String? {
        val d = raw?.replace(separators, "") ?: return null
        return when {
            nigerianIntl.matches(d) -> "+" + d.removePrefix("+")
            nigerianLocal.matches(d) -> "+234" + d.substring(1)
            nigerianBare.matches(d) -> "+234$d"
            else -> null
        }
    }

    /** Nigerian, or any number written with its country code (buyers abroad). Null if neither. */
    fun any(raw: String?): String? {
        val d = raw?.replace(separators, "") ?: return null
        return nigerian(d) ?: when {
            international.matches(d) -> d
            internationalZeros.matches(d) -> "+" + d.substring(2)
            else -> null
        }
    }
}
