package com.example.quanlydanhbacanhan.domain.usecase

import com.example.quanlydanhbacanhan.domain.model.Contact
import com.example.quanlydanhbacanhan.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow

class GetContactsUseCase(private val repository: ContactRepository) {
    operator fun invoke(): Flow<List<Contact>> {
        return repository.getContacts()
    }
}
