package com.example.quanlydanhbacanhan.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
        @PrimaryKey(autoGenerate = true) val id: Int = 0,
        val name: String,
        @ColumnInfo(name = "phoneNumber") val phone: String,
        val email: String,
        val avatarUri: String? = null,
        val isFavorite: Boolean = false
) {
        // Backward-compatible accessor for existing UI/data code.
        val phoneNumber: String
                get() = phone
}

typealias Contact = ContactEntity
