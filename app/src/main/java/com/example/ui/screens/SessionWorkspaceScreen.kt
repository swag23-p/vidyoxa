package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ClassSession
import com.example.data.model.ConceptPoll
import com.example.data.model.DoubtItem
import com.example.data.model.DoubtStatus
import com.example.data.model.PracticeQuizResult
import com.example.data.model.PreClassWarmupResult
import com.example.data.model.SessionStatus
import com.example.data.model.StudySummaryResult
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SessionStatusPill
import com.example.ui.components.StatusPill
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
import com.example.ui.theme.VidyoxaAmber
import com.example.ui.theme.VidyoxaAmberBorder
import com.example.ui.theme.VidyoxaAmberSoft
import com.example.ui.theme.VidyoxaBorder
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
import com.example.ui.theme.VidyoxaSlate400
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900
import com.example.ui.theme.VidyoxaSurface
import com.example.ui.theme.VidyoxaSurfaceAlt
import com.example.ui.theme.VidyoxaWhatsApp
import com.example.ui.theme.VidyoxaWhatsAppBorder
import com.example.ui.theme.VidyoxaWhatsAppSoft
import com.example.ui.viewmodel.AiGenState
import com.example.ui.viewmodel.SessionWorkspaceViewModel
import com.example.util.ExternalLinks

