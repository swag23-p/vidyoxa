package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.components.VidyoxaBookSparkMark
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
import com.example.ui.theme.VidyoxaAmber
import com.example.ui.theme.VidyoxaAmberSoft
import com.example.ui.theme.VidyoxaBorder
import com.example.ui.theme.VidyoxaCanvas
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaIndigoSoft
import com.example.ui.theme.VidyoxaRose
import com.example.ui.theme.VidyoxaRoseBorder
import com.example.ui.theme.VidyoxaRoseSoft
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900
import com.example.ui.theme.VidyoxaSurface
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val activityContext = context as? Activity
                ?: run {
                    onAuthError("Unable to launch sign-in from this context.")
                    return@launch
                }
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    initialPortalRole: UserRole = UserRole.STUDENT,
    hasPendingJoinLink: Boolean = false,
    onSelectPortalRole: (UserRole) -> Unit,
    onAuthSuccess: (portalRole: UserRole, explicitlySelected: Boolean, openOwnerDashboard: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedPortal by remember(initialPortalRole) {
        mutableStateOf(initialPortalRole)
    }
    var isOwnerSelected by remember { mutableStateOf(false) }
    var userPickedPortal by remember { mutableStateOf(false) }
    var isAutoChecking by remember { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isAutoChecking = false
                onAuthSuccess(selectedPortal, userPickedPortal, isOwnerSelected)
            },
            onUnauthenticated = {
                isAutoChecking = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidyoxaCanvas)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                VidyoxaBookSparkMark(size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "VIDYOXA",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Live Classes, WhatsApp Join Links & AI Study Hub",
                style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate600),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF010006),
                border = BorderStroke(1.dp, VidyoxaBorder)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vidyoxa_brand_logo),
                    contentDescription = "VIDYOXA Brand Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            VidyoxaCard(contentPadding = PaddingValues(20.dp)) {
                Text(
                    text = "Choose your portal",
                    style = MaterialTheme.typography.titleLarge.copy(color = VidyoxaSlate900)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hasPendingJoinLink) {
                        "Sign in to the Student Portal to join your class automatically."
                    } else {
                        "Anyone can sign in as a Student or Teacher with Google."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalSelectCard(
                        title = "Student Portal",
                        subtitle = "Join class links & study",
                        icon = Icons.Default.School,
                        selected = !isOwnerSelected && selectedPortal == UserRole.STUDENT,
                        onClick = {
                            selectedPortal = UserRole.STUDENT
                            isOwnerSelected = false
                            userPickedPortal = true
                            onSelectPortalRole(UserRole.STUDENT)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_portal_card")
                    )
                    PortalSelectCard(
                        title = "Teacher Portal",
                        subtitle = "Create links & host Meet",
                        icon = Icons.Default.CoPresent,
                        selected = !isOwnerSelected && selectedPortal == UserRole.TEACHER,
                        onClick = {
                            selectedPortal = UserRole.TEACHER
                            isOwnerSelected = false
                            userPickedPortal = true
                            onSelectPortalRole(UserRole.TEACHER)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_portal_card")
                    )
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            isOwnerSelected = true
                            userPickedPortal = true
                        }
                        .testTag("owner_portal_card"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOwnerSelected) VidyoxaAmberSoft else VidyoxaSurface,
                    border = BorderStroke(
                        width = if (isOwnerSelected) 1.5.dp else 1.dp,
                        color = if (isOwnerSelected) VidyoxaAmber else VidyoxaBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isOwnerSelected) VidyoxaAmber else VidyoxaSlate600,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Owner Dashboard",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isOwnerSelected) VidyoxaAmber else VidyoxaSlate900,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "See Teacher & Student counts and delete accounts (Code required)",
                                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600)
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VidyoxaRoseSoft,
                        border = BorderStroke(1.dp, VidyoxaRoseBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaRose),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        errorMessage = null
                        isSigningIn = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                                onAuthSuccess(selectedPortal, true, isOwnerSelected)
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !isSigningIn && !isAutoChecking,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isSigningIn || isAutoChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(if (isAutoChecking) "Checking session..." else "Signing in...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isOwnerSelected -> "Sign in to Owner Dashboard"
                                selectedPortal == UserRole.TEACHER -> "Sign in to Teacher Portal"
                                else -> "Sign in to Student Portal"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            VidyoxaFooter()
        }
    }
}

