package com.example.quanlydanhbacanhan.ui.screens.dialer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DialerUiState(val enteredNumber: String = "")

@HiltViewModel
class DialerViewModel @Inject constructor(private val repository: ContactRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(DialerUiState())
    val uiState: StateFlow<DialerUiState> = _uiState.asStateFlow()

    fun appendCharacter(value: String) {
        _uiState.update { it.copy(enteredNumber = it.enteredNumber + value) }
    }

    fun removeLastCharacter() {
        _uiState.update { current ->
            current.copy(enteredNumber = current.enteredNumber.dropLast(1))
        }
    }

    fun clearNumber() {
        _uiState.update { it.copy(enteredNumber = "") }
    }

    fun recordDialerCall(phoneNumber: String) {
        viewModelScope.launch { repository.insertDialerCall(phoneNumber) }
    }
}
