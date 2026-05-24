package com.example.quanlydanhbacanhan.ui.screens.contact_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactDetailUiState(
        val contactId: Int = -1,
        val contact: Contact? = null,
        val isLoading: Boolean = true
)

@HiltViewModel
class ContactDetailViewModel
@Inject
constructor(private val repository: ContactRepository, savedStateHandle: SavedStateHandle) :
        ViewModel() {

    private val contactId: Int = savedStateHandle.get<Int>("contactId") ?: -1

    private val _uiState = MutableStateFlow(ContactDetailUiState(contactId = contactId))
    val uiState = _uiState.asStateFlow()

    init {
        loadContact()
    }

    private fun loadContact() {
        viewModelScope.launch {
            val contact = repository.getContactById(contactId)
            _uiState.update { currentState ->
                currentState.copy(contact = contact, isLoading = false)
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val contact = _uiState.value.contact ?: return@launch
            repository.updateFavorite(contact.id, !contact.isFavorite)
            loadContact()
        }
    }

    fun recordInteraction(type: String) {
        viewModelScope.launch {
            val contact = _uiState.value.contact ?: return@launch
            repository.insertInteraction(contact.id, type)
        }
    }

    fun buildShareText(contact: Contact): String =
        buildString {
            appendLine(contact.name)
            appendLine(contact.phoneNumber)
            if (contact.email.isNotBlank()) {
                appendLine(contact.email)
            }
        }.trim()

    fun buildQrPayload(contact: Contact): String =
        buildString {
            appendLine("BEGIN:VCARD")
            appendLine("VERSION:3.0")
            appendLine("FN:${contact.name}")
            appendLine("TEL:${contact.phoneNumber}")
            if (contact.email.isNotBlank()) {
                appendLine("EMAIL:${contact.email}")
            }
            append("END:VCARD")
        }
}