@Composable
private fun PortalSelectCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) VidyoxaIndigoSoft else VidyoxaSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) VidyoxaIndigo else VidyoxaBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) VidyoxaIndigo else VidyoxaSlate600,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (selected) VidyoxaIndigo else VidyoxaSlate900,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                maxLines = 2
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    firebaseUser: FirebaseUser,
    initialPortalRole: UserRole,
    isBusy: Boolean,
    feedbackMessage: String?,
    onTeacherCodeVerified: () -> Unit = {},
    onComplete: (displayName: String, whatsappPhone: String, role: UserRole) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(firebaseUser.uid) {
        mutableStateOf(firebaseUser.displayName.orEmpty())
    }
    var whatsappPhone by remember { mutableStateOf("") }
    var selectedRole by remember(initialPortalRole) {
        mutableStateOf(initialPortalRole)
    }
    var teacherSecurityCode by remember { mutableStateOf("") }
    var teacherCodeVisible by remember { mutableStateOf(false) }
    var teacherCodeError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidyoxaCanvas)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VidyoxaBookSparkMark(size = 28.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Complete VIDYOXA Setup",
                    style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Signed in as ${firebaseUser.email.orEmpty()}",
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )
            Spacer(Modifier.height(16.dp))

            VidyoxaCard {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = whatsappPhone,
                    onValueChange = { whatsappPhone = it },
                    label = { Text("WhatsApp Number (with country code, optional)") },
                    placeholder = { Text("e.g. 919876543210") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_phone_input")
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Select Portal",
                    style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                )
                Spacer(Modifier.height(8.dp))

                RoleOptionRow(
                    title = "Student Portal",
                    subtitle = "Join classes via teacher WhatsApp link, attend Meet & study with AI",
                    selected = selectedRole == UserRole.STUDENT,
                    onClick = {
                        selectedRole = UserRole.STUDENT
                        teacherCodeError = null
                    }
                )
                Spacer(Modifier.height(8.dp))
                RoleOptionRow(
                    title = "Teacher Portal",
                    subtitle = "Create classes, generate WhatsApp join links, host Meet & run polls",
                    selected = selectedRole == UserRole.TEACHER,
                    onClick = { selectedRole = UserRole.TEACHER }
                )

                if (selectedRole == UserRole.TEACHER) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = teacherSecurityCode,
                        onValueChange = { value ->
                            teacherSecurityCode = value.filter { it.isDigit() || it.isLetter() }.take(12)
                            if (teacherCodeError != null) teacherCodeError = null
                        },
                        label = { Text("Teacher Security Code") },
                        placeholder = { Text("Enter teacher access code") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = VidyoxaIndigo)
                        },
                        trailingIcon = {
                            IconButton(onClick = { teacherCodeVisible = !teacherCodeVisible }) {
                                Icon(
                                    imageVector = if (teacherCodeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (teacherCodeVisible) "Hide code" else "Show code"
                                )
                            }
                        },
                        visualTransformation = if (teacherCodeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        isError = teacherCodeError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_teacher_code_input")
                    )
                    if (teacherCodeError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = teacherCodeError!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaRose)
                        )
                    }
                }

                if (feedbackMessage != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaRose)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        if (selectedRole == UserRole.TEACHER) {
                            if (!TeacherSecurityGate.isValidCode(teacherSecurityCode)) {
                                teacherCodeError = "Incorrect teacher security code. Only teachers can access the Teacher Portal."
                                return@Button
                            }
                            onTeacherCodeVerified()
                        }
                        onComplete(displayName, whatsappPhone, selectedRole)
                    },
                    enabled = !isBusy &&
                        displayName.isNotBlank() &&
                        (selectedRole != UserRole.TEACHER || teacherSecurityCode.isNotBlank()),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("complete_onboarding_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            if (selectedRole == UserRole.TEACHER) "Verify & Enter Teacher Portal"
                            else "Enter Student Portal"
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use another Google account")
                }
            }
            VidyoxaFooter()
        }
    }
}

@Composable
private fun RoleOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) VidyoxaIndigoSoft else VidyoxaSurface,
        border = BorderStroke(1.dp, if (selected) VidyoxaIndigo else VidyoxaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600))
            }
        }
    }
}
