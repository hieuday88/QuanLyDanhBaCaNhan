package com.example.quanlydanhbacanhan.data.repository

import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.local.entity.RecentInteraction
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun getAllContacts(): Flow<List<Contact>>

    fun getFavoriteContacts(): Flow<List<Contact>>

    fun getRecentInteractions(): Flow<List<RecentInteraction>>

    fun searchContacts(query: String): Flow<List<Contact>>

    suspend fun getAllContactsSnapshot(): List<Contact>

    suspend fun getContactById(id: Int): Contact?

    suspend fun insertContact(contact: Contact)

    suspend fun updateContact(contact: Contact)

    suspend fun updateFavorite(contactId: Int, isFavorite: Boolean)

    suspend fun insertInteraction(
            contactId: Int,
            type: String,
            timestamp: Long = System.currentTimeMillis()
    )

        suspend fun insertDialerCall(
            phoneNumber: String,
            timestamp: Long = System.currentTimeMillis()
        )

    suspend fun insertDialerInteraction(
            phoneNumber: String,
            type: String,
            timestamp: Long = System.currentTimeMillis()
    )

    suspend fun deleteRecentInteraction(contactId: Int?, phoneNumber: String)

    suspend fun deleteContact(contact: Contact)
}
