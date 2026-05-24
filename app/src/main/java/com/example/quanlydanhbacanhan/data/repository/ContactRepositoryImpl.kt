package com.example.quanlydanhbacanhan.data.repository

import com.example.quanlydanhbacanhan.data.local.dao.ContactDao
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.local.entity.HistoryEntity
import com.example.quanlydanhbacanhan.data.local.entity.RecentInteraction
import kotlinx.coroutines.flow.Flow

class ContactRepositoryImpl(private val dao: ContactDao) : ContactRepository {
    override fun getAllContacts(): Flow<List<Contact>> {
        return dao.getAllContacts()
    }

    override fun getFavoriteContacts(): Flow<List<Contact>> {
        return dao.getFavoriteContacts()
    }

    override fun getRecentInteractions(): Flow<List<RecentInteraction>> {
        return dao.getRecentInteractions()
    }

    override fun searchContacts(query: String): Flow<List<Contact>> {
        return dao.searchContacts(query)
    }

    override suspend fun getAllContactsSnapshot(): List<Contact> {
        return dao.getAllContactsSnapshot()
    }

    override suspend fun getContactById(id: Int): Contact? {
        return dao.getContactById(id)
    }

    override suspend fun insertContact(contact: Contact) {
        val insertedId = dao.insertContact(contact)
        if (insertedId > 0L) {
            dao.relinkInteractionsByPhoneNumber(insertedId.toInt(), contact.phoneNumber.trim())
        }
    }

    override suspend fun updateContact(contact: Contact) {
        dao.updateContact(contact)
        dao.relinkInteractionsByPhoneNumber(contact.id, contact.phoneNumber.trim())
    }

    override suspend fun updateFavorite(contactId: Int, isFavorite: Boolean) {
        dao.updateFavorite(contactId, isFavorite)
    }

    override suspend fun insertInteraction(contactId: Int, type: String, timestamp: Long) {
        val contact = dao.getContactById(contactId) ?: return
        dao.insertInteraction(
                HistoryEntity(
                        contactId = contactId,
                        phoneNumber = contact.phoneNumber,
                        type = type,
                        timestamp = timestamp
                )
        )
    }

    override suspend fun insertDialerCall(phoneNumber: String, timestamp: Long) {
        insertDialerInteraction(phoneNumber = phoneNumber, type = "CALL", timestamp = timestamp)
    }

    override suspend fun insertDialerInteraction(phoneNumber: String, type: String, timestamp: Long) {
        val normalizedNumber = phoneNumber.trim()
        if (normalizedNumber.isBlank()) return

        val contactId = dao.getContactIdByPhoneNumber(normalizedNumber)
        dao.insertInteraction(
                HistoryEntity(
                        contactId = contactId,
                        phoneNumber = normalizedNumber,
                        type = type,
                        timestamp = timestamp
                )
        )
    }

    override suspend fun deleteRecentInteraction(contactId: Int?, phoneNumber: String) {
        val normalizedNumber = phoneNumber.trim()

        if (contactId != null) {
            dao.deleteInteractionsByContactId(contactId)
            if (normalizedNumber.isNotBlank()) {
                dao.deleteInteractionsByPhoneNumber(normalizedNumber)
            }
        } else if (normalizedNumber.isNotBlank()) {
            dao.deleteInteractionsByPhoneNumber(normalizedNumber)
        }
    }

    override suspend fun deleteContact(contact: Contact) {
        dao.deleteContact(contact)
    }
}
