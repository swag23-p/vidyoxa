package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.AuthProfileRepository
import com.google.firebase.auth.FirebaseUser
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

class ProfileViewModel(
    private val authProfileRepository: AuthProfileRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "ProfileVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val profileState: StateFlow<UiState<UserProfile?>> = authProfileRepository
        .observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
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

    fun completeOnboarding(
        user: FirebaseUser,
        displayName: String,
        whatsappPhone: String,
        requestedRole: UserRole
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = authProfileRepository.completeOnboarding(
                user = user,
                displayName = displayName,
                whatsappPhone = whatsappPhone,
                requestedRole = requestedRole
            )
            result.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not complete account setup."
            }
            _isBusy.value = false
        }
    }

    fun switchPortalRole(newRole: UserRole) {
        viewModelScope.launch {
            _isBusy.value = true
            authProfileRepository.switchPortalRole(currentUserId, newRole)
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not switch portal."
                }
            _isBusy.value = false
        }
    }

    fun updateOwnProfile(displayName: String, whatsappPhone: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = authProfileRepository.updateOwnProfile(currentUserId, displayName, whatsappPhone)
            result.onSuccess {
                _feedbackMessage.value = "Profile updated."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not update profile."
            }
            _isBusy.value = false
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
