package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.VidyoxaRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OwnerDashboardViewModel(
    private val repository: VidyoxaRepository
) : ViewModel() {

    private companion object {
        const val TAG = "OwnerDashboardVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val usersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllRegisteredUsers()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing users directory", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load users directory"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun deleteUser(profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteUserAccountByOwner(profile.userId.ifBlank { profile.id })
                .onSuccess {
                    _feedbackMessage.value = "Removed ${profile.displayName.ifBlank { "user" }} (${profile.parsedRole.name.lowercase()})."
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Failed to delete user."
                }
            _isBusy.value = false
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
