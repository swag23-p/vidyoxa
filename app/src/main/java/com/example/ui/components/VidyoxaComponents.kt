package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Announcement
import com.example.data.model.ClassSession
import com.example.data.model.NoteClass
import com.example.data.model.NoteStream
import com.example.data.model.SessionStatus
import com.example.data.model.StudyNote
import com.example.data.model.UserRole
import com.example.util.NoteAttachmentHelper
import java.io.File
import com.example.ui.theme.VidyoxaAmber
import com.example.ui.theme.VidyoxaAmberBorder
import com.example.ui.theme.VidyoxaAmberSoft
import com.example.ui.theme.VidyoxaBorder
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
import com.example.util.ExternalLinks

/**
 * Custom VIDYOXA brand mark: open book + spark icon drawn cleanly on Canvas.
 */
@Composable
fun VidyoxaBookSparkMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    primaryColor: Color = VidyoxaIndigo,
    sparkColor: Color = VidyoxaAmber
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        val leftBook = Path().apply {
            moveTo(w * 0.14f, h * 0.34f)
            quadraticTo(w * 0.32f, h * 0.28f, w * 0.50f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.84f)
            quadraticTo(w * 0.32f, h * 0.74f, w * 0.14f, h * 0.78f)
            close()
        }
        val rightBook = Path().apply {
            moveTo(w * 0.86f, h * 0.34f)
            quadraticTo(w * 0.68f, h * 0.28f, w * 0.50f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.84f)
            quadraticTo(w * 0.68f, h * 0.74f, w * 0.86f, h * 0.78f)
            close()
        }

        drawPath(
            path = leftBook,
            color = primaryColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = rightBook,
            color = primaryColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val cx = w * 0.50f
        val cy = h * 0.20f
        val rOuter = w * 0.14f
        val rInner = w * 0.045f
        val sparkPath = Path().apply {
            moveTo(cx, cy - rOuter)
            lineTo(cx + rInner, cy - rInner)
            lineTo(cx + rOuter, cy)
            lineTo(cx + rInner, cy + rInner)
            lineTo(cx, cy + rOuter)
            lineTo(cx - rInner, cy + rInner)
            lineTo(cx - rOuter, cy)
            lineTo(cx - rInner, cy - rInner)
            close()
        }
        drawPath(path = sparkPath, color = sparkColor)
        drawCircle(color = primaryColor, radius = strokeWidth * 0.4f, center = Offset(cx, cy))
    }
}

@Composable
fun VidyoxaTopBar(
    userName: String,
    activeRole: UserRole,
    isOwnerDashboardActive: Boolean = false,
    onOpenOwnerDashboard: (() -> Unit)? = null,
    onSwitchPortalRole: (UserRole) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var roleMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VidyoxaSurface
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(VidyoxaIndigoSoft)
                            .border(1.dp, VidyoxaIndigoBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        VidyoxaBookSparkMark(size = 24.dp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "VIDYOXA",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = VidyoxaSlate900
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userName.ifBlank { "Educational Hub" },
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val roleLabel = when {
                        isOwnerDashboardActive -> "Owner"
                        activeRole == UserRole.TEACHER -> "Teacher"
                        else -> "Student"
                    }
                    val pillColor = if (isOwnerDashboardActive) VidyoxaAmberSoft else VidyoxaIndigoSoft
                    val pillBorder = if (isOwnerDashboardActive) VidyoxaAmberBorder else VidyoxaIndigoBorder
                    val pillText = if (isOwnerDashboardActive) VidyoxaAmber else VidyoxaIndigo

                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = pillColor,
                            border = BorderStroke(1.dp, pillBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { roleMenuExpanded = true }
                                .testTag("portal_role_switcher")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = pillText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Switch portal",
                                    tint = pillText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = roleMenuExpanded,
                            onDismissRequest = { roleMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Teacher Portal") },
                                onClick = {
                                    roleMenuExpanded = false
                                    onSwitchPortalRole(UserRole.TEACHER)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Student Portal") },
                                onClick = {
                                    roleMenuExpanded = false
                                    onSwitchPortalRole(UserRole.STUDENT)
                                }
                            )
                            if (onOpenOwnerDashboard != null) {
                                DropdownMenuItem(
                                    text = { Text("Owner Dashboard") },
                                    onClick = {
                                        roleMenuExpanded = false
                                        onOpenOwnerDashboard()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(2.dp))
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = VidyoxaSlate600
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = VidyoxaBorder)
        }
    }
}

@Composable
fun VidyoxaFooter(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(thickness = 1.dp, color = VidyoxaBorder)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "VIDYOXA • Owned by Sagnik",
            style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate400)
        )
    }
}

