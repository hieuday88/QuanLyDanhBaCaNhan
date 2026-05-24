package com.example.quanlydanhbacanhan.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.local.entity.HistoryEntity
import com.example.quanlydanhbacanhan.data.local.entity.RecentInteraction
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name ASC") fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteContacts(): Flow<List<Contact>>

    @Query(
            "SELECT * FROM contacts WHERE name LIKE '%' || :searchQuery || '%' OR phoneNumber LIKE '%' || :searchQuery || '%' OR email LIKE '%' || :searchQuery || '%' ORDER BY name ASC"
    )
    fun searchContacts(searchQuery: String): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    suspend fun getContactById(contactId: Int): Contact?

    @Query("SELECT id FROM contacts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getContactIdByPhoneNumber(phoneNumber: String): Int?

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    suspend fun getAllContactsSnapshot(): List<Contact>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertContact(contact: Contact): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Update suspend fun updateContact(contact: Contact)

    @Query("UPDATE contacts SET isFavorite = :isFavorite WHERE id = :contactId")
    suspend fun updateFavorite(contactId: Int, isFavorite: Boolean)

    @Query("SELECT * FROM interaction_history WHERE contactId = :contactId ORDER BY timestamp DESC")
    fun getInteractionHistoryByContact(contactId: Int): Flow<List<HistoryEntity>>

    @Query(
            """
            SELECT
                h.phoneNumber AS phoneNumber,
                h.contactId AS contactId,
                COALESCE(c.name, h.phoneNumber) AS name,
                COALESCE(c.email, '') AS email,
                c.avatarUri AS avatarUri,
                COALESCE(c.isFavorite, 0) AS isFavorite,
                MAX(h.timestamp) AS lastInteractedAt
            FROM interaction_history h
            LEFT JOIN contacts c ON c.id = h.contactId
            GROUP BY h.phoneNumber, h.contactId
            ORDER BY lastInteractedAt DESC
            """
    )
    fun getRecentInteractions(): Flow<List<RecentInteraction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInteraction(history: HistoryEntity)

    @Query("DELETE FROM interaction_history WHERE contactId = :contactId")
    suspend fun deleteInteractionsByContactId(contactId: Int)

    @Query("DELETE FROM interaction_history WHERE phoneNumber = :phoneNumber")
    suspend fun deleteInteractionsByPhoneNumber(phoneNumber: String)

    @Query("UPDATE interaction_history SET contactId = :contactId WHERE phoneNumber = :phoneNumber")
    suspend fun relinkInteractionsByPhoneNumber(contactId: Int, phoneNumber: String)

    @Delete suspend fun deleteContact(contact: Contact)
}
