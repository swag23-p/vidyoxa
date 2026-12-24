package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole {
    TEACHER,
    STUDENT;

    companion object {
        fun fromRaw(raw: String?): UserRole = when (raw) {
            "TEACHER", "OWNER" -> TEACHER
            else -> STUDENT
        }
    }
}

enum class SessionStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live Meet"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String?): SessionStatus =
            entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

enum class DoubtStatus(val label: String) {
    OPEN("Open"),
    ANSWERED("Answered");

    companion object {
        fun fromRaw(raw: String?): DoubtStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class NoteStream(val label: String) {
    SCIENCE("Science"),
    ARTS("Arts");

    companion object {
        fun fromRaw(raw: String?, fallbackSubject: String = ""): NoteStream {
            return when (raw?.trim()?.uppercase()) {
                "ARTS" -> ARTS
                "SCIENCE" -> SCIENCE
                else -> {
                    val subj = fallbackSubject.trim().lowercase()
                    val artsKeywords = listOf(
                        "art", "history", "geography", "polity", "political",
                        "sociology", "economics", "literature", "english",
                        "hindi", "bengali", "sanskrit", "philosophy", "psychology",
                        "civics", "humanities"
                    )
                    if (artsKeywords.any { subj.contains(it) }) ARTS else SCIENCE
                }
            }
        }
    }
}

enum class NoteClass(val number: Int, val label: String, val shortLabel: String) {
    CLASS_5(5, "Class 5", "5"),
    CLASS_6(6, "Class 6", "6"),
    CLASS_7(7, "Class 7", "7"),
    CLASS_8(8, "Class 8", "8"),
    CLASS_9(9, "Class 9", "9"),
    CLASS_10(10, "Class 10", "10"),
    CLASS_11(11, "Class 11", "11"),
    CLASS_12(12, "Class 12", "12");

    companion object {
        fun fromRaw(raw: String?): NoteClass? {
            val clean = raw?.trim()?.uppercase() ?: return null
            if (clean.isEmpty()) return null
            return entries.firstOrNull {
                it.name == clean || it.number.toString() == clean || it.label.uppercase() == clean
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = UserRole.STUDENT.name,
    val status: String = "ACTIVE",
    val whatsappPhone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class JoinLinkInfo(
    @DocumentId val id: String = "",
    val joinCode: String = "",
    val sessionId: String = "",
    val subject: String = "",
    val topic: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val scheduledAtEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassSession(
    @DocumentId val id: String = "",
    val subject: String = "",
    val topic: String = "",
    val agenda: String = "",
    val meetLink: String = "",
    val joinCode: String = "",
    val scheduledAtEpochMs: Long = 0L,
    val durationMinutes: Long = 60L,
    val status: String = SessionStatus.UPCOMING.name,
    val teacherId: String = "",
    val teacherName: String = "",
    val teacherWhatsapp: String = "",
    val notes: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: SessionStatus get() = SessionStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class DoubtItem(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val question: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val anonymousPost: Boolean = false,
    val teacherId: String = "",
    val status: String = DoubtStatus.OPEN.name,
    val teacherReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: DoubtStatus get() = DoubtStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ConceptPoll(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Long = -1L,
    val optionCounts: List<Long> = emptyList(),
    val voterIds: List<String> = emptyList(),
    val active: Boolean = true,
    val teacherId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val targetAll: Boolean = true,
    val authorId: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val stream: String = "",
    val classLevel: String = "",
    val subject: String = "",
    val title: String = "",
    val content: String = "",
    val resourceUrl: String = "",
    val imageBase64: String = "",
    val pdfFileName: String = "",
    val pdfSizeBytes: Long = 0L,
    val pdfChunkCount: Long = 0L,
    val targetAll: Boolean = true,
    val authorId: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStream: NoteStream get() = NoteStream.fromRaw(stream, subject)
    val parsedClassLevel: NoteClass? get() = NoteClass.fromRaw(classLevel)
}

enum class ExamSubmissionStatus(val label: String) {
    SUBMITTED("Submitted"),
    REVIEWED("Reviewed");

    companion object {
        fun fromRaw(raw: String?): ExamSubmissionStatus =
            entries.firstOrNull { it.name == raw } ?: SUBMITTED
    }
}

@Keep
@IgnoreExtraProperties
data class ExamPaper(
    @DocumentId val id: String = "",
    val subject: String = "",
    val title: String = "",
    val instructions: String = "",
    val totalMarks: Long = 50L,
    val questionImageBase64: String = "",
    val targetAll: Boolean = true,
    val authorId: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamSubmission(
    @DocumentId val id: String = "",
    val examId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val answerText: String = "",
    val answerImageBase64: String = "",
    val status: String = ExamSubmissionStatus.SUBMITTED.name,
    val marksObtained: Long = -1L,
    val teacherRemarks: String = "",
    val reviewedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: ExamSubmissionStatus get() = ExamSubmissionStatus.fromRaw(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class StudySummaryResult(
    val overview: String,
    val bulletPoints: List<String>,
    val keyTakeaways: List<String>
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PracticeQuizResult(
    val questions: List<QuizQuestion>
)

data class WarmupQuestion(
    val question: String,
    val focusArea: String,
    val sampleAnswer: String
)

data class PreClassWarmupResult(
    val questions: List<WarmupQuestion>
)
