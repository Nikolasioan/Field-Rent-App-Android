package com.sportspot.app.feature.auth.components

import android.util.Patterns
import com.sportspot.app.R

/** Client-side checks give instant feedback; the server validates everything again. */
object Validation {
    fun email(value: String): Int? = when {
        value.isBlank() -> R.string.validation_required
        !Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches() -> R.string.validation_email
        else -> null
    }

    fun password(value: String): Int? = when {
        value.length < 8 -> R.string.validation_password_length
        value.none { it.isLetter() } || value.none { it.isDigit() } -> R.string.validation_password_mix
        else -> null
    }

    fun required(value: String): Int? = if (value.isBlank()) R.string.validation_required else null

    fun phone(value: String, required: Boolean = false): Int? = when {
        value.isBlank() -> if (required) R.string.validation_required else null
        !Regex("^\\+?[0-9 ()\\-]{6,31}$").matches(value.trim()) -> R.string.validation_phone
        else -> null
    }
}