@Composable
fun SessionWorkspaceScreen(
    viewModel: SessionWorkspaceViewModel,
    currentUser: UserProfile,
    effectiveRole: UserRole,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val doubtsState by viewModel.doubtsState.collectAsStateWithLifecycle()
    val pollsState by viewModel.pollsState.collectAsStateWithLifecycle()
    val summaryState by viewModel.summaryState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val warmupState by viewModel.warmupState.collectAsStateWithLifecycle()
    val quizSelections by viewModel.quizSelections.collectAsStateWithLifecycle()
    val quizSubmitted by viewModel.quizSubmitted.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Doubt Queue", "Concept Check", "Notes", "AI Study")
    val isInstructor = effectiveRole == UserRole.TEACHER

    Scaffold(
        containerColor = VidyoxaCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = VidyoxaSurface) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("workspace_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to classes",
                                tint = VidyoxaSlate900
                            )
                        }
                        val session = (sessionState as? UiState.Success)?.data
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session?.topic ?: "Session Workspace",
                                style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900),
                                maxLines = 1
                            )
                            Text(
                                text = if (session != null) "${session.subject} • ${session.teacherName}" else "Loading...",
                                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                                maxLines = 1
                            )
                        }
                        if (session != null) {
                            SessionStatusPill(session.parsedStatus)
                            Spacer(Modifier.width(8.dp))
                        }
                    }

                    val session = (sessionState as? UiState.Success)?.data
                    if (session != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!ExternalLinks.openMeetLink(context, session.meetLink)) {
                                        // Could not open browser
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (session.parsedStatus == SessionStatus.LIVE) VidyoxaEmerald else VidyoxaIndigo
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("workspace_join_meet")
                            ) {
                                Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Join Meet")
                            }

                            if (!isInstructor) {
                                OutlinedButton(
                                    onClick = {
                                        val msg = "Hi ${session.teacherName}, I have a question regarding ${session.topic} (${session.subject})."
                                        ExternalLinks.openWhatsAppDirect(context, session.teacherWhatsapp, msg)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("ask_on_whatsapp_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = VidyoxaWhatsApp, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ask on WhatsApp", color = VidyoxaWhatsApp, maxLines = 1)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        val msg = ExternalLinks.formatJoinLinkWhatsAppMessage(
                                            subject = session.subject,
                                            topic = session.topic,
                                            teacherName = session.teacherName,
                                            scheduledAtEpochMs = session.scheduledAtEpochMs,
                                            joinCode = session.joinCode,
                                            meetLink = session.meetLink
                                        )
                                        ExternalLinks.openWhatsAppBroadcast(context, msg)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = VidyoxaWhatsApp, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Send on WhatsApp", color = VidyoxaWhatsApp, maxLines = 1)
                                }
                            }
                        }
                    }

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = VidyoxaSurface,
                        contentColor = VidyoxaIndigo,
                        edgePadding = 12.dp
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("workspace_tab_$index")
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VidyoxaBorder)
                }
            }
        }
    ) { innerPadding ->
        when (val sState = sessionState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VidyoxaCard(borderColor = VidyoxaRoseBorder, containerColor = VidyoxaRoseSoft) {
                        Text(sState.message, color = VidyoxaRose)
                    }
                }
            }
            is UiState.Success -> {
                val session = sState.data
                if (session == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateCard(
                            icon = Icons.Default.Close,
                            title = "Session not found",
                            subtitle = "This class session may have been removed."
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding()
                    ) {
                        when (selectedTab) {
                            0 -> DoubtQueueTab(
                                session = session,
                                doubtsState = doubtsState,
                                isInstructor = isInstructor,
                                isBusy = isBusy,
                                currentUserName = currentUser.displayName,
                                onSubmitDoubt = { q, anon ->
                                    viewModel.submitDoubt(session, q, anon, currentUser.displayName)
                                },
                                onMarkAnswered = { doubtId, reply ->
                                    viewModel.markDoubtAnswered(doubtId, reply)
                                },
                                onMessageWhatsApp = { doubt ->
                                    val msg = "*VIDYOXA Doubt Follow-up*\nClass: ${session.topic}\nQuestion from ${doubt.studentName}:\n\"${doubt.question}\"\n\nReply: "
                                    ExternalLinks.openWhatsAppBroadcast(context, msg)
                                }
                            )
                            1 -> ConceptCheckTab(
                                session = session,
                                pollsState = pollsState,
                                isInstructor = isInstructor,
                                currentUserId = currentUser.userId,
                                isBusy = isBusy,
                                onCreatePoll = { q, opts, correct ->
                                    viewModel.createPoll(session, q, opts, correct)
                                },
                                onToggleActive = { pollId, active ->
                                    viewModel.togglePollActive(pollId, active)
                                },
                                onVote = { pollId, idx ->
                                    viewModel.votePoll(pollId, idx)
                                }
                            )
                            2 -> NotesTranscriptTab(
                                session = session,
                                isInstructor = isInstructor,
                                isBusy = isBusy,
                                onSaveNotes = { notes -> viewModel.saveNotes(notes) }
                            )
                            3 -> AiStudyGeneratorTab(
                                session = session,
                                summaryState = summaryState,
                                quizState = quizState,
                                warmupState = warmupState,
                                quizSelections = quizSelections,
                                quizSubmitted = quizSubmitted,
                                onGenerateSummary = { viewModel.generateSummary(session) },
                                onGenerateQuiz = { viewModel.generateQuiz(session) },
                                onSelectQuizAnswer = { qIdx, oIdx -> viewModel.selectQuizAnswer(qIdx, oIdx) },
                                onSubmitQuiz = { viewModel.submitQuiz() },
                                onResetQuiz = { viewModel.resetQuizAnswers() },
                                onGenerateWarmup = { viewModel.generateWarmup(session) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoubtQueueTab(
    session: ClassSession,
    doubtsState: UiState<List<DoubtItem>>,
    isInstructor: Boolean,
    isBusy: Boolean,
    currentUserName: String,
    onSubmitDoubt: (question: String, anonymousPost: Boolean) -> Unit,
    onMarkAnswered: (doubtId: String, reply: String) -> Unit,
    onMessageWhatsApp: (DoubtItem) -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    var postAnonymously by remember { mutableStateOf(false) }
    var replyingDoubt by remember { mutableStateOf<DoubtItem?>(null) }
    var replyText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isInstructor) {
            item {
                VidyoxaCard {
                    Text(
                        text = "Ask a Doubt",
                        style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Type your question about ${session.topic}") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doubt_question_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Post Anonymously",
                                style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                            )
                            Text(
                                "Hide your name ($currentUserName) from class",
                                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                            )
                        }
                        Switch(
                            checked = postAnonymously,
                            onCheckedChange = { postAnonymously = it },
                            modifier = Modifier.testTag("doubt_anonymous_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSubmitDoubt(questionText, postAnonymously)
                            questionText = ""
                        },
                        enabled = !isBusy && questionText.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("submit_doubt_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Submit to Doubt Queue")
                    }
                }
            }
        }

        when (doubtsState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = VidyoxaIndigo)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                        Text(doubtsState.message, color = VidyoxaRose)
                    }
                }
            }
            is UiState.Success -> {
                val doubts = doubtsState.data
                if (doubts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Forum,
                            title = "No doubts posted yet",
                            subtitle = if (isInstructor) "Student questions will appear here live." else "Ask a question above or tap Ask on WhatsApp."
                        )
                    }
                } else {
                    items(doubts, key = { it.id }) { doubt ->
                        VidyoxaCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = doubt.studentName,
                                    style = MaterialTheme.typography.labelLarge.copy(color = VidyoxaSlate900)
                                )
                                if (doubt.parsedStatus == DoubtStatus.ANSWERED) {
                                    StatusPill("Answered", VidyoxaEmeraldSoft, VidyoxaEmerald, VidyoxaEmeraldBorder)
                                } else {
                                    StatusPill("Open", VidyoxaAmberSoft, VidyoxaAmber, VidyoxaAmberBorder)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = doubt.question,
                                style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate900)
                            )
                            if (doubt.teacherReply.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = VidyoxaEmeraldSoft,
                                    border = BorderStroke(1.dp, VidyoxaEmeraldBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Answer: ${doubt.teacherReply}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate900),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            if (isInstructor) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (doubt.parsedStatus == DoubtStatus.OPEN) {
                                        Button(
                                            onClick = {
                                                replyingDoubt = doubt
                                                replyText = ""
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Mark Answered", maxLines = 1)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onMessageWhatsApp(doubt) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = VidyoxaWhatsApp, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Message on WhatsApp", color = VidyoxaWhatsApp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }

    if (replyingDoubt != null) {
        AlertDialog(
            onDismissRequest = { replyingDoubt = null },
            title = { Text("Mark Doubt as Answered") },
            text = {
                Column {
                    Text(
                        replyingDoubt!!.question,
                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Short written reply (optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarkAnswered(replyingDoubt!!.id, replyText)
                        replyingDoubt = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo)
                ) {
                    Text("Mark Answered")
                }
            },
            dismissButton = {
                TextButton(onClick = { replyingDoubt = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ConceptCheckTab(
    session: ClassSession,
    pollsState: UiState<List<ConceptPoll>>,
    isInstructor: Boolean,
    currentUserId: String,
    isBusy: Boolean,
    onCreatePoll: (question: String, options: List<String>, correctIndex: Int) -> Unit,
    onToggleActive: (pollId: String, active: Boolean) -> Unit,
    onVote: (pollId: String, optionIndex: Int) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isInstructor) {
            item {
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("launch_concept_check_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Launch Quick Concept Check")
                }
            }
        }

        when (pollsState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = VidyoxaIndigo)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                        Text(pollsState.message, color = VidyoxaRose)
                    }
                }
            }
            is UiState.Success -> {
                val polls = pollsState.data
                if (polls.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Poll,
                            title = "No concept checks yet",
                            subtitle = if (isInstructor) "Launch a quick 1-question check to gauge understanding." else "Live poll questions from your teacher will appear here."
                        )
                    }
                } else {
                    items(polls, key = { it.id }) { poll ->
                        val hasVoted = currentUserId in poll.voterIds
                        val totalVotes = poll.optionCounts.sum().coerceAtLeast(0L)
                        VidyoxaCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$totalVotes votes",
                                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate600)
                                )
                                if (poll.active) {
                                    StatusPill("Live Poll", VidyoxaEmeraldSoft, VidyoxaEmerald, VidyoxaEmeraldBorder, showDot = true)
                                } else {
                                    StatusPill("Closed", VidyoxaSurfaceAlt, VidyoxaSlate600, VidyoxaBorder)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = poll.question,
                                style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
                            )
                            Spacer(Modifier.height(12.dp))

                            poll.options.forEachIndexed { idx, opt ->
                                val count = poll.optionCounts.getOrElse(idx) { 0L }
                                val pct = if (totalVotes > 0L) (count * 100f / totalVotes).toInt() else 0
                                val isCorrect = poll.correctOptionIndex.toInt() == idx
                                val showResults = isInstructor || hasVoted || !poll.active

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (showResults && isCorrect) VidyoxaEmeraldSoft else VidyoxaSurfaceAlt,
                                    border = BorderStroke(
                                        1.dp,
                                        if (showResults && isCorrect) VidyoxaEmeraldBorder else VidyoxaBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isInstructor && poll.active && !hasVoted && !isBusy) {
                                            onVote(poll.id, idx)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = VidyoxaSlate900,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (showResults) {
                                                Text(
                                                    text = "$pct% ($count)",
                                                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate900)
                                                )
                                            }
                                        }
                                        if (showResults) {
                                            Spacer(Modifier.height(6.dp))
                                            LinearProgressIndicator(
                                                progress = { if (totalVotes > 0) count.toFloat() / totalVotes else 0f },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = if (isCorrect) VidyoxaEmerald else VidyoxaIndigo,
                                                trackColor = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            if (isInstructor) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onToggleActive(poll.id, !poll.active) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, VidyoxaBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(if (poll.active) "Close Poll" else "Reopen Poll")
                                }
                            }
                        }
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }

    if (showCreateDialog) {
        CreatePollDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { q, opts, correct ->
                onCreatePoll(q, opts, correct)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreatePollDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>, Int) -> Unit
) {
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "", "", "") }
    var correctIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Concept Check") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Question") },
                    modifier = Modifier.fillMaxWidth()
                )
                options.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx }
                        )
                        OutlinedTextField(
                            value = value,
                            onValueChange = { options[idx] = it },
                            label = { Text("Option ${idx + 1}" + if (idx >= 2) " (optional)" else "") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    "Select the radio button next to the correct option.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
            }
        },
        confirmButton = {
            val validOpts = options.map { it.trim() }.filter { it.isNotBlank() }
            Button(
                onClick = { onCreate(question, validOpts, correctIdx) },
                enabled = question.isNotBlank() && validOpts.size >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo)
            ) {
                Text("Launch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NotesTranscriptTab(
    session: ClassSession,
    isInstructor: Boolean,
    isBusy: Boolean,
    onSaveNotes: (String) -> Unit
) {
    var notesDraft by remember(session.id, session.notes) { mutableStateOf(session.notes) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VidyoxaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = VidyoxaIndigo)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Class Notes & Transcript",
                        style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (isInstructor) {
                    Text(
                        text = "Write structured lesson notes, key formulas, or paste session transcript text. VIDYOXA AI Study Generator uses these notes automatically.",
                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        label = { Text("Lesson notes, formulas, or transcript") },
                        minLines = 8,
                        maxLines = 16,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_notes_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSaveNotes(notesDraft) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_notes_button")
                    ) {
                        Text("Save Notes & Transcript")
                    }
                } else {
                    if (session.notes.isBlank()) {
                        EmptyStateCard(
                            icon = Icons.Default.Description,
                            title = "No class notes posted yet",
                            subtitle = "Your teacher can add lesson notes and transcripts here."
                        )
                    } else {
                        Text(
                            text = session.notes,
                            style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate900)
                        )
                    }
                }
            }
        }
        item { VidyoxaFooter() }
    }
}

