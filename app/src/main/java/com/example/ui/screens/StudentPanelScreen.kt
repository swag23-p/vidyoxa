package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.ui.theme.VidyoxaCanvas
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaIndigoBorder
import com.example.ui.theme.VidyoxaIndigoSoft
import com.example.ui.theme.VidyoxaRose
import com.example.ui.theme.VidyoxaRoseBorder
import com.example.ui.theme.VidyoxaRoseSoft
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900
import com.example.ui.theme.VidyoxaSurface
import com.example.ui.viewmodel.DashboardViewModel
import com.example.util.ExternalLinks
import com.example.util.NoteAttachmentHelper
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun StudentPanelScreen(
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
    val myExamSubmissions by viewModel.myExamSubmissionsState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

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
    var activeAnswerExam by remember { mutableStateOf<Pair<ExamPaper, ExamSubmission?>?>(null) }
    var previewImagePayload by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var openedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Scaffold(
        containerColor = VidyoxaCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            VidyoxaTopBar(
                userName = currentUser.displayName,
                activeRole = UserRole.STUDENT,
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
                    icon = { Icon(Icons.Default.VideoCall, contentDescription = null) },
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
                0 -> StudentClassesTab(
                    sessionsState = sessionsState,
                    isBusy = isBusy,
                    onJoinByLink = { raw -> viewModel.joinSessionByLink(raw) },
                    onJoinMeet = { s -> ExternalLinks.openMeetLink(context, s.meetLink) },
                    onOpenWorkspace = onOpenWorkspace
                )
                1 -> StudentNotesTab(
                    notesState = notesState,
                    onOpenResource = { url -> ExternalLinks.openResourceUrl(context, url) },
                    onPreviewImage = { note -> previewImagePayload = Triple(note.id, note.title, note.imageBase64) },
                    onCopyImage = { note ->
                        val ok = NoteAttachmentHelper.copyNoteImageToClipboard(context, note.id, note.imageBase64)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (ok) "Image copied! You can paste it anywhere." else "Could not copy image."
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
                    }
                )
                2 -> StudentExamsTab(
                    examsState = examsState,
                    mySubmissions = myExamSubmissions,
                    onPreviewQuestionImage = { exam ->
                        previewImagePayload = Triple("exam_${exam.id}", "${exam.title} — Question Paper", exam.questionImageBase64)
                    },
                    onUploadOrEditAnswer = { exam, existing ->
                        activeAnswerExam = exam to existing
                    },
                    onPreviewAnswerImage = { exam, sub ->
                        previewImagePayload = Triple(
                            "my_ans_${exam.id}",
                            "${exam.title} — Your Answer",
                            sub.answerImageBase64
                        )
                    },
                    onShareWhatsApp = { exam ->
                        val msg = ExternalLinks.formatExamWhatsAppMessage(
                            subject = exam.subject,
                            title = exam.title,
                            totalMarks = exam.totalMarks,
                            instructions = exam.instructions
                        )
                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                    }
                )
                3 -> StudentNoticesTab(
                    announcementsState = announcementsState,
                    hasNotificationPermission = hasNotificationPermission,
                    onEnableNotifications = onRequestNotificationPermission,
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
                    }
                )
            }
        }
    }

    activeAnswerExam?.let { (exam, existingSubmission) ->
        StudentSubmitAnswerDialog(
            exam = exam,
            existingSubmission = existingSubmission,
            isBusy = isBusy,
            onDismiss = { activeAnswerExam = null },
            onSubmit = { answerText, answerImageBase64 ->
                viewModel.submitExamAnswer(
                    examId = exam.id,
                    studentName = currentUser.displayName,
                    answerText = answerText,
                    answerImageBase64 = answerImageBase64
                )
                activeAnswerExam = null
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
                        if (ok) "Image copied! You can paste it anywhere." else "Could not copy image."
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
}

@Composable
private fun StudentClassesTab(
    sessionsState: UiState<List<ClassSession>>,
    isBusy: Boolean,
    onJoinByLink: (String) -> Unit,
    onJoinMeet: (ClassSession) -> Unit,
    onOpenWorkspace: (String) -> Unit
) {
    var filterStatus by remember { mutableStateOf<SessionStatus?>(null) }
    var joinLinkInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Student Portal", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
            Spacer(Modifier.height(10.dp))

            VidyoxaCard(
                containerColor = VidyoxaIndigoSoft,
                borderColor = VidyoxaIndigoBorder,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = VidyoxaIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Join Class via Teacher Link",
                        style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap a link from WhatsApp or paste your teacher's join link / code below.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = joinLinkInput,
                        onValueChange = { joinLinkInput = it },
                        placeholder = { Text("https://vidyoxa.app/join/VX...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_join_link_input")
                    )
                    Button(
                        onClick = {
                            val raw = joinLinkInput
                            joinLinkInput = ""
                            onJoinByLink(raw)
                        },
                        enabled = !isBusy && ExternalLinks.extractJoinCode(joinLinkInput).length >= 4,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("student_join_link_button")
                    ) {
                        Text("Join")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filterStatus == null, onClick = { filterStatus = null }, label = { Text("All") })
                SessionStatus.entries.forEach { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = st },
                        label = { Text(st.label) }
                    )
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
                val filtered = sessionsState.data.filter { filterStatus == null || it.parsedStatus == filterStatus }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.VideoCall,
                            title = "No classes joined yet",
                            subtitle = "Paste a join link shared by your teacher on WhatsApp to join their class."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { session ->
                        ClassSessionCard(
                            session = session,
                            showInstructorControls = false,
                            onJoinMeet = { onJoinMeet(session) },
                            onOpenWorkspace = { onOpenWorkspace(session.id) }
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@Composable
private fun StudentNotesTab(
    notesState: UiState<List<StudyNote>>,
    onOpenResource: (String) -> Unit,
    onPreviewImage: (StudyNote) -> Unit,
    onCopyImage: (StudyNote) -> Unit,
    onOpenPdf: (StudyNote) -> Unit,
    onShareWhatsApp: (StudyNote) -> Unit
) {
    var selectedStream by remember { mutableStateOf(NoteStream.SCIENCE) }
    var selectedClassKey by remember { mutableStateOf(NOTE_CLASS_FILTER_ALL) }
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
            Text("Study Notes", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
            Text(
                text = "Browse Science, Arts & Class 5–12 notes, images and PDFs",
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )
        }
        item {
            NoteStreamSwitcher(
                selectedStream = selectedStream,
                scienceCount = scienceCount,
                artsCount = artsCount,
                onSelectStream = { selectedStream = it }
            )
        }
        item {
            val streamNotesForCounts = remember(loadedNotes, selectedStream) {
                loadedNotes.filter { it.parsedStream == selectedStream }
            }
            NoteClassFilterBar(
                selectedClassKey = selectedClassKey,
                allNotesInStream = streamNotesForCounts,
                onSelectClassKey = { selectedClassKey = it }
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
                            title = "No $scopeTitle notes yet",
                            subtitle = "$scopeTitle notes, images, and PDFs uploaded by teachers will appear here."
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
                            onDelete = null
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@Composable
private fun StudentNoticesTab(
    announcementsState: UiState<List<Announcement>>,
    hasNotificationPermission: Boolean,
    onEnableNotifications: () -> Unit,
    onShareWhatsApp: (Announcement) -> Unit,
    onShareNotice: (Announcement) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Notices", style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900))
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
                            subtitle = "Notices published by teachers will notify your device and appear here."
                        )
                    }
                } else {
                    items(announcementsState.data, key = { it.id }) { ann ->
                        AnnouncementCard(
                            announcement = ann,
                            onShareWhatsApp = { onShareWhatsApp(ann) },
                            onShareNotice = { onShareNotice(ann) }
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}
