package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.VidyoxaBookSparkMark
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
import com.example.ui.theme.VidyoxaAmber
import com.example.ui.theme.VidyoxaAmberBorder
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
import kotlinx.coroutines.launch

object OwnerSecurityGate {
    private const val OWNER_ACCESS_PIN = "44441"

    fun isValidCode(input: String): Boolean = input.trim() == OWNER_ACCESS_PIN
}

@Composable
fun OwnerSecurityCodeScreen(
    userEmail: String,
    onVerifyWithBackend: suspend (String) -> Result<Unit>,
    onVerified: () -> Unit,
    onBackToPortals: () -> Unit,
    onSignOut: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var codeInput by remember { mutableStateOf("") }
    var codeVisible by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val submitCode = {
        if (!OwnerSecurityGate.isValidCode(codeInput)) {
            errorText = "Incorrect owner access code. Enter the valid owner code to continue."
        } else if (!isVerifying) {
            errorText = null
            isVerifying = true
            scope.launch {
                val res = onVerifyWithBackend(codeInput.trim())
                isVerifying = false
                res.onSuccess {
                    onVerified()
                }.onFailure { err ->
                    errorText = err.localizedMessage ?: "Failed to verify owner access."
                }
            }
        }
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
                VidyoxaBookSparkMark(size = 30.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "VIDYOXA",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(Modifier.height(18.dp))

            VidyoxaCard(contentPadding = PaddingValues(20.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VidyoxaAmberSoft)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = VidyoxaAmber,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Owner Dashboard Access",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Signed in as ${userEmail.ifBlank { "Google Account" }}. Enter the Owner access code to view and manage Teachers and Students.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { value ->
                        codeInput = value.filter { it.isDigit() || it.isLetter() }.take(12)
                        if (errorText != null) errorText = null
                    },
                    label = { Text("Owner Access Code") },
                    placeholder = { Text("Enter owner access code") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = VidyoxaAmber
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { codeVisible = !codeVisible }) {
                            Icon(
                                imageVector = if (codeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (codeVisible) "Hide code" else "Show code"
                            )
                        }
                    },
                    visualTransformation = if (codeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    singleLine = true,
                    isError = errorText != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_access_code_input")
                )

                if (errorText != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VidyoxaRoseSoft,
                        border = BorderStroke(1.dp, VidyoxaRoseBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaRose),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = submitCode,
                    enabled = !isVerifying && codeInput.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("verify_owner_code_button")
                ) {
                    if (isVerifying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Unlocking...")
                    } else {
                        Text("Unlock Owner Dashboard", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackToPortals,
                    enabled = !isVerifying,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VidyoxaAmberBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaIndigoSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("owner_gate_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = VidyoxaIndigo,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Continue to Student / Teacher Portal",
                        color = VidyoxaIndigo,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    enabled = !isVerifying,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("owner_gate_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = VidyoxaSlate600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out", color = VidyoxaSlate600)
                }
            }

            Spacer(Modifier.height(12.dp))
            VidyoxaFooter()
        }
    }
}

@Composable
fun OwnerSecurityCodeDialog(
    onVerifyWithBackend: suspend (String) -> Result<Unit>,
    onDismiss: () -> Unit,
    onCodeVerified: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var codeInput by remember { mutableStateOf("") }
    var codeVisible by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val submitCode = {
        if (!OwnerSecurityGate.isValidCode(codeInput)) {
            errorText = "Incorrect owner access code."
        } else if (!isVerifying) {
            errorText = null
            isVerifying = true
            scope.launch {
                val res = onVerifyWithBackend(codeInput.trim())
                isVerifying = false
                res.onSuccess {
                    onCodeVerified()
                }.onFailure { err ->
                    errorText = err.localizedMessage ?: "Failed to verify owner access."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = VidyoxaAmber
            )
        },
        title = { Text("Owner Access Code") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the owner access code to open the Owner Dashboard and view or remove Teachers & Students.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { value ->
                        codeInput = value.filter { it.isDigit() || it.isLetter() }.take(12)
                        if (errorText != null) errorText = null
                    },
                    label = { Text("Owner Access Code") },
                    placeholder = { Text("Enter owner code") },
                    trailingIcon = {
                        IconButton(onClick = { codeVisible = !codeVisible }) {
                            Icon(
                                imageVector = if (codeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (codeVisible) "Hide code" else "Show code"
                            )
                        }
                    },
                    visualTransformation = if (codeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    singleLine = true,
                    isError = errorText != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_owner_code_input")
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaRose)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = submitCode,
                enabled = !isVerifying && codeInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                modifier = Modifier.testTag("confirm_dialog_owner_code_button")
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Unlock Dashboard")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isVerifying) {
                Text("Cancel")
            }
        }
    )
}
