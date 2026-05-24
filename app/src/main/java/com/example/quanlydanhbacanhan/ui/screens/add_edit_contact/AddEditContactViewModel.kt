package com.example.quanlydanhbacanhan.ui.screens.add_edit_contact

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import com.example.quanlydanhbacanhan.utils.ValidationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditContactUiState(
    val contactId: Int = -1,
    val name: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val avatarUri: String = "",
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false
)

sealed interface AddEditContactEvent {
    data class ShowSnackbar(val message: String) : AddEditContactEvent
    data class ShowSnackbarAndClose(val message: String) : AddEditContactEvent
}

@HiltViewModel
class AddEditContactViewModel @Inject constructor(
    private val application: Application,
    private val repository: ContactRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val contactId: Int = savedStateHandle.get<Int>("contactId") ?: -1
    private val prefilledPhoneNumber: String = savedStateHandle.get<String>("phoneNumber").orEmpty()

    private val _uiState =
        MutableStateFlow(
            AddEditContactUiState(
                contactId = contactId,
                phoneNumber = if (contactId == -1) prefilledPhoneNumber else "",
                isEditMode = contactId != -1
            )
        )
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddEditContactEvent>()
    val events = _events.asSharedFlow()

    init {
        if (contactId == -1) {
            _uiState.update { it.copy(isLoading = false) }
        } else {
            loadContact()
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onPhoneNumberChanged(phoneNumber: String) {
        _uiState.update { it.copy(phoneNumber = phoneNumber) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onAvatarUriChanged(avatarUri: String) {
        _uiState.update { it.copy(avatarUri = avatarUri) }
    }

    fun onFavoriteChanged(isFavorite: Boolean) {
        _uiState.update { it.copy(isFavorite = isFavorite) }
    }

    fun saveContact() {
        viewModelScope.launch {
            val current = _uiState.value
            val name = current.name.trim()
            val phoneNumber = current.phoneNumber.trim()
            val email = current.email.trim()

            when {
                !ValidationUtils.isNameValid(name) -> {
                    _events.emit(
                        AddEditContactEvent.ShowSnackbar(
                            application.getString(R.string.validation_name_required)
                        )
                    )
                    return@launch
                }
                !ValidationUtils.isPhoneNumberValid(phoneNumber) -> {
                    _events.emit(
                        AddEditContactEvent.ShowSnackbar(
                            application.getString(R.string.validation_phone_required)
                        )
                    )
                    return@launch
                }
                !ValidationUtils.isEmailValid(email) -> {
                    _events.emit(
                        AddEditContactEvent.ShowSnackbar(
                            application.getString(R.string.validation_email_invalid)
                        )
                    )
                    return@launch
                }
            }

            _uiState.update { it.copy(isSaving = true) }

            val contact =
                Contact(
                    id = if (current.isEditMode) current.contactId else 0,
                    name = name,
                    phone = phoneNumber,
                    email = email,
                    avatarUri = current.avatarUri.ifBlank { null },
                    isFavorite = current.isFavorite
                )

            runCatching {
                if (current.isEditMode) {
                    repository.updateContact(contact)
                } else {
                    repository.insertContact(contact)
                }
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false) }
                _events.emit(
                    AddEditContactEvent.ShowSnackbarAndClose(
                        application.getString(R.string.contact_saved)
                    )
                )
            }.onFailure {
                _uiState.update { it.copy(isSaving = false) }
                _events.emit(
                    AddEditContactEvent.ShowSnackbar(
                        application.getString(R.string.contact_save_failed)
                    )
                )
            }
        }
    }

    private fun loadContact() {
        viewModelScope.launch {
            val contact =
                runCatching { repository.getContactById(contactId) }
                    .getOrElse {
                        _uiState.update { it.copy(isLoading = false) }
                        _events.emit(
                            AddEditContactEvent.ShowSnackbarAndClose(
                                application.getString(R.string.contact_load_failed)
                            )
                        )
                        return@launch
                    }

            if (contact == null) {
                _uiState.update { it.copy(isLoading = false) }
                _events.emit(
                    AddEditContactEvent.ShowSnackbarAndClose(
                        application.getString(R.string.contact_not_found)
                    )
                )
                return@launch
            }

            _uiState.update {
                it.copy(
                    name = contact.name,
                    phoneNumber = contact.phoneNumber,
                    email = contact.email,
                    avatarUri = contact.avatarUri.orEmpty(),
                    isFavorite = contact.isFavorite,
                    isLoading = false
                )
            }
        }
    }
}
