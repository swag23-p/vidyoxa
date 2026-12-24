package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.AiStudyRepository
import com.example.data.repository.AuthProfileRepository
import com.example.data.repository.VidyoxaRepository
import com.example.ui.components.VidyoxaCard
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.OwnerSecurityCodeDialog
import com.example.ui.screens.OwnerSecurityCodeScreen
import com.example.ui.screens.SessionWorkspaceScreen
import com.example.ui.screens.StudentPanelScreen
import com.example.ui.screens.TeacherPanelScreen
import com.example.ui.screens.TeacherSecurityCodeDialog
import com.example.ui.screens.TeacherSecurityCodeScreen
import com.example.ui.screens.signOutUser
import com.example.ui.theme.VidyoxaCanvas
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaRose
import com.example.ui.theme.VidyoxaRoseBorder
import com.example.ui.theme.VidyoxaRoseSoft
import com.example.ui.theme.VidyoxaTheme
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.OwnerDashboardViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.SessionWorkspaceViewModel
import com.example.util.ExternalLinks
import com.example.util.NoticeNotificationHelper
import com.example.util.configureAppCheck
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private var incomingJoinCodeState = mutableStateOf<String?>(null)
    private var openNoticesTabState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)
        NoticeNotificationHelper.ensureChannel(this)
        extractJoinCodeFromIntent(intent)?.let { incomingJoinCodeState.value = it }
        if (intent?.getBooleanExtra(NoticeNotificationHelper.EXTRA_OPEN_NOTICES, false) == true) {
            openNoticesTabState.value = true
        }

        enableEdgeToEdge()
        setContent {
            VidyoxaTheme {
                VidyoxaAppContent(
                    pendingJoinCode = incomingJoinCodeState.value,
                    onConsumeJoinCode = { incomingJoinCodeState.value = null },
                    openNoticesTab = openNoticesTabState.value,
                    onConsumedOpenNoticesTab = { openNoticesTabState.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractJoinCodeFromIntent(intent)?.let { incomingJoinCodeState.value = it }
        if (intent.getBooleanExtra(NoticeNotificationHelper.EXTRA_OPEN_NOTICES, false)) {
            openNoticesTabState.value = true
        }
    }

    private fun extractJoinCodeFromIntent(intent: Intent?): String? {
        val dataStr = intent?.dataString ?: return null
        val code = ExternalLinks.extractJoinCode(dataStr)
        return code.takeIf { it.length >= 4 }
    }
}

@Composable
fun VidyoxaAppContent(
    pendingJoinCode: String? = null,
    onConsumeJoinCode: () -> Unit = {},
    openNoticesTab: Boolean = false,
    onConsumedOpenNoticesTab: () -> Unit = {}
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var selectedPortalRole by remember(pendingJoinCode) {
        mutableStateOf(UserRole.STUDENT)
    }
    var syncPortalFromAuth by remember { mutableStateOf(false) }
    var requestedOwnerDashboard by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                requestedOwnerDashboard = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            initialPortalRole = selectedPortalRole,
            hasPendingJoinLink = !pendingJoinCode.isNullOrBlank(),
            onSelectPortalRole = { selectedPortalRole = it },
            onAuthSuccess = { portalRole, explicitlySelected, openOwnerDashboard ->
                selectedPortalRole = portalRole
                syncPortalFromAuth = explicitlySelected && !openOwnerDashboard
                requestedOwnerDashboard = openOwnerDashboard
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedVidyoxaRouter(
                firebaseUser = user,
                initialPortalRole = selectedPortalRole,
                syncPortalFromAuth = syncPortalFromAuth,
                onConsumedAuthPortalSync = { syncPortalFromAuth = false },
                initialOwnerMode = requestedOwnerDashboard,
                onConsumedOwnerMode = { requestedOwnerDashboard = false },
                pendingJoinCode = pendingJoinCode,
                onConsumeJoinCode = onConsumeJoinCode,
                openNoticesTab = openNoticesTab,
                onConsumedOpenNoticesTab = onConsumedOpenNoticesTab
            )
        }
    }
}

@Composable
private fun AuthenticatedVidyoxaRouter(
    firebaseUser: FirebaseUser,
    initialPortalRole: UserRole,
    syncPortalFromAuth: Boolean,
    onConsumedAuthPortalSync: () -> Unit,
    initialOwnerMode: Boolean,
    onConsumedOwnerMode: () -> Unit,
    pendingJoinCode: String?,
    onConsumeJoinCode: () -> Unit,
    openNoticesTab: Boolean,
    onConsumedOpenNoticesTab: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileViewModel: ProfileViewModel = viewModel(
        key = "profile_${firebaseUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                ProfileViewModel(AuthProfileRepository(db), firebaseUser.uid)
            }
        }
    )

    val profileState by profileViewModel.profileState.collectAsStateWithLifecycle()
    val isBusy by profileViewModel.isBusy.collectAsStateWithLifecycle()
    val profileFeedback by profileViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(profileFeedback) {
        val msg = profileFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            profileViewModel.clearFeedback()
        }
    }

    val onSignOut: () -> Unit = {
        signOutUser(credentialManager, scope)
    }

    var isTeacherVerified by remember(firebaseUser.uid) { mutableStateOf(false) }
    var pendingTeacherPortalGate by remember(firebaseUser.uid) { mutableStateOf(false) }
    var showTeacherCodeDialog by remember(firebaseUser.uid) { mutableStateOf(false) }
    var isOwnerVerified by remember(firebaseUser.uid) { mutableStateOf(false) }
    var isOwnerDashboardOpen by remember(firebaseUser.uid) { mutableStateOf(initialOwnerMode) }
    var showOwnerCodeDialog by remember(firebaseUser.uid) { mutableStateOf(false) }

    val verifyOwnerWithBackend: suspend (String) -> Result<Unit> = remember(firebaseUser.uid, context) {
        { accessCode ->
            val db = FirebaseFirestore.getInstance(context.applicationContext.getString(R.string.firestore_database_id))
            VidyoxaRepository(db).verifyOwnerAccessCode(accessCode)
        }
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VidyoxaCanvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = VidyoxaIndigo)
            }
        }
        is UiState.Error -> {
            Scaffold(
                containerColor = VidyoxaCanvas,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                        Column {
                            Text(state.message, color = VidyoxaRose)
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = onSignOut) {
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }
        }
        is UiState.Success -> {
            val profile = state.data
            if (isOwnerDashboardOpen) {
                if (!isOwnerVerified) {
                    OwnerSecurityCodeScreen(
                        userEmail = firebaseUser.email.orEmpty(),
                        onVerifyWithBackend = verifyOwnerWithBackend,
                        onVerified = { isOwnerVerified = true },
                        onBackToPortals = {
                            isOwnerDashboardOpen = false
                            onConsumedOwnerMode()
                        },
                        onSignOut = onSignOut
                    )
                } else {
                    val ownerViewModel: OwnerDashboardViewModel = viewModel(
                        key = "owner_${firebaseUser.uid}",
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                OwnerDashboardViewModel(VidyoxaRepository(db))
                            }
                        }
                    )
                    OwnerDashboardScreen(
                        viewModel = ownerViewModel,
                        currentUserUid = firebaseUser.uid,
                        currentUserName = profile?.displayName.orEmpty().ifBlank { firebaseUser.displayName.orEmpty() },
                        hasUserProfile = profile != null,
                        onSwitchPortalRole = { newRole ->
                            isOwnerDashboardOpen = false
                            onConsumedOwnerMode()
                            if (profile != null) {
                                if (newRole == UserRole.TEACHER && !isTeacherVerified) {
                                    pendingTeacherPortalGate = true
                                } else {
                                    pendingTeacherPortalGate = false
                                    profileViewModel.switchPortalRole(newRole)
                                }
                            }
                        },
                        onExitOwnerDashboard = {
                            isOwnerDashboardOpen = false
                            onConsumedOwnerMode()
                        },
                        onSignOut = onSignOut
                    )
                }
            } else if (profile == null) {
                OnboardingScreen(
                    firebaseUser = firebaseUser,
                    initialPortalRole = initialPortalRole,
                    isBusy = isBusy,
                    feedbackMessage = profileFeedback,
                    onTeacherCodeVerified = { isTeacherVerified = true },
                    onComplete = { name, phone, role ->
                        profileViewModel.completeOnboarding(firebaseUser, name, phone, role)
                    },
                    onSignOut = onSignOut
                )
            } else {
                // Keep stored profile role & status aligned with Student/Teacher selection or join-link intent,
                // while never promoting to TEACHER until security code 11114 is verified.
                LaunchedEffect(profile.userId, profile.role, profile.status, syncPortalFromAuth, pendingJoinCode, isTeacherVerified) {
                    if (!pendingJoinCode.isNullOrBlank()) {
                        pendingTeacherPortalGate = false
                        if (profile.role != UserRole.STUDENT.name || profile.status != "ACTIVE") {
                            profileViewModel.switchPortalRole(UserRole.STUDENT)
                        }
                        onConsumedAuthPortalSync()
                    } else if (syncPortalFromAuth) {
                        if (initialPortalRole == UserRole.TEACHER) {
                            if (isTeacherVerified) {
                                pendingTeacherPortalGate = false
                                if (profile.role != UserRole.TEACHER.name || profile.status != "ACTIVE") {
                                    profileViewModel.switchPortalRole(UserRole.TEACHER)
                                }
                            } else {
                                pendingTeacherPortalGate = true
                            }
                        } else {
                            pendingTeacherPortalGate = false
                            if (profile.role != UserRole.STUDENT.name || profile.status != "ACTIVE") {
                                profileViewModel.switchPortalRole(UserRole.STUDENT)
                            }
                        }
                        onConsumedAuthPortalSync()
                    } else if (profile.role == "OWNER" || profile.status != "ACTIVE") {
                        profileViewModel.switchPortalRole(profile.parsedRole)
                    }
                }

                val activeRole = profile.parsedRole
                val needsTeacherVerification = !isTeacherVerified &&
                    (pendingTeacherPortalGate || activeRole == UserRole.TEACHER)

                if (needsTeacherVerification) {
                    TeacherSecurityCodeScreen(
                        userName = profile.displayName,
                        userEmail = profile.email,
                        isBusy = isBusy,
                        onCodeVerified = {
                            isTeacherVerified = true
                            pendingTeacherPortalGate = false
                            if (profile.role != UserRole.TEACHER.name || profile.status != "ACTIVE") {
                                profileViewModel.switchPortalRole(UserRole.TEACHER)
                            }
                        },
                        onContinueAsStudent = {
                            pendingTeacherPortalGate = false
                            if (profile.role != UserRole.STUDENT.name || profile.status != "ACTIVE") {
                                profileViewModel.switchPortalRole(UserRole.STUDENT)
                            }
                        },
                        onSignOut = onSignOut
                    )
                } else {
                    RoleWorkspaceContainer(
                        profile = profile,
                        activeRole = activeRole,
                        pendingJoinCode = pendingJoinCode,
                        onConsumeJoinCode = onConsumeJoinCode,
                        openNoticesTab = openNoticesTab,
                        onConsumedOpenNoticesTab = onConsumedOpenNoticesTab,
                        onOpenOwnerDashboard = {
                            if (isOwnerVerified) {
                                isOwnerDashboardOpen = true
                            } else {
                                showOwnerCodeDialog = true
                            }
                        },
                        onSwitchPortalRole = { newRole ->
                            if (newRole == UserRole.TEACHER && !isTeacherVerified) {
                                showTeacherCodeDialog = true
                            } else {
                                pendingTeacherPortalGate = false
                                profileViewModel.switchPortalRole(newRole)
                            }
                        },
                        onSignOut = onSignOut
                    )

                    if (showTeacherCodeDialog) {
                        TeacherSecurityCodeDialog(
                            onDismiss = { showTeacherCodeDialog = false },
                            onCodeVerified = {
                                isTeacherVerified = true
                                pendingTeacherPortalGate = false
                                showTeacherCodeDialog = false
                                profileViewModel.switchPortalRole(UserRole.TEACHER)
                            }
                        )
                    }

                    if (showOwnerCodeDialog) {
                        OwnerSecurityCodeDialog(
                            onVerifyWithBackend = verifyOwnerWithBackend,
                            onDismiss = { showOwnerCodeDialog = false },
                            onCodeVerified = {
                                isOwnerVerified = true
                                showOwnerCodeDialog = false
                                isOwnerDashboardOpen = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleWorkspaceContainer(
    profile: UserProfile,
    activeRole: UserRole,
    pendingJoinCode: String?,
    onConsumeJoinCode: () -> Unit,
    openNoticesTab: Boolean,
    onConsumedOpenNoticesTab: () -> Unit,
    onOpenOwnerDashboard: () -> Unit,
    onSwitchPortalRole: (UserRole) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var activeSessionId by remember(profile.userId) { mutableStateOf<String?>(null) }
    var unreadNoticesCount by remember(profile.userId) { mutableIntStateOf(0) }
    var hasNotificationPermission by remember {
        mutableStateOf(NoticeNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || NoticeNotificationHelper.hasNotificationPermission(context)
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = NoticeNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(profile.userId) {
        NoticeNotificationHelper.ensureChannel(context)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NoticeNotificationHelper.hasNotificationPermission(context) &&
            !NoticeNotificationHelper.hasAutoPromptedPermission(context)
        ) {
            NoticeNotificationHelper.markAutoPromptedPermission(context)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestNotificationsOrOpenSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activity = context as? android.app.Activity
            val shouldShowRationale = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            if (!NoticeNotificationHelper.hasAutoPromptedPermission(context) || shouldShowRationale) {
                NoticeNotificationHelper.markAutoPromptedPermission(context)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                NoticeNotificationHelper.openAppNotificationSettings(context)
            }
        }
    }

    val dashboardViewModel: DashboardViewModel = viewModel(
        key = "dash_${profile.userId}_${activeRole.name}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                DashboardViewModel(
                    repository = VidyoxaRepository(db),
                    currentUserId = profile.userId,
                    activeRole = activeRole
                )
            }
        }
    )

    // Keep public announcements subscribed across tabs & portals so new notices notify Teacher and Student devices immediately
    val announcementsState by dashboardViewModel.announcementsState.collectAsStateWithLifecycle()
    LaunchedEffect(announcementsState) {
        val success = announcementsState as? UiState.Success ?: return@LaunchedEffect
        val newlyArrived = NoticeNotificationHelper.processAnnouncementsSnapshot(context, success.data)
        if (newlyArrived.isNotEmpty()) {
            unreadNoticesCount += newlyArrived.size
        }
    }

    LaunchedEffect(openNoticesTab) {
        if (openNoticesTab) {
            activeSessionId = null
        }
    }

    // Auto-join class if app was opened via a VIDYOXA WhatsApp join link
    LaunchedEffect(pendingJoinCode, profile.userId) {
        val code = pendingJoinCode
        if (!code.isNullOrBlank()) {
            dashboardViewModel.joinSessionByLink(code)
            onConsumeJoinCode()
        }
    }

    val sessionId = activeSessionId
    if (sessionId != null) {
        val workspaceViewModel: SessionWorkspaceViewModel = viewModel(
            key = "ws_${profile.userId}_$sessionId",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    SessionWorkspaceViewModel(
                        repository = VidyoxaRepository(db),
                        aiRepository = AiStudyRepository(),
                        sessionId = sessionId
                    )
                }
            }
        )
        SessionWorkspaceScreen(
            viewModel = workspaceViewModel,
            currentUser = profile,
            effectiveRole = activeRole,
            onBack = { activeSessionId = null }
        )
    } else {
        when (activeRole) {
            UserRole.TEACHER -> TeacherPanelScreen(
                viewModel = dashboardViewModel,
                currentUser = profile,
                openNoticesTab = openNoticesTab,
                onConsumedOpenNoticesTab = onConsumedOpenNoticesTab,
                unreadNoticesCount = unreadNoticesCount,
                onClearUnreadNotices = { unreadNoticesCount = 0 },
                hasNotificationPermission = hasNotificationPermission,
                onRequestNotificationPermission = requestNotificationsOrOpenSettings,
                onOpenOwnerDashboard = onOpenOwnerDashboard,
                onSwitchPortalRole = onSwitchPortalRole,
                onOpenWorkspace = { activeSessionId = it },
                onSignOut = onSignOut
            )
            UserRole.STUDENT -> StudentPanelScreen(
                viewModel = dashboardViewModel,
                currentUser = profile,
                openNoticesTab = openNoticesTab,
                onConsumedOpenNoticesTab = onConsumedOpenNoticesTab,
                unreadNoticesCount = unreadNoticesCount,
                onClearUnreadNotices = { unreadNoticesCount = 0 },
                hasNotificationPermission = hasNotificationPermission,
                onRequestNotificationPermission = requestNotificationsOrOpenSettings,
                onOpenOwnerDashboard = onOpenOwnerDashboard,
                onSwitchPortalRole = onSwitchPortalRole,
                onOpenWorkspace = { activeSessionId = it },
                onSignOut = onSignOut
            )
        }
    }
}
