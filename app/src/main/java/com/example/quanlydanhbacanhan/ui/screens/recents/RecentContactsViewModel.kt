package com.example.quanlydanhbacanhan.ui.screens.recents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quanlydanhbacanhan.data.local.entity.RecentInteraction
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RecentContactsViewModel @Inject constructor(private val repository: ContactRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val recentContacts =
            combine(repository.getRecentInteractions(), _searchQuery) { contacts, query ->
                        val normalizedQuery = query.trim()
                        if (normalizedQuery.isBlank()) {
                            contacts
                        } else {
                            contacts.filterBy(normalizedQuery)
                        }
                    }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun recordInteraction(recentInteraction: RecentInteraction, type: String) {
        viewModelScope.launch {
            val contactId = recentInteraction.contactId
            if (contactId != null) {
                repository.insertInteraction(contactId = contactId, type = type)
            } else {
                repository.insertDialerInteraction(phoneNumber = recentInteraction.phoneNumber, type = type)
            }
        }
    }

    fun removeFromRecents(recentInteraction: RecentInteraction) {
        viewModelScope.launch {
            repository.deleteRecentInteraction(
                    contactId = recentInteraction.contactId,
                    phoneNumber = recentInteraction.phoneNumber
            )
        }
    }
}

private fun List<RecentInteraction>.filterBy(query: String): List<RecentInteraction> = filter {
    it.name.contains(query, ignoreCase = true) ||
            it.phoneNumber.contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true)
}
