package com.example.quanlydanhbacanhan.ui.screens.settings

import androidx.annotation.StringRes
import com.example.quanlydanhbacanhan.R

enum class AppLanguage(val code: String, @StringRes val displayNameRes: Int) {
    VIETNAMESE("vi", R.string.language_vietnamese),
    ENGLISH("en", R.string.language_english);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: VIETNAMESE
    }
}
