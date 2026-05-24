package com.example.quanlydanhbacanhan.domain.usecase

import com.example.quanlydanhbacanhan.domain.model.Contact
import com.example.quanlydanhbacanhan.domain.repository.ContactRepository

class AddContactUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(contact: Contact) {
        repository.addContact(contact)
    }
}
