package com.example.quanlydanhbacanhan.domain.repository

import com.example.quanlydanhbacanhan.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun getContacts(): Flow<List<Contact>>

    suspend fun addContact(contact: Contact)

    suspend fun toggleFavorite(contactId: Int, isFavorite: Boolean)
}
