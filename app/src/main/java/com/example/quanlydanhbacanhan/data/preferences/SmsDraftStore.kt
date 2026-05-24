package com.example.quanlydanhbacanhan.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val SMS_DRAFTS_PREFERENCES_NAME = "sms_drafts"

private val Context.smsDraftDataStore by preferencesDataStore(name = SMS_DRAFTS_PREFERENCES_NAME)

class SmsDraftStore(private val context: Context) {
    private fun draftKey(contactId: Int) = stringPreferencesKey("sms_draft_$contactId")

    fun draft(contactId: Int): Flow<String> {
        val key = draftKey(contactId)
        return context.smsDraftDataStore.data.map { preferences ->
            preferences[key] ?: ""
        }
    }

    suspend fun getDraft(contactId: Int): String {
        return draft(contactId).first()
    }

    suspend fun saveDraft(contactId: Int, value: String) {
        val trimmed = value.trimEnd()
        val key = draftKey(contactId)
        context.smsDraftDataStore.edit { preferences ->
            if (trimmed.isBlank()) {
                preferences.remove(key)
            } else {
                preferences[key] = trimmed
            }
        }
    }

    suspend fun clearDraft(contactId: Int) {
        val key = draftKey(contactId)
        context.smsDraftDataStore.edit { preferences ->
            preferences.remove(key)
        }
    }
}
