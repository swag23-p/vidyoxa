package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.VidyoxaBorder
import com.example.ui.theme.VidyoxaEmerald
import com.example.ui.theme.VidyoxaIndigo
import com.example.ui.theme.VidyoxaIndigoBorder
import com.example.ui.theme.VidyoxaIndigoSoft
import com.example.ui.theme.VidyoxaSlate600
import com.example.ui.theme.VidyoxaSlate900
import com.example.ui.theme.VidyoxaSurface
import com.example.util.ExternalLinks
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMeetModal(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSchedule: (
        subject: String,
        topic: String,
        agenda: String,
        meetLink: String,
        scheduledAtEpochMs: Long,
        durationMinutes: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var agenda by remember { mutableStateOf("") }
    var meetLink by remember { mutableStateOf("") }
    var openedMeetForLink by remember { mutableStateOf(false) }
    var autoFilledFromMeet by remember { mutableStateOf(false) }
    var durationMinutes by remember { mutableLongStateOf(60L) }

    // Auto-fill Meet link from clipboard when teacher returns from Meet
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && (openedMeetForLink || meetLink.isBlank())) {
                ExternalLinks.readMeetLinkFromClipboard(context)?.let { detected ->
                    meetLink = detected
                    autoFilledFromMeet = true
                    openedMeetForLink = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val initialCal = remember {
        Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var selectedDateMillis by remember { mutableLongStateOf(initialCal.timeInMillis) }
    var selectedHour by remember { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val combinedEpochMs = remember(selectedDateMillis, selectedHour, selectedMinute) {
        Calendar.getInstance().apply {
            timeInMillis = selectedDateMillis
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VidyoxaSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Create Class & Join Link",
                style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900)
            )
            Text(
                text = "Get a Meet link, create your class, and share the join link directly with students.",
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject (e.g. Physics)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("meet_subject_input")
            )

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Class Topic") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("meet_topic_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = VidyoxaIndigo)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Date", style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600))
                            Text(
                                ExternalLinks.formatEpochDate(combinedEpochMs),
                                style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate900)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, VidyoxaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTimePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = VidyoxaIndigo)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Time", style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600))
                            Text(
                                ExternalLinks.formatEpochTime(combinedEpochMs),
                                style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaSlate900)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Duration",
                style = MaterialTheme.typography.labelLarge.copy(color = VidyoxaSlate900)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30L, 45L, 60L, 90L).forEach { mins ->
                    FilterChip(
                        selected = durationMinutes == mins,
                        onClick = { durationMinutes = mins },
                        label = { Text("${mins}m") }
                    )
                }
            }

            // Direct launcher to open Meet, copy link there, and bring it back
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VidyoxaIndigoSoft,
                border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need a Meet Link?",
                                style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900)
                            )
                            Text(
                                text = "Tap to open Meet, copy the meeting link, and return here to paste and share.",
                                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            openedMeetForLink = true
                            ExternalLinks.openMeetCreator(context)
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, VidyoxaIndigoBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_meet_to_get_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoCall,
                            contentDescription = null,
                            tint = VidyoxaIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Open Meet & Get Link", color = VidyoxaIndigo)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = VidyoxaIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = meetLink,
                onValueChange = {
                    meetLink = it
                    autoFilledFromMeet = false
                },
                label = { Text("Meet Link") },
                placeholder = { Text("https://meet.google.com/abc-defg-hij") },
                singleLine = true,
                trailingIcon = {
                    IconButton(
                        onClick = {
                            ExternalLinks.readMeetLinkFromClipboard(context)?.let { detected ->
                                meetLink = detected
                                autoFilledFromMeet = true
                            }
                        },
                        modifier = Modifier.testTag("paste_meet_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = "Paste Meet Link",
                            tint = VidyoxaIndigo
                        )
                    }
                },
                supportingText = if (autoFilledFromMeet) {
                    {
                        Text(
                            "Meet link pasted from clipboard",
                            color = VidyoxaEmerald
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth().testTag("meet_link_input")
            )

            OutlinedTextField(
                value = agenda,
                onValueChange = { agenda = it },
                label = { Text("Lesson Agenda (optional)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("meet_agenda_input")
            )

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSchedule(subject, topic, agenda, meetLink, combinedEpochMs, durationMinutes)
                    },
                    enabled = !isBusy && subject.isNotBlank() && topic.isNotBlank() && meetLink.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_schedule_meet_button")
                ) {
                    Text("Create & Share")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Start Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}
