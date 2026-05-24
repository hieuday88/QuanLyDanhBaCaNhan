package com.example.quanlydanhbacanhan.domain.model

enum class InteractionType {
    CALL,
    SMS,
    EMAIL
}

data class InteractionHistory(
        val id: Int = 0,
        val contactId: Int,
        val type: InteractionType,
        val timestamp: Long
)