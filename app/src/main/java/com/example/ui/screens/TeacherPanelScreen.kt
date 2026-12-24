package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.content.MediaType
import androidx.compose.foundation.content.ReceiveContentListener
import androidx.compose.foundation.content.consume
import androidx.compose.foundation.content.contentReceiver
import androidx.compose.foundation.content.hasMediaType
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Announcement
import com.example.data.model.ClassSession
import com.example.data.model.ExamPaper
import com.example.data.model.NoteClass
import com.example.data.model.NoteStream
import com.example.data.model.SessionStatus
import com.example.data.model.StudyNote
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.AnnouncementCard
import com.example.ui.components.ClassSessionCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ImagePreviewDialog
import com.example.ui.components.NOTE_CLASS_FILTER_ALL
import com.example.ui.components.NOTE_CLASS_FILTER_GENERAL
import com.example.ui.components.NoteClassFilterBar
import com.example.ui.components.NoteStreamSwitcher
import com.example.ui.components.NoticeAlertStatusCard
import com.example.ui.components.PdfViewerDialog
import com.example.ui.components.StudyNoteCard
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
import com.example.ui.components.VidyoxaTopBar
import com.example.ui.components.filterNotesByClassKey
import com.example.ui.theme.VidyoxaAmber
import com.example.ui.theme.VidyoxaAmberBorder
import com.example.ui.theme.VidyoxaAmberSoft
import com.example.ui.theme.VidyoxaCanvas
import com.example.ui.theme.VidyoxaEmerald
import com.example.ui.theme.VidyoxaEmeraldBorder
import com.example.ui.theme.VidyoxaEmeraldSoft
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaIndigoBorder
import com.example.ui.theme.VidyoxaIndigoSoft
import com.example.ui.theme.VidyoxaRose
import com.example.ui.theme.VidyoxaRoseBorder
import com.example.ui.theme.VidyoxaRoseSoft
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900
import com.example.ui.theme.VidyoxaSurface
import com.example.ui.theme.VidyoxaSurfaceAlt
import com.example.ui.theme.VidyoxaWhatsApp
import com.example.ui.viewmodel.DashboardViewModel
import com.example.util.ExternalLinks
import com.example.util.LoadedPdf
import com.example.util.NoteAttachmentHelper
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TeacherPanelScreen(
    viewModel: DashboardViewModel,
    currentUser: UserProfile,
    openNoticesTab: Boolean = false,
    onConsumedOpenNoticesTab: () -> Unit = {},
    unreadNoticesCount: Int = 0,
    onClearUnreadNotices: () -> Unit = {},
    hasNotificationPermission: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
    onOpenOwnerDashboard: () -> Unit = {},
    onSwitchPortalRole: (UserRole) -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val examSubmissionsState by viewModel.examSubmissionsState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val newlyCreatedSession by viewModel.newlyCreatedSession.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var selectedNav by remember { mutableIntStateOf(0) }
    LaunchedEffect(openNoticesTab) {
        if (openNoticesTab) {
            selectedNav = 3
            onClearUnreadNotices()
            onConsumedOpenNoticesTab()
        }
    }
    LaunchedEffect(selectedNav) {
        if (selectedNav == 3) {
            onClearUnreadNotices()
        }
    }
    var selectedNotesStream by remember { mutableStateOf(NoteStream.SCIENCE) }
    var selectedNotesClassKey by remember { mutableStateOf(NOTE_CLASS_FILTER_ALL) }
    var showScheduleModal by remember { mutableStateOf(false) }
    var showPublishNoticeDialog by remember { mutableStateOf(false) }
    var showUploadNoteDialog by remember { mutableStateOf(false) }
    var showUploadExamDialog by remember { mutableStateOf(false) }
    var activeSubmissionsExam by remember { mutableStateOf<ExamPaper?>(null) }
    var pendingDeleteAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var showClearAllNoticesDialog by remember { mutableStateOf(false) }
    var pendingDeleteNote by remember { mutableStateOf<StudyNote?>(null) }
    var pendingDeleteSession by remember { mutableStateOf<ClassSession?>(null) }
    var pendingDeleteExam by remember { mutableStateOf<ExamPaper?>(null) }
    var previewImagePayload by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var openedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Scaffold(
        containerColor = VidyoxaCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            VidyoxaTopBar(
                userName = currentUser.displayName,
                activeRole = UserRole.TEACHER,
                onOpenOwnerDashboard = onOpenOwnerDashboard,
                onSwitchPortalRole = onSwitchPortalRole,
                onSignOut = onSignOut
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = VidyoxaSurface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = selectedNav == 0,
                    onClick = { selectedNav = 0 },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    label = { Text("Classes", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedNav == 1,
                    onClick = { selectedNav = 1 },
                    icon = { Icon(Icons.Default.Description, contentDescription = null) },
                    label = { Text("Notes", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedNav == 2,
                    onClick = { selectedNav = 2 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = null) },
                    label = { Text("Exams", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_exams_tab")
                )
                NavigationBarItem(
                    selected = selectedNav == 3,
                    onClick = { selectedNav = 3 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadNoticesCount > 0) {
                                    Badge { Text(unreadNoticesCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null)
                        }
                    },
                    label = { Text("Notices", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedNav) {
                0 -> TeacherClassesTab(
                    sessionsState = sessionsState,
                    onScheduleMeet = { showScheduleModal = true },
                    onJoinMeet = { s -> ExternalLinks.openMeetLink(context, s.meetLink) },
                    onOpenWorkspace = onOpenWorkspace,
                    onSendWhatsApp = { s ->
                        val msg = ExternalLinks.formatJoinLinkWhatsAppMessage(
                            subject = s.subject,
                            topic = s.topic,
                            teacherName = s.teacherName,
                            scheduledAtEpochMs = s.scheduledAtEpochMs,
                            joinCode = s.joinCode,
                            meetLink = s.meetLink
                        )
                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                    },
                    onCopyJoinLink = { s ->
                        val link = ExternalLinks.buildJoinLink(s.joinCode)
                        ExternalLinks.copyToClipboard(context, "VIDYOXA Join Link", link)
                        scope.launch { snackbarHostState.showSnackbar("Join link copied: $link") }
                    },
                    onChangeStatus = { s, next -> viewModel.updateSessionStatus(s.id, next) },
                    onDeleteSession = { s -> pendingDeleteSession = s }
                )
                1 -> TeacherNotesTab(
                    notesState = notesState,
                    selectedStream = selectedNotesStream,
                    onSelectStream = { selectedNotesStream = it },
                    selectedClassKey = selectedNotesClassKey,
                    onSelectClassKey = { selectedNotesClassKey = it },
                    onUploadNote = { showUploadNoteDialog = true },
                    onOpenResource = { url -> ExternalLinks.openResourceUrl(context, url) },
                    onPreviewImage = { note -> previewImagePayload = Triple(note.id, note.title, note.imageBase64) },
                    onCopyImage = { note ->
                        val ok = NoteAttachmentHelper.copyNoteImageToClipboard(context, note.id, note.imageBase64)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (ok) "Image copied! Paste it into notes or WhatsApp." else "Could not copy image."
                            )
                        }
                    },
                    onOpenPdf = { note ->
                        viewModel.loadNotePdf(note) { bytes ->
                            val file = NoteAttachmentHelper.writePdfToCache(context, note.id, note.pdfFileName, bytes)
                            openedPdf = note.pdfFileName to file
                        }
                    },
                    onShareWhatsApp = { note ->
                        val msg = ExternalLinks.formatNoteWhatsAppMessage(
                            subject = note.subject,
                            title = note.title,
                            content = note.content,
                            resourceUrl = note.resourceUrl,
                            pdfFileName = note.pdfFileName,
                            hasImage = note.imageBase64.isNotBlank(),
                            streamLabel = note.parsedStream.label,
                            classLabel = note.parsedClassLevel?.label.orEmpty()
                        )
                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                    },
                    onDeleteNote = { note -> pendingDeleteNote = note }
                )
                2 -> TeacherExamsTab(
                    examsState = examsState,
                    onUploadExam = { showUploadExamDialog = true },
                    onPreviewQuestionImage = { exam ->
                        previewImagePayload = Triple("exam_${exam.id}", "${exam.title} — Question Paper", exam.questionImageBase64)
                    },
                    onViewSubmissions = { exam ->
                        viewModel.selectExamForSubmissions(exam.id)
                        activeSubmissionsExam = exam
                    },
                    onShareWhatsApp = { exam ->
                        val msg = ExternalLinks.formatExamWhatsAppMessage(
                            subject = exam.subject,
                            title = exam.title,
                            totalMarks = exam.totalMarks,
                            instructions = exam.instructions
                        )
                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                    },
                    onDeleteExam = { exam -> pendingDeleteExam = exam }
                )
                3 -> TeacherNoticesTab(
                    announcementsState = announcementsState,
                    hasNotificationPermission = hasNotificationPermission,
                    onEnableNotifications = onRequestNotificationPermission,
                    onPublishNotice = { showPublishNoticeDialog = true },
                    onShareWhatsApp = { ann ->
                        val msg = ExternalLinks.formatAnnouncementWhatsAppMessage(
                            ann.title, ann.body
                        )
                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                    },
                    onShareNotice = { ann ->
                        val msg = ExternalLinks.formatAnnouncementWhatsAppMessage(
                            ann.title, ann.body
                        )
                        ExternalLinks.shareText(context, "VIDYOXA Notice: ${ann.title}", msg)
                    },
                    onDeleteAnnouncement = { ann -> pendingDeleteAnnouncement = ann },
                    onClearAllNotices = { showClearAllNoticesDialog = true }
                )
            }
        }
    }

    if (showScheduleModal) {
        ScheduleMeetModal(
            isBusy = isBusy,
            onDismiss = { showScheduleModal = false },
            onSchedule = { subject, topic, agenda, meetLink, epochMs, duration ->
                viewModel.scheduleSession(subject, topic, agenda, meetLink, epochMs, duration, currentUser)
                showScheduleModal = false
            }
        )
    }

    if (showUploadNoteDialog) {
        val defaultUploadClass = NoteClass.fromRaw(selectedNotesClassKey) ?: NoteClass.CLASS_5
        TeacherUploadNoteDialog(
            defaultStream = selectedNotesStream,
            defaultClass = defaultUploadClass,
            isBusy = isBusy,
            onDismiss = { showUploadNoteDialog = false },
            onUpload = { stream, classLevel, subject, title, content, resourceUrl, imageBase64, pdf ->
                selectedNotesStream = stream
                selectedNotesClassKey = classLevel.name
                viewModel.uploadStudyNote(
                    stream = stream,
                    classLevel = classLevel,
                    subject = subject,
                    title = title,
                    content = content,
                    resourceUrl = resourceUrl,
                    imageBase64 = imageBase64,
                    pdf = pdf,
                    authorName = currentUser.displayName
                )
                showUploadNoteDialog = false
            }
        )
    }

    if (showPublishNoticeDialog) {
        TeacherPublishNoticeDialog(
            onDismiss = { showPublishNoticeDialog = false },
            onPublish = { title, body ->
                viewModel.publishAnnouncement(title, body, currentUser.displayName)
                showPublishNoticeDialog = false
            }
        )
    }

    pendingDeleteAnnouncement?.let { ann ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAnnouncement = null },
            title = { Text("Delete Notice?") },
            text = { Text("Are you sure you want to delete \"${ann.title}\"? Students will no longer see this notice.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAnnouncement(ann.id)
                        pendingDeleteAnnouncement = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAnnouncement = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearAllNoticesDialog) {
        val allNoticeIds = (announcementsState as? UiState.Success)?.data?.map { it.id }.orEmpty()
        AlertDialog(
            onDismissRequest = { showClearAllNoticesDialog = false },
            title = { Text("Delete All Notices?") },
            text = { Text("Remove all ${allNoticeIds.size} published notices? Students will no longer see them.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAllAnnouncements(allNoticeIds)
                        showClearAllNoticesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose)
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllNoticesDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingDeleteNote?.let { note ->
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            title = { Text("Delete Note?") },
            text = { Text("Remove \"${note.title}\" (${note.subject}) from shared student notes?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudyNote(note.id)
                        pendingDeleteNote = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNote = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingDeleteSession?.let { sess ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSession = null },
            title = { Text("Delete Class Meet?") },
            text = {
                Text("Remove \"${sess.topic}\" (${sess.subject}) and its join link? Enrolled students will no longer see this class.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSession(sess)
                        pendingDeleteSession = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSession = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showUploadExamDialog) {
        TeacherUploadExamDialog(
            isBusy = isBusy,
            onDismiss = { showUploadExamDialog = false },
            onUpload = { subject, title, instructions, totalMarks, questionImageBase64 ->
                viewModel.uploadExamPaper(
                    subject = subject,
                    title = title,
                    instructions = instructions,
                    totalMarks = totalMarks,
                    questionImageBase64 = questionImageBase64,
                    authorName = currentUser.displayName
                )
                showUploadExamDialog = false
            }
        )
    }

    activeSubmissionsExam?.let { exam ->
        TeacherExamSubmissionsDialog(
            exam = exam,
            submissionsState = examSubmissionsState,
            isBusy = isBusy,
            onPreviewAnswerImage = { sub ->
                previewImagePayload = Triple(
                    "ans_${exam.id}_${sub.studentId}",
                    "${sub.studentName} — Answer Sheet",
                    sub.answerImageBase64
                )
            },
            onReviewSubmission = { studentId, marksObtained, teacherRemarks ->
                viewModel.reviewExamSubmission(
                    examId = exam.id,
                    studentId = studentId,
                    marksObtained = marksObtained,
                    teacherRemarks = teacherRemarks,
                    reviewerName = currentUser.displayName
                )
            },
            onDismiss = {
                activeSubmissionsExam = null
                viewModel.selectExamForSubmissions(null)
            }
        )
    }

    pendingDeleteExam?.let { exam ->
        AlertDialog(
            onDismissRequest = { pendingDeleteExam = null },
            title = { Text("Delete Exam Test?") },
            text = { Text("Remove \"${exam.title}\" (${exam.subject}) and its question paper?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteExamPaper(exam.id)
                        pendingDeleteExam = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteExam = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    previewImagePayload?.let { (imageId, imageTitle, imageBase64) ->
        ImagePreviewDialog(
            title = imageTitle,
            imageBase64 = imageBase64,
            onCopyImage = {
                val ok = NoteAttachmentHelper.copyNoteImageToClipboard(context, imageId, imageBase64)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (ok) "Image copied! Paste it into notes or WhatsApp." else "Could not copy image."
                    )
                }
            },
            onDismiss = { previewImagePayload = null }
        )
    }

    openedPdf?.let { (fileName, pdfFile) ->
        PdfViewerDialog(
            title = fileName,
            pdfFile = pdfFile,
            onOpenExternal = {
                if (!NoteAttachmentHelper.openPdfExternally(context, pdfFile)) {
                    scope.launch { snackbarHostState.showSnackbar("No external PDF app found. Viewing inside VIDYOXA.") }
                }
            },
            onSharePdf = {
                if (!NoteAttachmentHelper.sharePdfFile(context, fileName, pdfFile)) {
                    scope.launch { snackbarHostState.showSnackbar("Unable to share PDF file.") }
                }
            },
            onDismiss = { openedPdf = null }
        )
    }

    newlyCreatedSession?.let { created ->
        val joinUrl = ExternalLinks.buildJoinLink(created.joinCode)
        AlertDialog(
            onDismissRequest = { viewModel.dismissNewlyCreatedSession() },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = VidyoxaEmerald,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Join Link Ready!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Share this link with your students on WhatsApp so they can join \"${created.topic}\" in VIDYOXA:",
                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VidyoxaIndigoSoft,
                        border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = VidyoxaIndigo, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = joinUrl,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = VidyoxaIndigo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                    val shareMessage = ExternalLinks.formatJoinLinkWhatsAppMessage(
                        subject = created.subject,
                        topic = created.topic,
                        teacherName = created.teacherName,
                        scheduledAtEpochMs = created.scheduledAtEpochMs,
                        joinCode = created.joinCode,
                        meetLink = created.meetLink
                    )
                    Button(
                        onClick = {
                            ExternalLinks.openWhatsAppBroadcast(context, shareMessage)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaWhatsApp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Send on WhatsApp")
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalLinks.shareText(context, "${created.subject}: ${created.topic}", shareMessage)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share Link")
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalLinks.copyToClipboard(context, "VIDYOXA Join Link", joinUrl)
                            scope.launch { snackbarHostState.showSnackbar("Copied $joinUrl") }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Join Link")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissNewlyCreatedSession() }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun TeacherClassesTab(
    sessionsState: UiState<List<ClassSession>>,
    onScheduleMeet: () -> Unit,
    onJoinMeet: (ClassSession) -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onSendWhatsApp: (ClassSession) -> Unit,
    onCopyJoinLink: (ClassSession) -> Unit,
    onChangeStatus: (ClassSession, SessionStatus) -> Unit,
    onDeleteSession: (ClassSession) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Teacher Portal", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
                    Text("Create classes, share WhatsApp join links & host Meet", style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onScheduleMeet,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("schedule_meet_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Create Link")
                }
            }
        }

        when (sessionsState) {
            is UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> item {
                VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                    Text(sessionsState.message, color = VidyoxaRose)
                }
            }
            is UiState.Success -> {
                val sessions = sessionsState.data
                if (sessions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.VideoCall,
                            title = "No classes created yet",
                            subtitle = "Create a Meet class to get a shareable join link and send it on WhatsApp.",
                            actionLabel = "Create Class & Join Link",
                            onAction = onScheduleMeet,
                            actionTestTag = "empty_schedule_meet_button"
                        )
                    }
                } else {
                    items(sessions, key = { it.id }) { session ->
                        ClassSessionCard(
                            session = session,
                            showInstructorControls = true,
                            onJoinMeet = { onJoinMeet(session) },
                            onOpenWorkspace = { onOpenWorkspace(session.id) },
                            onSendWhatsApp = { onSendWhatsApp(session) },
                            onCopyJoinLink = { onCopyJoinLink(session) },
                            onChangeStatus = { next -> onChangeStatus(session, next) },
                            onDelete = { onDeleteSession(session) }
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@Composable
private fun TeacherNotesTab(
    notesState: UiState<List<StudyNote>>,
    selectedStream: NoteStream,
    onSelectStream: (NoteStream) -> Unit,
    selectedClassKey: String,
    onSelectClassKey: (String) -> Unit,
    onUploadNote: () -> Unit,
    onOpenResource: (String) -> Unit,
    onPreviewImage: (StudyNote) -> Unit,
    onCopyImage: (StudyNote) -> Unit,
    onOpenPdf: (StudyNote) -> Unit,
    onShareWhatsApp: (StudyNote) -> Unit,
    onDeleteNote: (StudyNote) -> Unit
) {
    var selectedSubject by remember(selectedStream, selectedClassKey) { mutableStateOf<String?>(null) }
    val loadedNotes = (notesState as? UiState.Success)?.data.orEmpty()
    val classScopedNotes = remember(loadedNotes, selectedClassKey) {
        filterNotesByClassKey(loadedNotes, selectedClassKey)
    }
    val scienceCount = classScopedNotes.count { it.parsedStream == NoteStream.SCIENCE }
    val artsCount = classScopedNotes.count { it.parsedStream == NoteStream.ARTS }
    val selectedClassLabel = when (selectedClassKey) {
        NOTE_CLASS_FILTER_ALL -> null
        NOTE_CLASS_FILTER_GENERAL -> "General"
        else -> NoteClass.fromRaw(selectedClassKey)?.label
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Study Notes", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
                    Text("Organized by Science, Arts & Class 5–12", style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onUploadNote,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("upload_note_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload")
                }
            }
        }

        item {
            NoteStreamSwitcher(
                selectedStream = selectedStream,
                scienceCount = scienceCount,
                artsCount = artsCount,
                onSelectStream = onSelectStream
            )
        }

        item {
            val streamNotesForCounts = remember(loadedNotes, selectedStream) {
                loadedNotes.filter { it.parsedStream == selectedStream }
            }
            NoteClassFilterBar(
                selectedClassKey = selectedClassKey,
                allNotesInStream = streamNotesForCounts,
                onSelectClassKey = onSelectClassKey
            )
        }

        when (notesState) {
            is UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> item {
                VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                    Text(notesState.message, color = VidyoxaRose)
                }
            }
            is UiState.Success -> {
                val streamNotes = classScopedNotes.filter { it.parsedStream == selectedStream }
                val subjects = streamNotes.map { it.subject }.distinct().sorted()
                if (subjects.size > 1) {
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedSubject == null,
                                onClick = { selectedSubject = null },
                                label = { Text("All") }
                            )
                            subjects.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj) }
                                )
                            }
                        }
                    }
                }
                val filtered = streamNotes.filter { selectedSubject == null || it.subject == selectedSubject }
                if (filtered.isEmpty()) {
                    item {
                        val scopeTitle = if (selectedClassLabel != null) {
                            "$selectedClassLabel ${selectedStream.label}"
                        } else {
                            selectedStream.label
                        }
                        EmptyStateCard(
                            icon = if (selectedStream == NoteStream.ARTS) Icons.Default.AutoStories else Icons.Default.Science,
                            title = "No $scopeTitle notes uploaded yet",
                            subtitle = "Upload $scopeTitle notes, pasted images, or PDFs for students to read anytime.",
                            actionLabel = if (selectedClassLabel != null && selectedClassKey != NOTE_CLASS_FILTER_GENERAL) {
                                "Upload $selectedClassLabel Note"
                            } else {
                                "Upload ${selectedStream.label} Note"
                            },
                            onAction = onUploadNote,
                            actionTestTag = "empty_upload_note_button"
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { note ->
                        StudyNoteCard(
                            note = note,
                            onOpenResource = if (note.resourceUrl.isNotBlank()) {
                                { onOpenResource(note.resourceUrl) }
                            } else null,
                            onPreviewImage = if (note.imageBase64.isNotBlank()) {
                                { onPreviewImage(note) }
                            } else null,
                            onCopyImage = if (note.imageBase64.isNotBlank()) {
                                { onCopyImage(note) }
                            } else null,
                            onOpenPdf = if (note.pdfFileName.isNotBlank() && note.pdfChunkCount > 0L) {
                                { onOpenPdf(note) }
                            } else null,
                            onShareWhatsApp = { onShareWhatsApp(note) },
                            onDelete = { onDeleteNote(note) }
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@Composable
private fun TeacherNoticesTab(
    announcementsState: UiState<List<Announcement>>,
    hasNotificationPermission: Boolean,
    onEnableNotifications: () -> Unit,
    onPublishNotice: () -> Unit,
    onShareWhatsApp: (Announcement) -> Unit,
    onShareNotice: (Announcement) -> Unit,
    onDeleteAnnouncement: (Announcement) -> Unit,
    onClearAllNotices: () -> Unit
) {
    val hasNotices = (announcementsState as? UiState.Success)?.data?.isNotEmpty() == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notices", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasNotices) {
                        OutlinedButton(
                            onClick = onClearAllNotices,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, VidyoxaRoseBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_all_notices_button")
                        ) {
                            Text("Clear All", color = VidyoxaRose, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Button(
                        onClick = onPublishNotice,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("publish_notice_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Publish")
                    }
                }
            }
        }
        item {
            NoticeAlertStatusCard(
                hasNotificationPermission = hasNotificationPermission,
                onEnableNotifications = onEnableNotifications
            )
        }
        when (announcementsState) {
            is UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> item {
                VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                    Text(announcementsState.message, color = VidyoxaRose)
                }
            }
            is UiState.Success -> {
                if (announcementsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Campaign,
                            title = "No announcements yet",
                            subtitle = "Publish a notice to alert Teacher & Student devices and share on WhatsApp.",
                            actionLabel = "Publish Notice",
                            onAction = onPublishNotice,
                            actionTestTag = "empty_publish_notice_button"
                        )
                    }
                } else {
                    items(announcementsState.data, key = { it.id }) { ann ->
                        AnnouncementCard(
                            announcement = ann,
                            onShareWhatsApp = { onShareWhatsApp(ann) },
                            onShareNotice = { onShareNotice(ann) },
                            onDelete = { onDeleteAnnouncement(ann) }
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TeacherUploadNoteDialog(
    defaultStream: NoteStream,
    defaultClass: NoteClass,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onUpload: (
        stream: NoteStream,
        classLevel: NoteClass,
        subject: String,
        title: String,
        content: String,
        resourceUrl: String,
        imageBase64: String,
        pdf: LoadedPdf?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedStream by remember(defaultStream) { mutableStateOf(defaultStream) }
    var selectedClass by remember(defaultClass) { mutableStateOf(defaultClass) }
    var subject by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var resourceUrl by remember { mutableStateOf("") }
    var importedFileName by remember { mutableStateOf<String?>(null) }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var attachedPdf by remember { mutableStateOf<LoadedPdf?>(null) }
    var attachmentNotice by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isProcessingAttachment by remember { mutableStateOf(false) }

    val decodedPreviewImage = remember(attachedImageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(attachedImageBase64)?.asImageBitmap()
    }

    val textFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingAttachment = true
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader()
                            ?.use { it.readText() }
                            ?.take(15000)
                            .orEmpty()
                    }
                }
                result.onSuccess { text ->
                    if (text.isNotBlank()) {
                        content = text
                        importedFileName = uri.lastPathSegment?.substringAfterLast("/") ?: "Imported text file"
                        attachmentNotice = false to "Imported text file into notes."
                    } else {
                        attachmentNotice = true to "Selected text file was empty."
                    }
                }.onFailure {
                    attachmentNotice = true to (it.localizedMessage ?: "Unable to read text file.")
                }
                isProcessingAttachment = false
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingAttachment = true
                val res = withContext(Dispatchers.IO) {
                    NoteAttachmentHelper.compressImageFromUri(context, uri)
                }
                res.onSuccess { encoded ->
                    attachedImageBase64 = encoded
                    attachmentNotice = false to "Image attached and ready to upload."
                }.onFailure { err ->
                    attachmentNotice = true to (err.localizedMessage ?: "Failed to process image.")
                }
                isProcessingAttachment = false
            }
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingAttachment = true
                val res = withContext(Dispatchers.IO) {
                    NoteAttachmentHelper.readPdfFromUri(context, uri)
                }
                res.onSuccess { loaded ->
                    attachedPdf = loaded
                    attachmentNotice = false to "Attached PDF: ${loaded.fileName} (${NoteAttachmentHelper.formatFileSize(loaded.sizeBytes)})"
                }.onFailure { err ->
                    attachmentNotice = true to (err.localizedMessage ?: "Failed to read PDF file.")
                }
                isProcessingAttachment = false
            }
        }
    }

    val receiveContentListener = remember(context) {
        ReceiveContentListener { transferableContent ->
            if (!transferableContent.hasMediaType(MediaType.Image)) {
                return@ReceiveContentListener transferableContent
            }
            val clipData = transferableContent.clipEntry.clipData
            var imageUri: Uri? = null
            for (i in 0 until clipData.itemCount) {
                val candidate = clipData.getItemAt(i).uri
                if (candidate != null) {
                    imageUri = candidate
                    break
                }
            }
            if (imageUri != null) {
                scope.launch {
                    isProcessingAttachment = true
                    val res = withContext(Dispatchers.IO) {
                        NoteAttachmentHelper.compressImageFromUri(context, imageUri)
                    }
                    res.onSuccess { encoded ->
                        attachedImageBase64 = encoded
                        attachmentNotice = false to "Pasted image directly into note!"
                    }.onFailure { err ->
                        attachmentNotice = true to (err.localizedMessage ?: "Could not paste image.")
                    }
                    isProcessingAttachment = false
                }
            }
            transferableContent.consume { item -> item.uri != null }
        }
    }

    val canSubmit = !isBusy &&
        !isProcessingAttachment &&
        subject.isNotBlank() &&
        title.isNotBlank() &&
        (content.isNotBlank() || resourceUrl.isNotBlank() || attachedImageBase64.isNotBlank() || attachedPdf != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Study Note") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Notes Section",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isScience = selectedStream == NoteStream.SCIENCE
                    OutlinedButton(
                        onClick = { selectedStream = NoteStream.SCIENCE },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isScience) VidyoxaIndigo else VidyoxaIndigoBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isScience) VidyoxaIndigoSoft else VidyoxaSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("upload_stream_science")
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = VidyoxaIndigo, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Science", color = VidyoxaIndigo, style = MaterialTheme.typography.labelLarge)
                    }
                    val isArts = selectedStream == NoteStream.ARTS
                    OutlinedButton(
                        onClick = { selectedStream = NoteStream.ARTS },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isArts) VidyoxaAmber else VidyoxaAmberBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isArts) VidyoxaAmberSoft else VidyoxaSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("upload_stream_arts")
                    ) {
                        Icon(Icons.Default.AutoStories, contentDescription = null, tint = VidyoxaAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Arts", color = VidyoxaAmber, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Text(
                    text = "Select Class (5 to 12)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoteClass.entries.chunked(4).forEach { rowClasses ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowClasses.forEach { noteClass ->
                                val isSelected = selectedClass == noteClass
                                OutlinedButton(
                                    onClick = { selectedClass = noteClass },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) VidyoxaIndigo else VidyoxaIndigoBorder
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) VidyoxaIndigoSoft else VidyoxaSurface
                                    ),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("upload_class_${noteClass.number}")
                                ) {
                                    Text(
                                        text = "Cls ${noteClass.number}",
                                        color = if (isSelected) VidyoxaIndigo else VidyoxaSlate600,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = {
                        Text(
                            if (selectedStream == NoteStream.SCIENCE) {
                                "Subject (e.g. Physics, Chemistry, Math)"
                            } else {
                                "Subject (e.g. History, Polity, Literature)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_subject_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes (type or paste text/image)") },
                    minLines = 3,
                    maxLines = 7,
                    modifier = Modifier
                        .fillMaxWidth()
                        .contentReceiver(receiveContentListener)
                        .testTag("note_content_input")
                )

                Text(
                    text = "Attach Image, Clipboard Image, or PDF",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pick_note_image_button")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Image", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isProcessingAttachment = true
                                val res = withContext(Dispatchers.IO) {
                                    NoteAttachmentHelper.readImageFromClipboard(context)
                                }
                                res.onSuccess { encoded ->
                                    if (!encoded.isNullOrBlank()) {
                                        attachedImageBase64 = encoded
                                        attachmentNotice = false to "Pasted image from clipboard!"
                                    } else {
                                        attachmentNotice = true to "No image found on clipboard. Copy an image first, then tap Paste Image."
                                    }
                                }.onFailure { err ->
                                    attachmentNotice = true to (err.localizedMessage ?: "Unable to read clipboard image.")
                                }
                                isProcessingAttachment = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("paste_note_image_button")
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Paste Img", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pick_note_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = VidyoxaRose, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Upload PDF", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { textFilePicker.launch(arrayOf("text/*")) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(importedFileName?.take(10) ?: "Import .txt", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (isProcessingAttachment) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VidyoxaIndigo)
                        Text("Processing attachment...", style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600))
                    }
                }

                attachmentNotice?.let { (isError, msg) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isError) VidyoxaRoseSoft else VidyoxaEmeraldSoft,
                        border = BorderStroke(1.dp, if (isError) VidyoxaRoseBorder else VidyoxaEmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isError) VidyoxaRose else VidyoxaEmerald
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (decodedPreviewImage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VidyoxaSurfaceAlt,
                        border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Attached Image", style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaIndigo))
                                IconButton(
                                    onClick = { attachedImageBase64 = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove image", tint = VidyoxaSlate600, modifier = Modifier.size(16.dp))
                                }
                            }
                            Image(
                                bitmap = decodedPreviewImage,
                                contentDescription = "Selected note image preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 140.dp)
                            )
                        }
                    }
                }

                attachedPdf?.let { pdf ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VidyoxaRoseSoft,
                        border = BorderStroke(1.dp, VidyoxaRoseBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = VidyoxaRose, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${pdf.fileName} (${NoteAttachmentHelper.formatFileSize(pdf.sizeBytes)})",
                                    style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate900),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { attachedPdf = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove PDF", tint = VidyoxaRose, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = resourceUrl,
                    onValueChange = { resourceUrl = it },
                    label = { Text("External Link (optional)") },
                    placeholder = { Text("https://drive.google.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpload(
                        selectedStream,
                        selectedClass,
                        subject,
                        title,
                        content,
                        resourceUrl,
                        attachedImageBase64,
                        attachedPdf
                    )
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                modifier = Modifier.testTag("confirm_upload_note_button")
            ) {
                Text("Upload Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun TeacherPublishNoticeDialog(
    onDismiss: () -> Unit,
    onPublish: (title: String, body: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Notice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Publishes live and sends an instant notification to Teacher & Student devices.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Announcement Message") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(title, body) },
                enabled = title.isNotBlank() && body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo)
            ) { Text("Publish & Notify") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
