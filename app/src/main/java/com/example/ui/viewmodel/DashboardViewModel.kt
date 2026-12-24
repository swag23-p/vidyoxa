package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Announcement
import com.example.data.model.ClassSession
import com.example.data.model.ExamPaper
import com.example.data.model.ExamSubmission
import com.example.data.model.NoteClass
import com.example.data.model.NoteStream
import com.example.data.model.SessionStatus
import com.example.data.model.StudyNote
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.VidyoxaRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: VidyoxaRepository,
    private val currentUserId: String,
    private val activeRole: UserRole
) : ViewModel() {

    private companion object {
        const val TAG = "DashboardVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<List<T>>.asUiStateFlow(label: String): Flow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }

    private fun <T> Flow<List<T>>.toUiStateFlow(label: String): StateFlow<UiState<List<T>>> =
        this.asUiStateFlow(label)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val sessionsState: StateFlow<UiState<List<ClassSession>>> = when (activeRole) {
        UserRole.TEACHER -> repository.observeTeacherSessions(currentUserId)
        UserRole.STUDENT -> repository.observeMemberSessions(currentUserId)
    }.toUiStateFlow("sessions")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAllPublicAnnouncements().toUiStateFlow("announcements")

    val notesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeAllNotes().toUiStateFlow("notes")

    val examsState: StateFlow<UiState<List<ExamPaper>>> =
        repository.observeAllExams().toUiStateFlow("exams")

    @OptIn(ExperimentalCoroutinesApi::class)
    val myExamSubmissionsState: StateFlow<Map<String, ExamSubmission>> =
        if (activeRole == UserRole.STUDENT) {
            examsState
                .flatMapLatest { state ->
                    val exams = (state as? UiState.Success)?.data.orEmpty()
                    if (exams.isEmpty()) {
                        flowOf(emptyMap())
                    } else {
                        combine(
                            exams.map { exam ->
                                repository.observeMySubmission(exam.id, currentUserId)
                                    .catch { emit(null) }
                                    .map { sub -> exam.id to sub }
                            }
                        ) { pairs ->
                            pairs.mapNotNull { (examId, sub) -> sub?.let { examId to it } }.toMap()
                        }
                    }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = emptyMap()
                )
        } else {
            MutableStateFlow<Map<String, ExamSubmission>>(emptyMap()).asStateFlow()
        }

    private val _selectedExamIdForSubmissions = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val examSubmissionsState: StateFlow<UiState<List<ExamSubmission>>> =
        _selectedExamIdForSubmissions
            .flatMapLatest { examId ->
                if (examId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeExamSubmissions(examId).asUiStateFlow("exam submissions")
                }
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

    private val _newlyCreatedSession = MutableStateFlow<ClassSession?>(null)
    val newlyCreatedSession: StateFlow<ClassSession?> = _newlyCreatedSession.asStateFlow()

    fun scheduleSession(
        subject: String,
        topic: String,
        agenda: String,
        meetLink: String,
        scheduledAtEpochMs: Long,
        durationMinutes: Long,
        teacher: UserProfile
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.scheduleSession(
                subject = subject,
                topic = topic,
                agenda = agenda,
                meetLink = meetLink,
                scheduledAtEpochMs = scheduledAtEpochMs,
                durationMinutes = durationMinutes,
                teacher = teacher
            ).onSuccess { session ->
                _newlyCreatedSession.value = session
                _feedbackMessage.value = "Class & join link created."
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to schedule Meet."
            }
            _isBusy.value = false
        }
    }

    fun joinSessionByLink(rawLinkOrCode: String, onJoined: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.joinSessionByLink(rawLinkOrCode)
                .onSuccess { info ->
                    _feedbackMessage.value = "Joined \"${info.topic}\" (${info.subject})."
                    onJoined(info.sessionId)
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not join class."
                }
            _isBusy.value = false
        }
    }

    fun updateSessionStatus(sessionId: String, newStatus: SessionStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateSessionStatus(sessionId, newStatus)
                .onSuccess { _feedbackMessage.value = "Session status updated to ${newStatus.label}." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update status." }
            _isBusy.value = false
        }
    }

    fun deleteSession(session: ClassSession) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteSession(session)
                .onSuccess { _feedbackMessage.value = "Class Meet deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete class Meet." }
            _isBusy.value = false
        }
    }

    fun publishAnnouncement(
        title: String,
        body: String,
        authorName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.publishAnnouncement(title, body, authorName)
                .onSuccess { _feedbackMessage.value = "Notice published & notification sent to devices." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to publish notice." }
            _isBusy.value = false
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteAnnouncement(announcementId)
                .onSuccess { _feedbackMessage.value = "Notice deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete notice." }
            _isBusy.value = false
        }
    }

    fun deleteAllAnnouncements(announcementIds: List<String>) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteAllAnnouncements(announcementIds)
                .onSuccess { _feedbackMessage.value = "All notices deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete notices." }
            _isBusy.value = false
        }
    }

    fun uploadStudyNote(
        stream: NoteStream,
        classLevel: NoteClass,
        subject: String,
        title: String,
        content: String,
        resourceUrl: String,
        imageBase64: String,
        pdf: com.example.util.LoadedPdf?,
        authorName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.uploadStudyNote(
                stream = stream,
                classLevel = classLevel,
                subject = subject,
                title = title,
                content = content,
                resourceUrl = resourceUrl,
                imageBase64 = imageBase64,
                pdf = pdf,
                authorName = authorName
            )
                .onSuccess { _feedbackMessage.value = "${classLevel.label} ${stream.label} note uploaded for students." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to upload note." }
            _isBusy.value = false
        }
    }

    fun loadNotePdf(
        note: StudyNote,
        onLoaded: (ByteArray) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.loadNotePdfBytes(note.id)
                .onSuccess { bytes -> onLoaded(bytes) }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to open PDF." }
            _isBusy.value = false
        }
    }

    fun deleteStudyNote(noteId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteStudyNote(noteId)
                .onSuccess { _feedbackMessage.value = "Note deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete note." }
            _isBusy.value = false
        }
    }

    fun selectExamForSubmissions(examId: String?) {
        _selectedExamIdForSubmissions.value = examId
    }

    fun uploadExamPaper(
        subject: String,
        title: String,
        instructions: String,
        totalMarks: Long,
        questionImageBase64: String,
        authorName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.uploadExamPaper(
                subject = subject,
                title = title,
                instructions = instructions,
                totalMarks = totalMarks,
                questionImageBase64 = questionImageBase64,
                authorName = authorName
            )
                .onSuccess { _feedbackMessage.value = "Exam question paper uploaded." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to upload exam paper." }
            _isBusy.value = false
        }
    }

    fun submitExamAnswer(
        examId: String,
        studentName: String,
        answerText: String,
        answerImageBase64: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitExamAnswer(
                examId = examId,
                studentName = studentName,
                answerText = answerText,
                answerImageBase64 = answerImageBase64
            )
                .onSuccess { _feedbackMessage.value = "Answer sheet submitted to teacher." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to submit answer." }
            _isBusy.value = false
        }
    }

    fun reviewExamSubmission(
        examId: String,
        studentId: String,
        marksObtained: Long,
        teacherRemarks: String,
        reviewerName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.reviewExamSubmission(
                examId = examId,
                studentId = studentId,
                marksObtained = marksObtained,
                teacherRemarks = teacherRemarks,
                reviewerName = reviewerName
            )
                .onSuccess { _feedbackMessage.value = "Answer reviewed and marks saved." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save review." }
            _isBusy.value = false
        }
    }

    fun deleteExamPaper(examId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteExamPaper(examId)
                .onSuccess { _feedbackMessage.value = "Exam test deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete exam." }
            _isBusy.value = false
        }
    }

    fun dismissNewlyCreatedSession() {
        _newlyCreatedSession.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
