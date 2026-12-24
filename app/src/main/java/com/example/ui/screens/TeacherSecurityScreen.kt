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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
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
import com.example.ui.theme.VidyoxaBorder
import com.example.ui.theme.VidyoxaCanvas
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaIndigoBorder
import com.example.ui.theme.VidyoxaIndigoSoft
import com.example.ui.theme.VidyoxaRose
import com.example.ui.theme.VidyoxaRoseBorder
import com.example.ui.theme.VidyoxaRoseSoft
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900

object TeacherSecurityGate {
    private const val TEACHER_ACCESS_PIN = "11114"

    fun isValidCode(input: String): Boolean = input.trim() == TEACHER_ACCESS_PIN
}

@Composable
fun TeacherSecurityCodeScreen(
    userName: String,
    userEmail: String,
    isBusy: Boolean,
    onCodeVerified: () -> Unit,
    onContinueAsStudent: () -> Unit,
    onSignOut: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var codeVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val submitCode = {
        if (TeacherSecurityGate.isValidCode(codeInput)) {
            errorText = null
            onCodeVerified()
        } else {
            errorText = "Incorrect security code. Only teachers with the valid access code can enter."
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
                        .background(VidyoxaIndigoSoft)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = VidyoxaIndigo,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Teacher Security Verification",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Signed in as ${userName.ifBlank { userEmail }}. Enter your Teacher Security Code to unlock the Teacher Portal.",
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
                    label = { Text("Teacher Security Code") },
                    placeholder = { Text("Enter teacher access code") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = VidyoxaIndigo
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
                        .testTag("teacher_security_code_input")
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
                    enabled = !isBusy && codeInput.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("verify_teacher_code_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Verifying...")
                    } else {
                        Text("Verify & Open Teacher Portal", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onContinueAsStudent,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaIndigoSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("switch_to_student_from_gate_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = VidyoxaIndigo,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Enter Student Portal Instead (No Code)",
                        color = VidyoxaIndigo,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("teacher_gate_sign_out_button")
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
fun TeacherSecurityCodeDialog(
    onDismiss: () -> Unit,
    onCodeVerified: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var codeVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val submitCode = {
        if (TeacherSecurityGate.isValidCode(codeInput)) {
            errorText = null
            onCodeVerified()
        } else {
            errorText = "Incorrect security code. Only teachers can access the Teacher Portal."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = VidyoxaIndigo
            )
        },
        title = { Text("Teacher Security Code") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the teacher security code to switch to the Teacher Portal.",
                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { value ->
                        codeInput = value.filter { it.isDigit() || it.isLetter() }.take(12)
                        if (errorText != null) errorText = null
                    },
                    label = { Text("Security Code") },
                    placeholder = { Text("Enter teacher code") },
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
                        .testTag("dialog_teacher_code_input")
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
                enabled = codeInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                modifier = Modifier.testTag("confirm_dialog_teacher_code_button")
            ) {
                Text("Verify & Switch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
