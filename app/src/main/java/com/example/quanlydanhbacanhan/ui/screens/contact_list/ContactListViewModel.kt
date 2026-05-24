package com.example.quanlydanhbacanhan.ui.screens.contact_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ContactListViewModel @Inject constructor(private val repository: ContactRepository) :
        ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            kotlinx.coroutines.delay(600)
            _isLoading.value = false
        }
    }

    val contacts =
            combine(repository.getAllContacts(), _searchQuery) { contacts, query ->
                        contacts.filterBy(query)
                    }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteCount =
            repository
                    .getFavoriteContacts()
                    .map { it.size }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onToggleFavorite(contactId: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.updateFavorite(contactId, isFavorite) }
    }

    fun onDeleteContact(contact: Contact) {
        viewModelScope.launch { repository.deleteContact(contact) }
    }

    fun recordInteraction(contactId: Int, type: String) {
        viewModelScope.launch {
            repository.insertInteraction(contactId, type)
        }
    }
}

private fun List<Contact>.filterBy(query: String): List<Contact> {
    val normalizedQuery = query.trim()
    if (normalizedQuery.isBlank()) return this

    return filter { contact ->
        contact.name.contains(normalizedQuery, ignoreCase = true) ||
                contact.phoneNumber.contains(normalizedQuery, ignoreCase = true) ||
                contact.email.contains(normalizedQuery, ignoreCase = true)
    }
}
