package com.example.quanlydanhbacanhan.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
        tableName = "interaction_history",
        foreignKeys =
                [
                        ForeignKey(
                                entity = ContactEntity::class,
                                parentColumns = ["id"],
                                childColumns = ["contactId"],
                                onDelete = ForeignKey.SET_NULL
                        )],
        indices = [Index("contactId")]
)
data class HistoryEntity(
        @PrimaryKey(autoGenerate = true) val id: Int = 0,
        val contactId: Int? = null,
        val phoneNumber: String,
        val type: String,
        val timestamp: Long
)
