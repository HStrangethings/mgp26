package com.nyp.scaffoldingapp.ui.components

import java.util.Locale

/**
 * Input checks shared by the Settings and Transfer forms.
 *
 * Each one returns an error message, or null when the input is fine.
 * An empty field also returns null: no message while the user has not
 * typed anything yet (Week 6). The Submit button stays disabled instead.
 */

/** Letters and spaces only, 2 to 40 characters. */
fun validateName(input: String): String? {
    val trimmed = input.trim()
    return when {
        trimmed.isEmpty() -> null
        !trimmed.all { it.isLetter() || it == ' ' } -> "Use letters and spaces only"
        trimmed.length < 2 -> "Name is too short"
        trimmed.length > 40 -> "Name is too long (max 40 characters)"
        else -> null
    }
}

/**
 * A dollar amount above 0, with at most 2 decimal places.
 * [max] is optional: pass it to set an upper limit.
 */
fun validateAmount(input: String, max: Double? = null): String? {
    val trimmed = input.trim()
    val amount = trimmed.toDoubleOrNull()            // null if it is not a number
    return when {
        trimmed.isEmpty() -> null
        amount == null -> "Enter a number, e.g. 250.50"
        trimmed.substringAfter('.', "").length > 2 -> "Use at most 2 decimal places"
        amount <= 0 -> "Must be more than $0"
        max != null && amount > max -> "The most you can do is $%,.0f".format(Locale.US, max)
        else -> null
    }
}

/** Exactly 10 digits, like a (pretend) bank account number. */
fun validateAccountNumber(input: String): String? {
    val trimmed = input.trim()
    return when {
        trimmed.isEmpty() -> null
        !trimmed.all { it.isDigit() } -> "Digits only, no spaces or dashes"
        trimmed.length != 10 -> "Account numbers are 10 digits (you have ${trimmed.length})"
        else -> null
    }
}