@Composable
fun VidyoxaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = VidyoxaSurface,
    borderColor: Color = VidyoxaBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    showDot: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun SessionStatusPill(status: SessionStatus) {
    when (status) {
        SessionStatus.LIVE -> StatusPill(
            text = "Live Meet",
            containerColor = VidyoxaEmeraldSoft,
            contentColor = VidyoxaEmerald,
            borderColor = VidyoxaEmeraldBorder,
            showDot = true
        )
        SessionStatus.UPCOMING -> StatusPill(
            text = "Upcoming",
            containerColor = VidyoxaIndigoSoft,
            contentColor = VidyoxaIndigo,
            borderColor = VidyoxaIndigoBorder
        )
        SessionStatus.COMPLETED -> StatusPill(
            text = "Completed",
            containerColor = VidyoxaSurfaceAlt,
            contentColor = VidyoxaSlate600,
            borderColor = VidyoxaBorder
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    VidyoxaCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = VidyoxaSlate600,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = VidyoxaSlate900,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String = "empty_action_button"
) {
    VidyoxaCard(contentPadding = PaddingValues(24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VidyoxaSurfaceAlt)
                    .border(1.dp, VidyoxaBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = VidyoxaSlate600,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(actionTestTag)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ClassSessionCard(
    session: ClassSession,
    showInstructorControls: Boolean,
    onJoinMeet: () -> Unit,
    onOpenWorkspace: () -> Unit,
    onSendWhatsApp: (() -> Unit)? = null,
    onCopyJoinLink: (() -> Unit)? = null,
    onChangeStatus: ((SessionStatus) -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    VidyoxaCard(
        borderColor = if (session.parsedStatus == SessionStatus.LIVE) VidyoxaEmeraldBorder else VidyoxaBorder,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, VidyoxaIndigoBorder)
                ) {
                    Text(
                        text = session.subject,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = VidyoxaIndigo,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (showInstructorControls) {
                    val joinedCount = (session.memberUids.size - 1).coerceAtLeast(0)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$joinedCount joined",
                        style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            SessionStatusPill(session.parsedStatus)
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = session.topic,
            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
        )
        if (session.agenda.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = session.agenda,
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = VidyoxaSlate400,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${ExternalLinks.formatEpochDateTime(session.scheduledAtEpochMs)} • ${session.durationMinutes}m",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate600)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = VidyoxaSlate400,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = session.teacherName,
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate600),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (showInstructorControls && session.meetLink.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VidyoxaIndigoSoft,
                border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onJoinMeet)
                    .testTag("card_meet_link_${session.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoCall,
                            contentDescription = null,
                            tint = VidyoxaIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Meet Link: ${session.meetLink}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = VidyoxaIndigo,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = VidyoxaIndigo,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        if (showInstructorControls && session.joinCode.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = VidyoxaIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = ExternalLinks.buildJoinLink(session.joinCode),
                            style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate900),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (onCopyJoinLink != null) {
                        IconButton(
                            onClick = onCopyJoinLink,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("copy_join_link_${session.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy join link",
                                tint = VidyoxaIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onJoinMeet,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (session.parsedStatus == SessionStatus.LIVE) VidyoxaEmerald else VidyoxaIndigo
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("join_meet_${session.id}")
            ) {
                Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Join Meet", maxLines = 1)
            }

            OutlinedButton(
                onClick = onOpenWorkspace,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("workspace_${session.id}")
            ) {
                Icon(
                    Icons.Default.Forum,
                    contentDescription = null,
                    tint = VidyoxaSlate900,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Workspace", color = VidyoxaSlate900, maxLines = 1)
            }
        }

        if (showInstructorControls && (onSendWhatsApp != null || onChangeStatus != null)) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onSendWhatsApp != null) {
                    OutlinedButton(
                        onClick = onSendWhatsApp,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("whatsapp_share_${session.id}")
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            tint = VidyoxaWhatsApp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Send Link on WhatsApp",
                            color = VidyoxaWhatsApp,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                if (onChangeStatus != null && session.parsedStatus != SessionStatus.COMPLETED) {
                    val nextStatus = if (session.parsedStatus == SessionStatus.UPCOMING) {
                        SessionStatus.LIVE
                    } else {
                        SessionStatus.COMPLETED
                    }
                    val label = if (nextStatus == SessionStatus.LIVE) "Start Live Meet" else "End Meet"
                    OutlinedButton(
                        onClick = { onChangeStatus(nextStatus) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, VidyoxaBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_toggle_${session.id}")
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = VidyoxaIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(label, color = VidyoxaIndigo, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (showInstructorControls && onDelete != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaRoseBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("delete_session_${session.id}")
            ) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete class Meet",
                    tint = VidyoxaRose,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Delete Class Meet",
                    color = VidyoxaRose,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun NoticeAlertStatusCard(
    hasNotificationPermission: Boolean,
    onEnableNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (hasNotificationPermission) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VidyoxaEmeraldSoft,
            border = BorderStroke(1.dp, VidyoxaEmeraldBorder),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = VidyoxaEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Device notifications active — new notices alert Teacher & Student devices automatically.",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaEmerald),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        VidyoxaCard(
            modifier = modifier,
            containerColor = VidyoxaAmberSoft,
            borderColor = VidyoxaAmberBorder,
            contentPadding = PaddingValues(12.dp)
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
                    Icon(
                        imageVector = Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = VidyoxaAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Enable Notice Alerts",
                            style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                        )
                        Text(
                            text = "Allow notifications to get alerts whenever a notice is published.",
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onEnableNotifications,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("enable_notice_notifications_button")
                ) {
                    Text("Allow", maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AnnouncementCard(
    announcement: Announcement,
    onShareWhatsApp: () -> Unit,
    onShareNotice: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    VidyoxaCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = VidyoxaIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, VidyoxaIndigoBorder)
                ) {
                    Text(
                        text = "VIDYOXA Notice",
                        style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaIndigo),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = announcement.authorName,
                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = announcement.title,
            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = announcement.body,
            style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate600)
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onShareWhatsApp,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = null,
                    tint = VidyoxaWhatsApp,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "WhatsApp",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaWhatsApp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onShareNotice != null) {
                OutlinedButton(
                    onClick = onShareNotice,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaIndigoSoft),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_announcement_${announcement.id}")
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Share notice",
                        tint = VidyoxaIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaIndigo),
                        maxLines = 1
                    )
                }
            }
            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, VidyoxaRoseBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_announcement_${announcement.id}")
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete notice",
                        tint = VidyoxaRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaRose),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun NoteStreamSwitcher(
    selectedStream: NoteStream,
    scienceCount: Int,
    artsCount: Int,
    onSelectStream: (NoteStream) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val scienceSelected = selectedStream == NoteStream.SCIENCE
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (scienceSelected) VidyoxaIndigoSoft else VidyoxaSurface,
            border = BorderStroke(
                width = if (scienceSelected) 1.5.dp else 1.dp,
                color = if (scienceSelected) VidyoxaIndigo else VidyoxaBorder
            ),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectStream(NoteStream.SCIENCE) }
                .testTag("notes_part_science")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = if (scienceSelected) VidyoxaIndigo else VidyoxaSlate600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Science",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (scienceSelected) VidyoxaIndigo else VidyoxaSlate900,
                            fontWeight = if (scienceSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (scienceSelected) VidyoxaIndigo else VidyoxaSurfaceAlt
                ) {
                    Text(
                        text = scienceCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (scienceSelected) VidyoxaSurface else VidyoxaSlate600,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        val artsSelected = selectedStream == NoteStream.ARTS
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (artsSelected) VidyoxaAmberSoft else VidyoxaSurface,
            border = BorderStroke(
                width = if (artsSelected) 1.5.dp else 1.dp,
                color = if (artsSelected) VidyoxaAmber else VidyoxaBorder
            ),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectStream(NoteStream.ARTS) }
                .testTag("notes_part_arts")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = if (artsSelected) VidyoxaAmber else VidyoxaSlate600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Arts",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (artsSelected) VidyoxaAmber else VidyoxaSlate900,
                            fontWeight = if (artsSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (artsSelected) VidyoxaAmber else VidyoxaSurfaceAlt
                ) {
                    Text(
                        text = artsCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (artsSelected) VidyoxaSurface else VidyoxaSlate600,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

const val NOTE_CLASS_FILTER_ALL = "ALL"
const val NOTE_CLASS_FILTER_GENERAL = "GENERAL"

fun filterNotesByClassKey(notes: List<StudyNote>, classFilterKey: String): List<StudyNote> {
    return when (classFilterKey) {
        NOTE_CLASS_FILTER_ALL -> notes
        NOTE_CLASS_FILTER_GENERAL -> notes.filter { it.parsedClassLevel == null }
        else -> {
            val target = NoteClass.fromRaw(classFilterKey)
            if (target == null) notes else notes.filter { it.parsedClassLevel == target }
        }
    }
}

@Composable
fun NoteClassFilterBar(
    selectedClassKey: String,
    allNotesInStream: List<StudyNote>,
    onSelectClassKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val countsByClass = remember(allNotesInStream) {
        NoteClass.entries.associateWith { noteClass ->
            allNotesInStream.count { it.parsedClassLevel == noteClass }
        }
    }
    val generalCount = remember(allNotesInStream) {
        allNotesInStream.count { it.parsedClassLevel == null }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = VidyoxaIndigo,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Class (5 to 12)",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = VidyoxaSlate900,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val allSelected = selectedClassKey == NOTE_CLASS_FILTER_ALL
            FilterChip(
                selected = allSelected,
                onClick = { onSelectClassKey(NOTE_CLASS_FILTER_ALL) },
                label = {
                    Text(
                        text = if (allNotesInStream.isNotEmpty()) "All (${allNotesInStream.size})" else "All",
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VidyoxaIndigoSoft,
                    selectedLabelColor = VidyoxaIndigo
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = allSelected,
                    borderColor = VidyoxaBorder,
                    selectedBorderColor = VidyoxaIndigo
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("notes_class_all")
            )
            NoteClass.entries.forEach { noteClass ->
                val isSelected = selectedClassKey == noteClass.name
                val count = countsByClass[noteClass] ?: 0
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectClassKey(noteClass.name) },
                    label = {
                        Text(
                            text = if (count > 0) "${noteClass.label} ($count)" else noteClass.label,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VidyoxaIndigoSoft,
                        selectedLabelColor = VidyoxaIndigo
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = VidyoxaBorder,
                        selectedBorderColor = VidyoxaIndigo
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("notes_class_${noteClass.number}")
                )
            }
            if (generalCount > 0) {
                val generalSelected = selectedClassKey == NOTE_CLASS_FILTER_GENERAL
                FilterChip(
                    selected = generalSelected,
                    onClick = { onSelectClassKey(NOTE_CLASS_FILTER_GENERAL) },
                    label = { Text("General ($generalCount)", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VidyoxaEmeraldSoft,
                        selectedLabelColor = VidyoxaEmerald
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = generalSelected,
                        borderColor = VidyoxaBorder,
                        selectedBorderColor = VidyoxaEmerald
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("notes_class_general")
                )
            }
        }
    }
}

@Composable
fun StudyNoteCard(
    note: StudyNote,
    onOpenResource: (() -> Unit)? = null,
    onPreviewImage: (() -> Unit)? = null,
    onCopyImage: (() -> Unit)? = null,
    onOpenPdf: (() -> Unit)? = null,
    onShareWhatsApp: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val decodedImage = remember(note.imageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(note.imageBase64)?.asImageBitmap()
    }
    val stream = note.parsedStream
    val isArts = stream == NoteStream.ARTS
    val noteClass = note.parsedClassLevel

    VidyoxaCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isArts) Icons.Default.AutoStories else Icons.Default.Science,
                    contentDescription = null,
                    tint = if (isArts) VidyoxaAmber else VidyoxaIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isArts) VidyoxaAmberSoft else VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, if (isArts) VidyoxaAmberBorder else VidyoxaIndigoBorder)
                ) {
                    Text(
                        text = stream.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isArts) VidyoxaAmber else VidyoxaIndigo,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (noteClass != null) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VidyoxaEmeraldSoft,
                        border = BorderStroke(1.dp, VidyoxaEmeraldBorder)
                    ) {
                        Text(
                            text = noteClass.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = VidyoxaEmerald,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "By ${note.authorName}",
                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder)
            ) {
                Text(
                    text = note.subject,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = VidyoxaSlate900,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (noteClass == null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VidyoxaSurfaceAlt,
                    border = BorderStroke(1.dp, VidyoxaBorder)
                ) {
                    Text(
                        text = "General",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = VidyoxaSlate600,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
        )

        if (note.content.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium.copy(color = VidyoxaSlate900),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (decodedImage != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = onPreviewImage != null) { onPreviewImage?.invoke() }
                    .testTag("note_image_${note.id}")
            ) {
                Image(
                    bitmap = decodedImage,
                    contentDescription = "Note image for ${note.title}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 240.dp)
                        .padding(4.dp)
                )
            }
            if (onCopyImage != null || onPreviewImage != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onPreviewImage != null) {
                        OutlinedButton(
                            onClick = onPreviewImage,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, VidyoxaBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Text("View Full Image", color = VidyoxaSlate900, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (onCopyImage != null) {
                        OutlinedButton(
                            onClick = onCopyImage,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaIndigoSoft),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("copy_note_image_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = VidyoxaIndigo,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Copy Image", color = VidyoxaIndigo, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (note.pdfFileName.isNotBlank() && note.pdfChunkCount > 0L && onOpenPdf != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VidyoxaRoseSoft,
                border = BorderStroke(1.dp, VidyoxaRoseBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "PDF attachment",
                            tint = VidyoxaRose,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.pdfFileName,
                                style = MaterialTheme.typography.labelLarge.copy(color = VidyoxaSlate900),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "PDF • ${NoteAttachmentHelper.formatFileSize(note.pdfSizeBytes)}",
                                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onOpenPdf,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaRose),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_note_pdf_${note.id}")
                    ) {
                        Text("Open PDF", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (note.resourceUrl.isNotBlank() && onOpenResource != null) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenResource,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaIndigoSoft),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("open_note_resource_${note.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = VidyoxaIndigo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Open Attached Note Link",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaIndigo)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onShareWhatsApp,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = null,
                    tint = VidyoxaWhatsApp,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (onDelete != null) "WhatsApp" else "Share on WhatsApp",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaWhatsApp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, VidyoxaRoseBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_note_${note.id}")
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete note",
                        tint = VidyoxaRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaRose),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ImagePreviewDialog(
    title: String,
    imageBase64: String,
    onCopyImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val imageBitmap = remember(imageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(imageBase64)?.asImageBitmap()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 420.dp)
                )
            } else {
                Text("Unable to load image preview.", color = VidyoxaRose)
            }
        },
        confirmButton = {
            Button(
                onClick = onCopyImage,
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Image")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PdfViewerDialog(
    title: String,
    pdfFile: File,
    onOpenExternal: () -> Unit,
    onSharePdf: () -> Unit,
    onDismiss: () -> Unit
) {
    var pageCount by remember(pdfFile) { mutableIntStateOf(0) }
    var currentPageIndex by remember(pdfFile) { mutableIntStateOf(0) }
    var renderedBitmap by remember(pdfFile) { mutableStateOf<Bitmap?>(null) }
    var renderError by remember(pdfFile) { mutableStateOf<String?>(null) }

    var descriptorState by remember(pdfFile) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var rendererState by remember(pdfFile) { mutableStateOf<PdfRenderer?>(null) }

    DisposableEffect(pdfFile) {
        var fd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(fd)
            descriptorState = fd
            rendererState = renderer
            pageCount = renderer.pageCount
            currentPageIndex = 0
            renderError = if (renderer.pageCount == 0) "This PDF has no pages." else null
        } catch (e: Exception) {
            renderError = e.localizedMessage ?: "Unable to render PDF."
        }
        onDispose {
            renderedBitmap?.recycle()
            renderedBitmap = null
            runCatching { renderer?.close() }
            runCatching { fd?.close() }
            rendererState = null
            descriptorState = null
        }
    }

    LaunchedEffect(rendererState, currentPageIndex) {
        val renderer = rendererState ?: return@LaunchedEffect
        if (currentPageIndex in 0 until renderer.pageCount) {
            runCatching {
                renderer.openPage(currentPageIndex).use { page ->
                    val maxWidth = 1080
                    val scale = maxWidth.toFloat() / page.width.coerceAtLeast(1)
                    val bmpWidth = (page.width * scale).toInt().coerceIn(240, 1440)
                    val bmpHeight = (page.height * scale).toInt().coerceIn(240, 2048)
                    val bitmap = Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)
                    val canvas = AndroidCanvas(bitmap)
                    canvas.drawColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    renderedBitmap?.recycle()
                    renderedBitmap = bitmap
                }
            }.onFailure {
                renderError = it.localizedMessage ?: "Failed to render PDF page."
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VidyoxaSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pageCount > 0) {
                            Text(
                                text = "Page ${currentPageIndex + 1} of $pageCount",
                                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close PDF viewer", tint = VidyoxaSlate600)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VidyoxaSurfaceAlt,
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 430.dp)
                ) {
                    val bmp = renderedBitmap
                    if (renderError != null) {
                        Box(Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                            Text(renderError ?: "", color = VidyoxaRose)
                        }
                    } else if (bmp != null) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "PDF Page ${currentPageIndex + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Box(Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Loading PDF...", color = VidyoxaSlate600)
                        }
                    }
                }

                if (pageCount > 1) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                            enabled = currentPageIndex > 0,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Prev")
                        }
                        Text(
                            text = "${currentPageIndex + 1} / $pageCount",
                            style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate900)
                        )
                        OutlinedButton(
                            onClick = { if (currentPageIndex < pageCount - 1) currentPageIndex++ },
                            enabled = currentPageIndex < pageCount - 1,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Next")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenExternal,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open App")
                    }
                    Button(
                        onClick = onSharePdf,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share PDF")
                    }
                }
            }
        }
    }
}
