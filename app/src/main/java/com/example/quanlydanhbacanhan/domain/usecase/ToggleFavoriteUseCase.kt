package com.example.quanlydanhbacanhan.domain.usecase

import com.example.quanlydanhbacanhan.domain.repository.ContactRepository

class ToggleFavoriteUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(contactId: Int, isFavorite: Boolean) {
        repository.toggleFavorite(contactId, isFavorite)
    }
}
