package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Announcement
import com.example.data.model.ClassSession
import com.example.data.model.ConceptPoll
import com.example.data.model.DoubtItem
import com.example.data.model.DoubtStatus
import com.example.data.model.ExamPaper
import com.example.data.model.ExamSubmission
import com.example.data.model.ExamSubmissionStatus
import com.example.data.model.JoinLinkInfo
import com.example.data.model.NoteClass
import com.example.data.model.NoteStream
import com.example.data.model.SessionStatus
import com.example.data.model.StudyNote
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.util.ExternalLinks
import com.example.util.LoadedPdf
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VidyoxaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Query.observeTypedList(
        clazz: Class<T>,
        path: String
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        snapshots()
            .map { snapshot ->
                snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    // --- Sessions ---

    fun observeTeacherSessions(uid: String): Flow<List<ClassSession>> =
        db.collection("sessions")
            .whereEqualTo("teacherId", uid)
            .observeTypedList(ClassSession::class.java, "sessions")
            .map { list -> sortSessions(list) }

    fun observeMemberSessions(uid: String): Flow<List<ClassSession>> =
        db.collection("sessions")
            .whereArrayContains("memberUids", uid)
            .observeTypedList(ClassSession::class.java, "sessions")
            .map { list -> sortSessions(list) }

    fun observeSession(sessionId: String): Flow<ClassSession?> = flow {
        val uid = requireUserId()
        val path = "sessions/$sessionId"
        db.collection("sessions").document(sessionId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(ClassSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    private fun sortSessions(items: List<ClassSession>): List<ClassSession> {
        return items.sortedWith(
            compareBy<ClassSession> {
                when (it.parsedStatus) {
                    SessionStatus.LIVE -> 0
                    SessionStatus.UPCOMING -> 1
                    SessionStatus.COMPLETED -> 2
                }
            }.thenBy { it.scheduledAtEpochMs }
        )
    }

    // --- Session Workspace: Doubts & Polls ---

    fun observeDoubts(sessionId: String): Flow<List<DoubtItem>> =
        db.collection("sessions").document(sessionId).collection("doubts")
            .observeTypedList(DoubtItem::class.java, "sessions/$sessionId/doubts")
            .map { list ->
                list.sortedWith(
                    compareBy<DoubtItem> { it.parsedStatus != DoubtStatus.OPEN }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    fun observePolls(sessionId: String): Flow<List<ConceptPoll>> =
        db.collection("sessions").document(sessionId).collection("polls")
            .observeTypedList(ConceptPoll::class.java, "sessions/$sessionId/polls")
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }

    // --- Announcements ---

    fun observeAllPublicAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements")
            .whereEqualTo("targetAll", true)
            .observeTypedList(Announcement::class.java, "announcements")
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }

    fun observeAllNotes(): Flow<List<StudyNote>> =
        db.collection("notes")
            .whereEqualTo("targetAll", true)
            .observeTypedList(StudyNote::class.java, "notes")
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }

    // --- Exam Tests ---

    fun observeAllExams(): Flow<List<ExamPaper>> =
        db.collection("exams")
            .whereEqualTo("targetAll", true)
            .observeTypedList(ExamPaper::class.java, "exams")
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }

    fun observeExamSubmissions(examId: String): Flow<List<ExamSubmission>> =
        db.collection("exams").document(examId).collection("submissions")
            .observeTypedList(ExamSubmission::class.java, "exams/$examId/submissions")
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }

    fun observeMySubmission(examId: String, uid: String): Flow<ExamSubmission?> = flow {
        val currentUid = requireUserId()
        val path = "exams/$examId/submissions/$uid"
        db.collection("exams").document(examId).collection("submissions").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(ExamSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == currentUid) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    // --- Owner Directory ---

    fun observeAllRegisteredUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .whereIn("role", listOf(UserRole.TEACHER.name, UserRole.STUDENT.name))
            .observeTypedList(UserProfile::class.java, "users")
            .map { list ->
                list.sortedWith(
                    compareBy<UserProfile> { it.parsedRole != UserRole.TEACHER }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    // --- Sessions & Teacher Join Links ---

    suspend fun scheduleSession(
        subject: String,
        topic: String,
        agenda: String,
        meetLink: String,
        scheduledAtEpochMs: Long,
        durationMinutes: Long,
        teacher: UserProfile
    ): Result<ClassSession> {
        var docPath = "sessions"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(80)
            val cleanTopic = topic.trim().take(140)
            val normalizedLink = ExternalLinks.normalizeMeetUrl(meetLink).take(300)
            require(cleanSubject.isNotBlank()) { "Subject is required." }
            require(cleanTopic.isNotBlank()) { "Topic is required." }
            require(ExternalLinks.isValidMeetUrl(normalizedLink)) {
                "Enter a valid Meet link (e.g. https://meet.google.com/abc-defg-hij)."
            }
            require(scheduledAtEpochMs > 0L) { "Select a valid date and time." }

            val joinCode = ExternalLinks.generateJoinCode()
            val sessionRef = db.collection("sessions").document()
            val joinLinkRef = db.collection("join_links").document(joinCode)
            docPath = sessionRef.path

            val safeTeacherName = teacher.displayName.ifBlank { "Instructor" }.take(80)
            val cleanAgenda = agenda.trim().take(1000)
            val safeDuration = durationMinutes.coerceIn(5L, 600L)
            val safeWhatsapp = teacher.whatsappPhone.take(20)
            val members = listOf(uid)

            val sessionPayload = mapOf(
                "subject" to cleanSubject,
                "topic" to cleanTopic,
                "agenda" to cleanAgenda,
                "meetLink" to normalizedLink,
                "joinCode" to joinCode,
                "scheduledAtEpochMs" to scheduledAtEpochMs,
                "durationMinutes" to safeDuration,
                "status" to SessionStatus.UPCOMING.name,
                "teacherId" to uid,
                "teacherName" to safeTeacherName,
                "teacherWhatsapp" to safeWhatsapp,
                "notes" to "",
                "memberUids" to members,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val linkPayload = mapOf(
                "joinCode" to joinCode,
                "sessionId" to sessionRef.id,
                "subject" to cleanSubject,
                "topic" to cleanTopic,
                "teacherId" to uid,
                "teacherName" to safeTeacherName,
                "scheduledAtEpochMs" to scheduledAtEpochMs,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(sessionRef, sessionPayload)
            batch.set(joinLinkRef, linkPayload)
            batch.commit().await()

            Result.success(
                ClassSession(
                    id = sessionRef.id,
                    subject = cleanSubject,
                    topic = cleanTopic,
                    agenda = cleanAgenda,
                    meetLink = normalizedLink,
                    joinCode = joinCode,
                    scheduledAtEpochMs = scheduledAtEpochMs,
                    durationMinutes = safeDuration,
                    status = SessionStatus.UPCOMING.name,
                    teacherId = uid,
                    teacherName = safeTeacherName,
                    teacherWhatsapp = safeWhatsapp,
                    notes = "",
                    memberUids = members
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinSessionByLink(rawLinkOrCode: String): Result<JoinLinkInfo> {
        val code = ExternalLinks.extractJoinCode(rawLinkOrCode)
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid VIDYOXA join link or code."))
        }
        val linkPath = "join_links/$code"
        return try {
            val uid = requireUserId()
            val linkSnap = db.collection("join_links").document(code).get().await()
            if (!linkSnap.exists()) {
                return Result.failure(IllegalArgumentException("Join link not found or expired."))
            }
            val linkInfo = linkSnap.toObject(JoinLinkInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Join link details are incomplete."))
            val sessionRef = db.collection("sessions").document(linkInfo.sessionId)

            db.runTransaction { tx ->
                val sessSnap = tx.get(sessionRef)
                if (!sessSnap.exists()) {
                    error("This class session is no longer available.")
                }
                val members = (sessSnap.get("memberUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()
                if (uid !in members) {
                    tx.update(
                        sessionRef,
                        mapOf(
                            "memberUids" to (members + uid).take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()

            Result.success(linkInfo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, linkPath)
            Result.failure(e)
        }
    }

    suspend fun updateSessionStatus(sessionId: String, newStatus: SessionStatus): Result<Unit> {
        val path = "sessions/$sessionId"
        return try {
            requireUserId()
            db.collection("sessions").document(sessionId).update(
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSessionNotes(sessionId: String, notes: String): Result<Unit> {
        val path = "sessions/$sessionId"
        return try {
            requireUserId()
            db.collection("sessions").document(sessionId).update(
                mapOf(
                    "notes" to notes.take(10000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(session: ClassSession): Result<Unit> {
        val path = "sessions/${session.id}"
        return try {
            requireUserId()
            val sessionRef = db.collection("sessions").document(session.id)

            // Clean up subcollections while session document still exists for membership checks
            val doubtsSnap = runCatching { sessionRef.collection("doubts").get().await() }.getOrNull()
            if (doubtsSnap != null && !doubtsSnap.isEmpty) {
                doubtsSnap.documents.chunked(400).forEach { docs ->
                    val batch = db.batch()
                    docs.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }

            val pollsSnap = runCatching { sessionRef.collection("polls").get().await() }.getOrNull()
            if (pollsSnap != null && !pollsSnap.isEmpty) {
                pollsSnap.documents.chunked(400).forEach { docs ->
                    val batch = db.batch()
                    docs.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }

            val batch = db.batch()
            if (session.joinCode.isNotBlank()) {
                batch.delete(db.collection("join_links").document(session.joinCode))
            }
            batch.delete(sessionRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Doubts ---

    suspend fun submitDoubt(
        session: ClassSession,
        question: String,
        anonymousPost: Boolean,
        studentName: String
    ): Result<Unit> {
        var docPath = "sessions/${session.id}/doubts"
        return try {
            val uid = requireUserId()
            val cleanQuestion = question.trim().take(600)
            require(cleanQuestion.isNotBlank()) { "Please enter your question." }

            val doubtRef = db.collection("sessions").document(session.id)
                .collection("doubts").document()
            docPath = doubtRef.path
            val authorLabel = if (anonymousPost) "Anonymous Student" else studentName.ifBlank { "Student" }.take(80)

            val payload = mapOf(
                "sessionId" to session.id,
                "question" to cleanQuestion,
                "studentId" to uid,
                "studentName" to authorLabel,
                "anonymousPost" to anonymousPost,
                "teacherId" to session.teacherId,
                "status" to DoubtStatus.OPEN.name,
                "teacherReply" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            doubtRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markDoubtAnswered(sessionId: String, doubtId: String, reply: String): Result<Unit> {
        val path = "sessions/$sessionId/doubts/$doubtId"
        return try {
            requireUserId()
            db.collection("sessions").document(sessionId)
                .collection("doubts").document(doubtId)
                .update(
                    mapOf(
                        "status" to DoubtStatus.ANSWERED.name,
                        "teacherReply" to reply.trim().take(600),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Quick Concept Check Polls ---

    suspend fun createPoll(
        session: ClassSession,
        question: String,
        options: List<String>,
        correctOptionIndex: Int
    ): Result<Unit> {
        var docPath = "sessions/${session.id}/polls"
        return try {
            val uid = requireUserId()
            val cleanQ = question.trim().take(300)
            val cleanOptions = options.map { it.trim().take(120) }.filter { it.isNotBlank() }.take(4)
            require(cleanQ.isNotBlank()) { "Poll question is required." }
            require(cleanOptions.size >= 2) { "Provide at least 2 answer options." }

            val pollRef = db.collection("sessions").document(session.id)
                .collection("polls").document()
            docPath = pollRef.path
            val safeCorrect = if (correctOptionIndex in cleanOptions.indices) correctOptionIndex.toLong() else -1L

            val payload = mapOf(
                "sessionId" to session.id,
                "question" to cleanQ,
                "options" to cleanOptions,
                "correctOptionIndex" to safeCorrect,
                "optionCounts" to List(cleanOptions.size) { 0L },
                "voterIds" to emptyList<String>(),
                "active" to true,
                "teacherId" to session.teacherId.ifBlank { uid },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            pollRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePollActive(sessionId: String, pollId: String, active: Boolean): Result<Unit> {
        val path = "sessions/$sessionId/polls/$pollId"
        return try {
            requireUserId()
            db.collection("sessions").document(sessionId)
                .collection("polls").document(pollId)
                .update(
                    mapOf(
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun votePoll(sessionId: String, pollId: String, optionIndex: Int): Result<Unit> {
        val path = "sessions/$sessionId/polls/$pollId"
        return try {
            val uid = requireUserId()
            val pollRef = db.collection("sessions").document(sessionId)
                .collection("polls").document(pollId)
            db.runTransaction { tx ->
                val snap = tx.get(pollRef)
                if (!snap.exists()) error("Poll not found.")
                val isActive = snap.getBoolean("active") ?: false
                if (!isActive) error("This Concept Check poll is closed.")
                val voters = (snap.get("voterIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
                if (uid in voters) error("You have already voted in this check.")

                val countsRaw = (snap.get("optionCounts") as? List<*>).orEmpty()
                val counts = countsRaw.map { (it as? Number)?.toLong() ?: 0L }.toMutableList()
                require(optionIndex in counts.indices) { "Invalid option selected." }
                counts[optionIndex] = counts[optionIndex] + 1L

                tx.update(
                    pollRef,
                    mapOf(
                        "optionCounts" to counts,
                        "voterIds" to (voters + uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Announcements ---

    suspend fun publishAnnouncement(
        title: String,
        body: String,
        authorName: String
    ): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanBody = body.trim().take(1000)
            require(cleanTitle.isNotBlank()) { "Notice title is required." }
            require(cleanBody.isNotBlank()) { "Notice message is required." }

            val ref = db.collection("announcements").document()
            docPath = ref.path
            val payload = mapOf(
                "title" to cleanTitle,
                "body" to cleanBody,
                "targetAll" to true,
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Instructor" }.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllAnnouncements(announcementIds: List<String>): Result<Unit> {
        val cleanIds = announcementIds.filter { it.isNotBlank() }.distinct()
        if (cleanIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            cleanIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.delete(db.collection("announcements").document(id))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "announcements")
            Result.failure(e)
        }
    }

    // --- Separate Notes ---

    suspend fun uploadStudyNote(
        stream: NoteStream,
        classLevel: NoteClass,
        subject: String,
        title: String,
        content: String,
        resourceUrl: String,
        imageBase64: String,
        pdf: LoadedPdf?,
        authorName: String
    ): Result<Unit> {
        var docPath = "notes"
        val uploadedChunkPaths = mutableListOf<String>()
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(80)
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(15000)
            val cleanUrl = if (resourceUrl.isBlank()) "" else ExternalLinks.normalizeHttpUrl(resourceUrl).take(500)
            val cleanImage = imageBase64.trim()
            val cleanPdfName = pdf?.fileName?.trim()?.take(160).orEmpty()
            val pdfSize = pdf?.sizeBytes ?: 0L
            val pdfChunks = pdf?.chunks.orEmpty()

            require(cleanSubject.isNotBlank()) { "Subject is required." }
            require(cleanTitle.isNotBlank()) { "Note title is required." }
            require(
                cleanContent.isNotBlank() ||
                    cleanUrl.isNotBlank() ||
                    cleanImage.isNotBlank() ||
                    (cleanPdfName.isNotBlank() && pdfChunks.isNotEmpty())
            ) { "Add note text, an image, a PDF file, or a link." }
            require(cleanImage.length <= 400000) { "Attached image exceeds size limit." }
            require(pdfChunks.size <= 16 && pdfSize <= 4194304L) { "PDF exceeds 4 MB limit." }

            val ref = db.collection("notes").document()
            docPath = ref.path

            if (pdfChunks.isNotEmpty()) {
                pdfChunks.forEachIndexed { idx, chunkData ->
                    val chunkRef = ref.collection("chunks").document(idx.toString())
                    val chunkPayload = mapOf(
                        "index" to idx.toLong(),
                        "data" to chunkData,
                        "authorId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    chunkRef.set(chunkPayload).await()
                    uploadedChunkPaths.add(chunkRef.path)
                }
            }

            val payload = mapOf(
                "stream" to stream.name,
                "classLevel" to classLevel.name,
                "subject" to cleanSubject,
                "title" to cleanTitle,
                "content" to cleanContent,
                "resourceUrl" to cleanUrl,
                "imageBase64" to cleanImage,
                "pdfFileName" to cleanPdfName,
                "pdfSizeBytes" to pdfSize,
                "pdfChunkCount" to pdfChunks.size.toLong(),
                "targetAll" to true,
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Instructor" }.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Best-effort cleanup of partially uploaded chunks
            uploadedChunkPaths.forEach { pathToRemove ->
                runCatching { db.document(pathToRemove).delete().await() }
            }
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun loadNotePdfBytes(noteId: String): Result<ByteArray> {
        val path = "notes/$noteId/chunks"
        return try {
            requireUserId()
            val snap = db.collection("notes").document(noteId)
                .collection("chunks")
                .get()
                .await()
            val orderedChunks = snap.documents
                .mapNotNull { doc ->
                    val idx = (doc.get("index") as? Number)?.toLong() ?: return@mapNotNull null
                    val data = doc.getString("data") ?: return@mapNotNull null
                    idx to data
                }
                .sortedBy { it.first }
            if (orderedChunks.isEmpty()) {
                return Result.failure(IllegalStateException("PDF file data was not found."))
            }
            val joinedBase64 = orderedChunks.joinToString(separator = "") { it.second }
            val bytes = android.util.Base64.decode(joinedBase64, android.util.Base64.DEFAULT)
            Result.success(bytes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(noteId: String): Result<Unit> {
        val path = "notes/$noteId"
        return try {
            requireUserId()
            val noteRef = db.collection("notes").document(noteId)
            val chunkSnap = runCatching { noteRef.collection("chunks").get().await() }.getOrNull()
            if (chunkSnap != null && !chunkSnap.isEmpty) {
                chunkSnap.documents.chunked(400).forEach { docs ->
                    val batch = db.batch()
                    docs.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            noteRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Exam Tests CRUD ---

    suspend fun uploadExamPaper(
        subject: String,
        title: String,
        instructions: String,
        totalMarks: Long,
        questionImageBase64: String,
        authorName: String
    ): Result<Unit> {
        var docPath = "exams"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(80)
            val cleanTitle = title.trim().take(120)
            val cleanInstructions = instructions.trim().take(1000)
            val safeMarks = totalMarks.coerceIn(1L, 1000L)
            val cleanImage = questionImageBase64.trim()

            require(cleanSubject.isNotBlank()) { "Subject is required." }
            require(cleanTitle.isNotBlank()) { "Exam title is required." }
            require(cleanImage.isNotBlank()) { "Please upload a question paper photo." }
            require(cleanImage.length <= 400000) { "Question paper photo exceeds size limit." }

            val ref = db.collection("exams").document()
            docPath = ref.path
            val payload = mapOf(
                "subject" to cleanSubject,
                "title" to cleanTitle,
                "instructions" to cleanInstructions,
                "totalMarks" to safeMarks,
                "questionImageBase64" to cleanImage,
                "targetAll" to true,
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Teacher" }.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitExamAnswer(
        examId: String,
        studentName: String,
        answerText: String,
        answerImageBase64: String
    ): Result<Unit> {
        var docPath = "exams/$examId/submissions"
        return try {
            val uid = requireUserId()
            val cleanStudentName = studentName.ifBlank { "Student" }.trim().take(80)
            val cleanAnswerText = answerText.trim().take(5000)
            val cleanImage = answerImageBase64.trim()

            require(cleanImage.isNotBlank() || cleanAnswerText.isNotBlank()) {
                "Please upload an answer sheet photo or type your answer."
            }
            require(cleanImage.length <= 400000) { "Answer photo exceeds size limit." }

            val subRef = db.collection("exams").document(examId)
                .collection("submissions").document(uid)
            docPath = subRef.path

            val existingSnap = subRef.get().await()
            if (!existingSnap.exists()) {
                val payload = mapOf(
                    "examId" to examId,
                    "studentId" to uid,
                    "studentName" to cleanStudentName,
                    "answerText" to cleanAnswerText,
                    "answerImageBase64" to cleanImage,
                    "status" to ExamSubmissionStatus.SUBMITTED.name,
                    "marksObtained" to -1L,
                    "teacherRemarks" to "",
                    "reviewedByName" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                subRef.set(payload).await()
            } else {
                val currentStatus = existingSnap.getString("status")
                if (currentStatus == ExamSubmissionStatus.REVIEWED.name) {
                    return Result.failure(IllegalStateException("This answer has already been reviewed by the teacher."))
                }
                subRef.update(
                    mapOf(
                        "studentName" to cleanStudentName,
                        "answerText" to cleanAnswerText,
                        "answerImageBase64" to cleanImage,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewExamSubmission(
        examId: String,
        studentId: String,
        marksObtained: Long,
        teacherRemarks: String,
        reviewerName: String
    ): Result<Unit> {
        val path = "exams/$examId/submissions/$studentId"
        return try {
            requireUserId()
            val safeMarks = marksObtained.coerceIn(0L, 1000L)
            db.collection("exams").document(examId)
                .collection("submissions").document(studentId)
                .update(
                    mapOf(
                        "status" to ExamSubmissionStatus.REVIEWED.name,
                        "marksObtained" to safeMarks,
                        "teacherRemarks" to teacherRemarks.trim().take(600),
                        "reviewedByName" to reviewerName.ifBlank { "Teacher" }.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExamPaper(examId: String): Result<Unit> {
        val path = "exams/$examId"
        return try {
            requireUserId()
            val examRef = db.collection("exams").document(examId)
            val subSnap = runCatching { examRef.collection("submissions").get().await() }.getOrNull()
            if (subSnap != null && !subSnap.isEmpty) {
                subSnap.documents.chunked(400).forEach { docs ->
                    val batch = db.batch()
                    docs.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            examRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Owner Dashboard Actions ---

    suspend fun verifyOwnerAccessCode(accessCode: String): Result<Unit> {
        val cleanCode = accessCode.trim()
        if (cleanCode != "44441") {
            return Result.failure(IllegalArgumentException("Incorrect owner access code."))
        }
        var path = "owners"
        return try {
            val uid = requireUserId()
            val ref = db.collection("owners").document(uid)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "accessCode" to cleanCode,
                    "verifiedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserAccountByOwner(targetUserId: String): Result<Unit> {
        val cleanId = targetUserId.trim()
        if (cleanId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid user ID."))
        }
        val path = "users/$cleanId"
        return try {
            requireUserId()
            db.collection("users").document(cleanId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