@Composable
private fun AiStudyGeneratorTab(
    session: ClassSession,
    summaryState: AiGenState<StudySummaryResult>,
    quizState: AiGenState<PracticeQuizResult>,
    warmupState: AiGenState<PreClassWarmupResult>,
    quizSelections: Map<Int, Int>,
    quizSubmitted: Boolean,
    onGenerateSummary: () -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectQuizAnswer: (Int, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    onGenerateWarmup: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Summary, 1=Quiz, 2=Warm-Up

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VidyoxaCard(
                containerColor = VidyoxaIndigoSoft,
                borderColor = VidyoxaIndigoBorder
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VidyoxaIndigo)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "VIDYOXA AI Study Generator",
                        style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaIndigo)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Generates study aids from \"${session.topic}\"" +
                        if (session.notes.isNotBlank()) " and class notes/transcript." else " and lesson agenda.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiModePill("Summary", selected = mode == 0, onClick = { mode = 0 }, modifier = Modifier.weight(1f))
                    AiModePill("5-Q Quiz", selected = mode == 1, onClick = { mode = 1 }, modifier = Modifier.weight(1f))
                    AiModePill("Warm-Up", selected = mode == 2, onClick = { mode = 2 }, modifier = Modifier.weight(1f))
                }
            }
        }

        when (mode) {
            0 -> item {
                AiSummarySection(
                    state = summaryState,
                    onGenerate = onGenerateSummary
                )
            }
            1 -> item {
                AiQuizSection(
                    state = quizState,
                    selections = quizSelections,
                    submitted = quizSubmitted,
                    onGenerate = onGenerateQuiz,
                    onSelectAnswer = onSelectQuizAnswer,
                    onSubmit = onSubmitQuiz,
                    onReset = onResetQuiz
                )
            }
            2 -> item {
                AiWarmupSection(
                    state = warmupState,
                    onGenerate = onGenerateWarmup
                )
            }
        }

        item { VidyoxaFooter() }
    }
}

