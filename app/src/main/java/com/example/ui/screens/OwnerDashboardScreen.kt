package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
import com.example.ui.components.VidyoxaTopBar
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
import com.example.ui.viewmodel.OwnerDashboardViewModel
import com.example.util.ExternalLinks

private enum class OwnerRoleFilter(val label: String) {
    ALL("All"),
    TEACHER("Teachers"),
    STUDENT("Students")
}

@Composable
fun OwnerDashboardScreen(
    viewModel: OwnerDashboardViewModel,
    currentUserUid: String,
    currentUserName: String,
    hasUserProfile: Boolean,
    onSwitchPortalRole: (UserRole) -> Unit,
    onExitOwnerDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    if (hasUserProfile) {
        BackHandler { onExitOwnerDashboard() }
    }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var roleFilter by remember { mutableStateOf(OwnerRoleFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingDeleteUser by remember { mutableStateOf<UserProfile?>(null) }

    val loadedUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val teacherCount = loadedUsers.count { it.parsedRole == UserRole.TEACHER }
    val studentCount = loadedUsers.count { it.parsedRole == UserRole.STUDENT }
    val totalCount = loadedUsers.size

    Scaffold(
        containerColor = VidyoxaCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            VidyoxaTopBar(
                userName = currentUserName.ifBlank { "Owner" },
                activeRole = UserRole.TEACHER,
                isOwnerDashboardActive = true,
                onOpenOwnerDashboard = {},
                onSwitchPortalRole = onSwitchPortalRole,
                onSignOut = onSignOut
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VidyoxaCard(
                    containerColor = VidyoxaSurface,
                    borderColor = VidyoxaAmberBorder,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VidyoxaAmberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = VidyoxaAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Owner Dashboard",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = VidyoxaSlate900,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "View how many Teachers & Students appear and remove accounts",
                                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                                )
                            }
                        }
                    }

                    if (totalCount > 0) {
                        Spacer(Modifier.height(14.dp))
                        val teacherFraction = (teacherCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(VidyoxaEmeraldSoft)
                        ) {
                            if (teacherFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(teacherFraction)
                                        .background(VidyoxaIndigo)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Teachers: $teacherCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = VidyoxaIndigo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "Students: $studentCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = VidyoxaEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Total Users",
                        count = totalCount,
                        icon = Icons.Default.Groups,
                        accentColor = VidyoxaAmber,
                        accentBg = VidyoxaAmberSoft,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("owner_metric_total")
                    )
                    MetricCard(
                        title = "Teachers",
                        count = teacherCount,
                        icon = Icons.Default.CoPresent,
                        accentColor = VidyoxaIndigo,
                        accentBg = VidyoxaIndigoSoft,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("owner_metric_teachers")
                    )
                    MetricCard(
                        title = "Students",
                        count = studentCount,
                        icon = Icons.Default.School,
                        accentColor = VidyoxaEmerald,
                        accentBg = VidyoxaEmeraldSoft,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("owner_metric_students")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = roleFilter == OwnerRoleFilter.ALL,
                            onClick = { roleFilter = OwnerRoleFilter.ALL },
                            label = { Text("All ($totalCount)") },
                            modifier = Modifier.testTag("owner_filter_all")
                        )
                        FilterChip(
                            selected = roleFilter == OwnerRoleFilter.TEACHER,
                            onClick = { roleFilter = OwnerRoleFilter.TEACHER },
                            label = { Text("Teachers ($teacherCount)") },
                            modifier = Modifier.testTag("owner_filter_teachers")
                        )
                        FilterChip(
                            selected = roleFilter == OwnerRoleFilter.STUDENT,
                            onClick = { roleFilter = OwnerRoleFilter.STUDENT },
                            label = { Text("Students ($studentCount)") },
                            modifier = Modifier.testTag("owner_filter_students")
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search name, email, or phone...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = VidyoxaSlate400)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_search_input")
                    )
                }
            }

            when (val state = usersState) {
                is UiState.Loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VidyoxaIndigo)
                    }
                }
                is UiState.Error -> item {
                    VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                        Text(state.message, color = VidyoxaRose)
                    }
                }
                is UiState.Success -> {
                    val cleanQuery = searchQuery.trim().lowercase()
                    val filteredUsers = state.data.filter { user ->
                        val matchesRole = when (roleFilter) {
                            OwnerRoleFilter.ALL -> true
                            OwnerRoleFilter.TEACHER -> user.parsedRole == UserRole.TEACHER
                            OwnerRoleFilter.STUDENT -> user.parsedRole == UserRole.STUDENT
                        }
                        val matchesQuery = cleanQuery.isBlank() ||
                            user.displayName.lowercase().contains(cleanQuery) ||
                            user.email.lowercase().contains(cleanQuery) ||
                            user.whatsappPhone.lowercase().contains(cleanQuery)
                        matchesRole && matchesQuery
                    }

                    if (filteredUsers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Groups,
                                title = "No matching Teachers or Students",
                                subtitle = "Registered Teachers and Students who sign in with Google will appear here."
                            )
                        }
                    } else {
                        items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                            OwnerUserDirectoryCard(
                                user = user,
                                isSelf = (user.userId == currentUserUid || user.id == currentUserUid),
                                isBusy = isBusy,
                                onDelete = { pendingDeleteUser = user }
                            )
                        }
                    }
                }
            }

            item { VidyoxaFooter() }
        }
    }

    pendingDeleteUser?.let { target ->
        val roleWord = if (target.parsedRole == UserRole.TEACHER) "Teacher" else "Student"
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            title = { Text("Delete $roleWord?") },
            text = {
                Text(
                    "Remove ${target.displayName.ifBlank { target.email }} ($roleWord) from VIDYOXA? Their profile and portal access will be removed immediately."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUser(target)
                        pendingDeleteUser = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose),
                    modifier = Modifier.testTag("confirm_owner_delete_user_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun OwnerUserDirectoryCard(
    user: UserProfile,
    isSelf: Boolean,
    isBusy: Boolean,
    onDelete: () -> Unit
) {
    val isTeacher = user.parsedRole == UserRole.TEACHER
    val accent = if (isTeacher) VidyoxaIndigo else VidyoxaEmerald
    val accentBg = if (isTeacher) VidyoxaIndigoSoft else VidyoxaEmeraldSoft
    val accentBorder = if (isTeacher) VidyoxaIndigoBorder else VidyoxaEmeraldBorder
    val initial = user.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"

    VidyoxaCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.displayName.ifBlank { "Unnamed User" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = VidyoxaSlate900,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSelf) {
                            StatusPill(
                                text = "You",
                                containerColor = VidyoxaAmberSoft,
                                contentColor = VidyoxaAmber,
                                borderColor = VidyoxaAmberBorder
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = VidyoxaSlate400,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = user.email.ifBlank { "No email" },
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (user.whatsappPhone.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = VidyoxaSlate400,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = user.whatsappPhone,
                                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                                maxLines = 1
                            )
                        }
                    }
                    user.createdAt?.toDate()?.time?.let { epochMs ->
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Joined ${ExternalLinks.formatEpochDate(epochMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate400)
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))
            StatusPill(
                text = if (isTeacher) "Teacher" else "Student",
                containerColor = accentBg,
                contentColor = accent,
                borderColor = accentBorder
            )
        }

        if (!isSelf) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDelete,
                enabled = !isBusy,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaRoseBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("owner_delete_user_${user.userId.ifBlank { user.id }}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete ${user.displayName}",
                    tint = VidyoxaRose,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isTeacher) "Delete Teacher" else "Delete Student",
                    color = VidyoxaRose,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        } else {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Currently signed-in account",
                    style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
