package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClassSession
import com.example.data.model.ConceptPoll
import com.example.data.model.DoubtItem
import com.example.data.model.PracticeQuizResult
import com.example.data.model.PreClassWarmupResult
import com.example.data.model.SessionStatus
import com.example.data.model.StudySummaryResult
import com.example.data.model.UiState
import com.example.data.repository.AiStudyRepository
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

sealed interface AiGenState<out T> {
    data object Idle : AiGenState<Nothing>
    data object Loading : AiGenState<Nothing>
    data class Success<T>(val data: T) : AiGenState<T>
    data class Error(val message: String) : AiGenState<Nothing>
}

class SessionWorkspaceViewModel(
    private val repository: VidyoxaRepository,
    private val aiRepository: AiStudyRepository,
    private val sessionId: String
) : ViewModel() {

    private companion object {
        const val TAG = "SessionWorkspaceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val sessionState: StateFlow<UiState<ClassSession?>> = repository.observeSession(sessionId)
        .map<ClassSession?, UiState<ClassSession?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing session", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load session"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val doubtsState: StateFlow<UiState<List<DoubtItem>>> = repository.observeDoubts(sessionId)
        .map<List<DoubtItem>, UiState<List<DoubtItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing doubts", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load doubts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val pollsState: StateFlow<UiState<List<ConceptPoll>>> = repository.observePolls(sessionId)
        .map<List<ConceptPoll>, UiState<List<ConceptPoll>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing polls", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load polls"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _summaryState = MutableStateFlow<AiGenState<StudySummaryResult>>(AiGenState.Idle)
    val summaryState: StateFlow<AiGenState<StudySummaryResult>> = _summaryState.asStateFlow()

    private val _quizState = MutableStateFlow<AiGenState<PracticeQuizResult>>(AiGenState.Idle)
    val quizState: StateFlow<AiGenState<PracticeQuizResult>> = _quizState.asStateFlow()

    private val _warmupState = MutableStateFlow<AiGenState<PreClassWarmupResult>>(AiGenState.Idle)
    val warmupState: StateFlow<AiGenState<PreClassWarmupResult>> = _warmupState.asStateFlow()

    private val _quizSelections = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val quizSelections: StateFlow<Map<Int, Int>> = _quizSelections.asStateFlow()

    private val _quizSubmitted = MutableStateFlow(false)
    val quizSubmitted: StateFlow<Boolean> = _quizSubmitted.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun submitDoubt(
        session: ClassSession,
        question: String,
        anonymousPost: Boolean,
        studentName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitDoubt(session, question, anonymousPost, studentName)
                .onSuccess { _feedbackMessage.value = "Question posted to Doubt Queue." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to post question." }
            _isBusy.value = false
        }
    }

    fun markDoubtAnswered(doubtId: String, reply: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.markDoubtAnswered(sessionId, doubtId, reply)
                .onSuccess { _feedbackMessage.value = "Marked as answered." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update doubt." }
            _isBusy.value = false
        }
    }

    fun createPoll(
        session: ClassSession,
        question: String,
        options: List<String>,
        correctOptionIndex: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createPoll(session, question, options, correctOptionIndex)
                .onSuccess { _feedbackMessage.value = "Concept Check launched." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to launch Concept Check." }
            _isBusy.value = false
        }
    }

    fun togglePollActive(pollId: String, active: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.togglePollActive(sessionId, pollId, active)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update poll." }
            _isBusy.value = false
        }
    }

    fun votePoll(pollId: String, optionIndex: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.votePoll(sessionId, pollId, optionIndex)
                .onSuccess { _feedbackMessage.value = "Vote recorded." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to record vote." }
            _isBusy.value = false
        }
    }

    fun saveNotes(notes: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateSessionNotes(sessionId, notes)
                .onSuccess { _feedbackMessage.value = "Class notes saved." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save notes." }
            _isBusy.value = false
        }
    }

    fun updateStatus(status: SessionStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateSessionStatus(sessionId, status)
                .onSuccess { _feedbackMessage.value = "Session status: ${status.label}" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update status." }
            _isBusy.value = false
        }
    }

    fun generateSummary(session: ClassSession) {
        viewModelScope.launch {
            _summaryState.value = AiGenState.Loading
            aiRepository.generateStructuredSummary(
                subject = session.subject,
                topic = session.topic,
                agenda = session.agenda,
                notes = session.notes
            ).onSuccess {
                _summaryState.value = AiGenState.Success(it)
            }.onFailure { err ->
                _summaryState.value = AiGenState.Error(err.localizedMessage ?: "Failed to generate summary.")
            }
        }
    }

    fun generateQuiz(session: ClassSession) {
        viewModelScope.launch {
            _quizState.value = AiGenState.Loading
            _quizSelections.value = emptyMap()
            _quizSubmitted.value = false
            aiRepository.generatePracticeQuiz(
                subject = session.subject,
                topic = session.topic,
                agenda = session.agenda,
                notes = session.notes
            ).onSuccess {
                _quizState.value = AiGenState.Success(it)
            }.onFailure { err ->
                _quizState.value = AiGenState.Error(err.localizedMessage ?: "Failed to generate quiz.")
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        if (_quizSubmitted.value) return
        _quizSelections.value = _quizSelections.value + (questionIndex to optionIndex)
    }

    fun submitQuiz() {
        _quizSubmitted.value = true
    }

    fun resetQuizAnswers() {
        _quizSelections.value = emptyMap()
        _quizSubmitted.value = false
    }

    fun generateWarmup(session: ClassSession) {
        viewModelScope.launch {
            _warmupState.value = AiGenState.Loading
            aiRepository.generatePreClassWarmup(
                subject = session.subject,
                topic = session.topic,
                agenda = session.agenda,
                notes = session.notes
            ).onSuccess {
                _warmupState.value = AiGenState.Success(it)
            }.onFailure { err ->
                _warmupState.value = AiGenState.Error(err.localizedMessage ?: "Failed to generate warm-up.")
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