@Composable
private fun AiModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) VidyoxaIndigo else VidyoxaSurface,
        border = BorderStroke(1.dp, if (selected) VidyoxaIndigo else VidyoxaIndigoBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Color.White else VidyoxaIndigo,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AiSummarySection(
    state: AiGenState<StudySummaryResult>,
    onGenerate: () -> Unit
) {
    when (state) {
        is AiGenState.Idle -> {
            EmptyStateCard(
                icon = Icons.Default.AutoAwesome,
                title = "Structured Summary",
                subtitle = "Create scannable revision bullet points and core takeaways.",
                actionLabel = "Generate Summary",
                onAction = onGenerate,
                actionTestTag = "generate_summary_button"
            )
        }
        is AiGenState.Loading -> {
            VidyoxaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = VidyoxaIndigo, strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Generating structured summary...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is AiGenState.Error -> {
            VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                Text(state.message, color = VidyoxaRose, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onGenerate) { Text("Retry") }
            }
        }
        is AiGenState.Success -> {
            val data = state.data
            VidyoxaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Structured Summary", style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900))
                    IconButton(onClick = onGenerate) {
                        Icon(Icons.Default.Refresh, contentDescription = "Regenerate summary", tint = VidyoxaIndigo)
                    }
                }
                if (data.overview.isNotBlank()) {
                    Text(data.overview, style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate600))
                    Spacer(Modifier.height(12.dp))
                }
                if (data.bulletPoints.isNotEmpty()) {
                    Text("Revision Points", style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900))
                    Spacer(Modifier.height(6.dp))
                    data.bulletPoints.forEach { bullet ->
                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                            Text("•  ", color = VidyoxaIndigo, fontWeight = FontWeight.Bold)
                            Text(bullet, style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate900))
                        }
                    }
                }
                if (data.keyTakeaways.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = VidyoxaBorder)
                    Spacer(Modifier.height(12.dp))
                    Text("Core Takeaways", style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaIndigo))
                    Spacer(Modifier.height(6.dp))
                    data.keyTakeaways.forEach { takeaway ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VidyoxaSurfaceAlt,
                            border = BorderStroke(1.dp, VidyoxaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(
                                text = takeaway,
                                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate900),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiQuizSection(
    state: AiGenState<PracticeQuizResult>,
    selections: Map<Int, Int>,
    submitted: Boolean,
    onGenerate: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onSubmit: () -> Unit,
    onReset: () -> Unit
) {
    when (state) {
        is AiGenState.Idle -> {
            EmptyStateCard(
                icon = Icons.Default.Quiz,
                title = "5-Question Practice Quiz",
                subtitle = "Test your understanding with instant scoring and explanations.",
                actionLabel = "Generate 5-Question Quiz",
                onAction = onGenerate,
                actionTestTag = "generate_quiz_button"
            )
        }
        is AiGenState.Loading -> {
            VidyoxaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = VidyoxaIndigo, strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Building 5-question practice quiz...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is AiGenState.Error -> {
            VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                Text(state.message, color = VidyoxaRose, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onGenerate) { Text("Retry") }
            }
        }
        is AiGenState.Success -> {
            val questions = state.data.questions
            val score = questions.indices.count { qIdx -> selections[qIdx] == questions[qIdx].correctIndex }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (submitted) {
                    VidyoxaCard(containerColor = VidyoxaEmeraldSoft, borderColor = VidyoxaEmeraldBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Quiz Score", style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaEmerald))
                                Text(
                                    text = "$score / ${questions.size} correct",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = VidyoxaSlate900,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onReset) { Text("Retake") }
                                OutlinedButton(onClick = onGenerate) { Text("New Quiz") }
                            }
                        }
                    }
                }

                questions.forEachIndexed { qIdx, q ->
                    val chosen = selections[qIdx]
                    VidyoxaCard {
                        Text(
                            text = "Q${qIdx + 1}. ${q.question}",
                            style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                        )
                        Spacer(Modifier.height(10.dp))
                        q.options.forEachIndexed { oIdx, opt ->
                            val isSelected = chosen == oIdx
                            val isCorrect = oIdx == q.correctIndex
                            val bgColor = when {
                                submitted && isCorrect -> VidyoxaEmeraldSoft
                                submitted && isSelected && !isCorrect -> VidyoxaRoseSoft
                                isSelected -> VidyoxaIndigoSoft
                                else -> VidyoxaSurfaceAlt
                            }
                            val borderColor = when {
                                submitted && isCorrect -> VidyoxaEmeraldBorder
                                submitted && isSelected && !isCorrect -> VidyoxaRoseBorder
                                isSelected -> VidyoxaIndigo
                                else -> VidyoxaBorder
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !submitted) { onSelectAnswer(qIdx, oIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = isSelected, onClick = { if (!submitted) onSelectAnswer(qIdx, oIdx) })
                                    Spacer(Modifier.width(6.dp))
                                    Text(opt, style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate900))
                                }
                            }
                        }
                        if (submitted && q.explanation.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Explanation: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                            )
                        }
                    }
                }

                if (!submitted) {
                    Button(
                        onClick = onSubmit,
                        enabled = selections.size == questions.size,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_ai_quiz_button")
                    ) {
                        Text("Check Answers (${selections.size}/${questions.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun AiWarmupSection(
    state: AiGenState<PreClassWarmupResult>,
    onGenerate: () -> Unit
) {
    when (state) {
        is AiGenState.Idle -> {
            EmptyStateCard(
                icon = Icons.Default.AutoAwesome,
                title = "Pre-Class Warm-Up",
                subtitle = "3 quick readiness questions to review before joining the Meet.",
                actionLabel = "Generate 3 Warm-Up Questions",
                onAction = onGenerate,
                actionTestTag = "generate_warmup_button"
            )
        }
        is AiGenState.Loading -> {
            VidyoxaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = VidyoxaIndigo, strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Preparing 3 pre-class warm-up questions...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is AiGenState.Error -> {
            VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                Text(state.message, color = VidyoxaRose, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onGenerate) { Text("Retry") }
            }
        }
        is AiGenState.Success -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pre-Class Warm-Up", style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900))
                    OutlinedButton(onClick = onGenerate) { Text("Regenerate") }
                }
                state.data.questions.forEachIndexed { idx, w ->
                    var revealed by remember(w.question) { mutableStateOf(false) }
                    VidyoxaCard {
                        if (w.focusArea.isNotBlank()) {
                            StatusPill(
                                text = w.focusArea,
                                containerColor = VidyoxaIndigoSoft,
                                contentColor = VidyoxaIndigo,
                                borderColor = VidyoxaIndigoBorder
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(
                            text = "${idx + 1}. ${w.question}",
                            style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                        )
                        Spacer(Modifier.height(8.dp))
                        if (revealed) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VidyoxaSurfaceAlt,
                                border = BorderStroke(1.dp, VidyoxaBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = w.sampleAnswer,
                                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            TextButton(onClick = { revealed = true }) {
                                Text("Show Readiness Hint", color = VidyoxaIndigo)
                            }
                        }
                    }
                }
            }
        }
    }
}
