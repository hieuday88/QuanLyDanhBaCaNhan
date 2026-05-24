package com.example.quanlydanhbacanhan.utils

import android.util.Patterns

object ValidationUtils {
    fun isNameValid(name: String): Boolean {
        return name.trim().isNotEmpty()
    }

    fun isPhoneNumberValid(phoneNumber: String): Boolean {
        return phoneNumber.trim().isNotEmpty()
    }

    fun isEmailValid(email: String): Boolean {
        val value = email.trim()
        return value.isEmpty() || Patterns.EMAIL_ADDRESS.matcher(value).matches()
    }
}
