package com.example.quanlydanhbacanhan.data.local.entity

import androidx.room.ColumnInfo

data class RecentInteraction(
        val contactId: Int?,
        val name: String,
        @ColumnInfo(name = "phoneNumber") val phone: String,
        val email: String,
        val avatarUri: String? = null,
        val isFavorite: Boolean = false,
        val lastInteractedAt: Long
) {
    val phoneNumber: String
        get() = phone
}
