package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ExamPaper
import com.example.data.model.ExamSubmission
import com.example.data.model.ExamSubmissionStatus
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VidyoxaCard
import com.example.ui.components.VidyoxaFooter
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
import com.example.util.NoteAttachmentHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TeacherExamsTab(
    examsState: UiState<List<ExamPaper>>,
    onUploadExam: () -> Unit,
    onPreviewQuestionImage: (ExamPaper) -> Unit,
    onViewSubmissions: (ExamPaper) -> Unit,
    onShareWhatsApp: (ExamPaper) -> Unit,
    onDeleteExam: (ExamPaper) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<String?>(null) }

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
                    Text(
                        text = "Exam Tests",
                        style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900)
                    )
                    Text(
                        text = "Upload question paper photos & review student answers",
                        style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onUploadExam,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("upload_exam_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload Paper")
                }
            }
        }

        when (examsState) {
            is UiState.Loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> item {
                VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                    Text(examsState.message, color = VidyoxaRose)
                }
            }
            is UiState.Success -> {
                val exams = examsState.data
                val subjects = exams.map { it.subject }.distinct().sorted()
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
                val filtered = exams.filter { selectedSubject == null || it.subject == selectedSubject }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Assignment,
                            title = "No exam tests uploaded yet",
                            subtitle = "Upload a photo of your question paper so students can solve it and upload their answer sheets.",
                            actionLabel = "Upload Question Paper",
                            onAction = onUploadExam,
                            actionTestTag = "empty_upload_exam_button"
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { exam ->
                        ExamPaperCard(
                            exam = exam,
                            isTeacher = true,
                            mySubmission = null,
                            onPreviewQuestionImage = { onPreviewQuestionImage(exam) },
                            onViewSubmissions = { onViewSubmissions(exam) },
                            onUploadOrEditAnswer = null,
                            onPreviewMyAnswerImage = null,
                            onShareWhatsApp = { onShareWhatsApp(exam) },
                            onDelete = { onDeleteExam(exam) }
                        )
                    }
                }
            }
        }

        item { VidyoxaFooter() }
    }
}

@Composable
fun StudentExamsTab(
    examsState: UiState<List<ExamPaper>>,
    mySubmissions: Map<String, ExamSubmission>,
    onPreviewQuestionImage: (ExamPaper) -> Unit,
    onUploadOrEditAnswer: (ExamPaper, ExamSubmission?) -> Unit,
    onPreviewAnswerImage: (ExamPaper, ExamSubmission) -> Unit,
    onShareWhatsApp: (ExamPaper) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Exam Tests",
                style = MaterialTheme.typography.headlineSmall.copy(color = VidyoxaSlate900)
            )
            Text(
                text = "Open teacher question paper photos & upload your answer sheet",
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )
        }

        when (examsState) {
            is UiState.Loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VidyoxaIndigo)
                }
            }
            is UiState.Error -> item {
                VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                    Text(examsState.message, color = VidyoxaRose)
                }
            }
            is UiState.Success -> {
                val exams = examsState.data
                val subjects = exams.map { it.subject }.distinct().sorted()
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
                val filtered = exams.filter { selectedSubject == null || it.subject == selectedSubject }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Assignment,
                            title = "No exam papers posted yet",
                            subtitle = "Question paper photos uploaded by your teachers will appear here so you can submit your answers."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { exam ->
                        val mySub = mySubmissions[exam.id]
                        ExamPaperCard(
                            exam = exam,
                            isTeacher = false,
                            mySubmission = mySub,
                            onPreviewQuestionImage = { onPreviewQuestionImage(exam) },
                            onViewSubmissions = null,
                            onUploadOrEditAnswer = { onUploadOrEditAnswer(exam, mySub) },
                            onPreviewMyAnswerImage = if (mySub != null && mySub.answerImageBase64.isNotBlank()) {
                                { onPreviewAnswerImage(exam, mySub) }
                            } else null,
                            onShareWhatsApp = { onShareWhatsApp(exam) },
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
private fun ExamPaperCard(
    exam: ExamPaper,
    isTeacher: Boolean,
    mySubmission: ExamSubmission?,
    onPreviewQuestionImage: () -> Unit,
    onViewSubmissions: (() -> Unit)?,
    onUploadOrEditAnswer: (() -> Unit)?,
    onPreviewMyAnswerImage: (() -> Unit)?,
    onShareWhatsApp: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val questionBitmap = remember(exam.questionImageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(exam.questionImageBase64)?.asImageBitmap()
    }

    VidyoxaCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VidyoxaIndigoSoft,
                    border = BorderStroke(1.dp, VidyoxaIndigoBorder)
                ) {
                    Text(
                        text = exam.subject,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = VidyoxaIndigo,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VidyoxaAmberSoft,
                    border = BorderStroke(1.dp, VidyoxaAmberBorder)
                ) {
                    Text(
                        text = "${exam.totalMarks} Marks",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = VidyoxaAmber,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (!isTeacher) {
                when {
                    mySubmission == null -> StatusPill(
                        text = "Pending",
                        containerColor = VidyoxaAmberSoft,
                        contentColor = VidyoxaAmber,
                        borderColor = VidyoxaAmberBorder
                    )
                    mySubmission.parsedStatus == ExamSubmissionStatus.REVIEWED -> StatusPill(
                        text = "Checked • ${mySubmission.marksObtained}/${exam.totalMarks}",
                        containerColor = VidyoxaEmeraldSoft,
                        contentColor = VidyoxaEmerald,
                        borderColor = VidyoxaEmeraldBorder
                    )
                    else -> StatusPill(
                        text = "Submitted",
                        containerColor = VidyoxaIndigoSoft,
                        contentColor = VidyoxaIndigo,
                        borderColor = VidyoxaIndigoBorder
                    )
                }
            } else {
                Text(
                    text = exam.authorName,
                    style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = exam.title,
            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
        )

        val createdEpoch = exam.createdAt?.toDate()?.time
        if (createdEpoch != null || !isTeacher) {
            Spacer(Modifier.height(2.dp))
            val meta = buildString {
                if (!isTeacher && exam.authorName.isNotBlank()) {
                    append("By ${exam.authorName}")
                }
                if (createdEpoch != null) {
                    if (isNotEmpty()) append(" • ")
                    append(ExternalLinks.formatEpochDateTime(createdEpoch))
                }
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate400)
            )
        }

        if (exam.instructions.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = exam.instructions,
                style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
            )
        }

        if (questionBitmap != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VidyoxaSurfaceAlt,
                border = BorderStroke(1.dp, VidyoxaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onPreviewQuestionImage)
                    .testTag("exam_question_image_${exam.id}")
            ) {
                Column {
                    Image(
                        bitmap = questionBitmap,
                        contentDescription = "Question paper photo for ${exam.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VidyoxaSurface)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = null,
                                tint = VidyoxaIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Question Paper Photo — Tap to view full size",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = VidyoxaIndigo,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        if (!isTeacher && mySubmission != null) {
            Spacer(Modifier.height(10.dp))
            val isReviewed = mySubmission.parsedStatus == ExamSubmissionStatus.REVIEWED
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isReviewed) VidyoxaEmeraldSoft else VidyoxaIndigoSoft,
                border = BorderStroke(1.dp, if (isReviewed) VidyoxaEmeraldBorder else VidyoxaIndigoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isReviewed) Icons.Default.FactCheck else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isReviewed) VidyoxaEmerald else VidyoxaIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isReviewed) "Evaluated by ${mySubmission.reviewedByName.ifBlank { "Teacher" }}" else "Your Answer Sheet",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isReviewed) VidyoxaEmerald else VidyoxaIndigo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        if (isReviewed && mySubmission.marksObtained >= 0L) {
                            Text(
                                text = "${mySubmission.marksObtained} / ${exam.totalMarks}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = VidyoxaEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    if (mySubmission.teacherRemarks.isNotBlank()) {
                        Text(
                            text = "Remarks: ${mySubmission.teacherRemarks}",
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate900)
                        )
                    }

                    if (mySubmission.answerText.isNotBlank()) {
                        Text(
                            text = "Note: ${mySubmission.answerText}",
                            style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val myAnswerBitmap = remember(mySubmission.answerImageBase64) {
                        NoteAttachmentHelper.decodeImageBitmap(mySubmission.answerImageBase64)?.asImageBitmap()
                    }
                    if (myAnswerBitmap != null && onPreviewMyAnswerImage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, VidyoxaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onPreviewMyAnswerImage)
                        ) {
                            Column {
                                Image(
                                    bitmap = myAnswerBitmap,
                                    contentDescription = "Your uploaded answer photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                                Text(
                                    text = "Tap to view your uploaded answer photo",
                                    style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaIndigo),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(VidyoxaSurface)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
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
            if (isTeacher && onViewSubmissions != null) {
                Button(
                    onClick = onViewSubmissions,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("view_exam_submissions_${exam.id}")
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("View Answers", maxLines = 1)
                }
            } else if (!isTeacher && onUploadOrEditAnswer != null) {
                val canEditAnswer = mySubmission == null || mySubmission.parsedStatus == ExamSubmissionStatus.SUBMITTED
                if (canEditAnswer) {
                    Button(
                        onClick = onUploadOrEditAnswer,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("upload_exam_answer_${exam.id}")
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (mySubmission == null) "Upload Answer" else "Update Answer",
                            maxLines = 1
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onPreviewQuestionImage,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, VidyoxaEmeraldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaEmeraldSoft),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = null, tint = VidyoxaEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View Question", color = VidyoxaEmerald, maxLines = 1)
                    }
                }
            }

            OutlinedButton(
                onClick = onShareWhatsApp,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, VidyoxaWhatsAppBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaWhatsAppSoft),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Share on WhatsApp",
                    tint = VidyoxaWhatsApp,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "WhatsApp",
                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaWhatsApp),
                    maxLines = 1
                )
            }

            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, VidyoxaRoseBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = VidyoxaRoseSoft),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_exam_${exam.id}")
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete exam",
                        tint = VidyoxaRose,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TeacherUploadExamDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onUpload: (
        subject: String,
        title: String,
        instructions: String,
        totalMarks: Long,
        questionImageBase64: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var subject by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var totalMarksText by remember { mutableStateOf("50") }
    var instructions by remember { mutableStateOf("") }
    var questionImageBase64 by remember { mutableStateOf("") }
    var attachmentNotice by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }

    val decodedPreview = remember(questionImageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(questionImageBase64)?.asImageBitmap()
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingImage = true
                val res = withContext(Dispatchers.IO) {
                    NoteAttachmentHelper.compressImageFromUri(context, uri)
                }
                res.onSuccess { encoded ->
                    questionImageBase64 = encoded
                    attachmentNotice = false to "Question paper photo ready to upload."
                }.onFailure { err ->
                    attachmentNotice = true to (err.localizedMessage ?: "Failed to process photo.")
                }
                isProcessingImage = false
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
                    isProcessingImage = true
                    val res = withContext(Dispatchers.IO) {
                        NoteAttachmentHelper.compressImageFromUri(context, imageUri)
                    }
                    res.onSuccess { encoded ->
                        questionImageBase64 = encoded
                        attachmentNotice = false to "Question paper image pasted!"
                    }.onFailure { err ->
                        attachmentNotice = true to (err.localizedMessage ?: "Could not paste image.")
                    }
                    isProcessingImage = false
                }
            }
            transferableContent.consume { item -> item.uri != null }
        }
    }

    val parsedMarks = totalMarksText.trim().toLongOrNull() ?: 0L
    val canSubmit = !isBusy &&
        !isProcessingImage &&
        subject.isNotBlank() &&
        title.isNotBlank() &&
        parsedMarks in 1L..1000L &&
        questionImageBase64.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Question Paper") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (e.g. Physics, History)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_subject_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Exam / Test Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_title_input")
                )
                OutlinedTextField(
                    value = totalMarksText,
                    onValueChange = { input -> totalMarksText = input.filter { it.isDigit() }.take(4) },
                    label = { Text("Total Marks (1–1000)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_total_marks_input")
                )
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .contentReceiver(receiveContentListener)
                        .testTag("exam_instructions_input")
                )

                Text(
                    text = "Question Paper Photo (Required)",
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
                            .testTag("pick_exam_question_photo_button")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery Photo", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isProcessingImage = true
                                val res = withContext(Dispatchers.IO) {
                                    NoteAttachmentHelper.readImageFromClipboard(context)
                                }
                                res.onSuccess { encoded ->
                                    if (!encoded.isNullOrBlank()) {
                                        questionImageBase64 = encoded
                                        attachmentNotice = false to "Question paper pasted from clipboard!"
                                    } else {
                                        attachmentNotice = true to "No image found on clipboard. Copy an image first."
                                    }
                                }.onFailure { err ->
                                    attachmentNotice = true to (err.localizedMessage ?: "Unable to read clipboard image.")
                                }
                                isProcessingImage = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("paste_exam_question_photo_button")
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Paste Img", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (isProcessingImage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VidyoxaIndigo)
                        Text("Processing question paper photo...", style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600))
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

                if (decodedPreview != null) {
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
                                Text("Question Paper Preview", style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaIndigo))
                                IconButton(
                                    onClick = { questionImageBase64 = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove question photo", tint = VidyoxaSlate600, modifier = Modifier.size(16.dp))
                                }
                            }
                            Image(
                                bitmap = decodedPreview,
                                contentDescription = "Question paper preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpload(subject, title, instructions, parsedMarks, questionImageBase64)
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                modifier = Modifier.testTag("confirm_upload_exam_button")
            ) {
                Text("Publish Exam")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentSubmitAnswerDialog(
    exam: ExamPaper,
    existingSubmission: ExamSubmission?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (answerText: String, answerImageBase64: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var answerText by remember(exam.id, existingSubmission?.id) {
        mutableStateOf(existingSubmission?.answerText.orEmpty())
    }
    var answerImageBase64 by remember(exam.id, existingSubmission?.id) {
        mutableStateOf(existingSubmission?.answerImageBase64.orEmpty())
    }
    var attachmentNotice by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }

    val decodedPreview = remember(answerImageBase64) {
        NoteAttachmentHelper.decodeImageBitmap(answerImageBase64)?.asImageBitmap()
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingImage = true
                val res = withContext(Dispatchers.IO) {
                    NoteAttachmentHelper.compressImageFromUri(context, uri)
                }
                res.onSuccess { encoded ->
                    answerImageBase64 = encoded
                    attachmentNotice = false to "Answer photo attached and ready to submit."
                }.onFailure { err ->
                    attachmentNotice = true to (err.localizedMessage ?: "Failed to process answer photo.")
                }
                isProcessingImage = false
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
                    isProcessingImage = true
                    val res = withContext(Dispatchers.IO) {
                        NoteAttachmentHelper.compressImageFromUri(context, imageUri)
                    }
                    res.onSuccess { encoded ->
                        answerImageBase64 = encoded
                        attachmentNotice = false to "Answer photo pasted!"
                    }.onFailure { err ->
                        attachmentNotice = true to (err.localizedMessage ?: "Could not paste image.")
                    }
                    isProcessingImage = false
                }
            }
            transferableContent.consume { item -> item.uri != null }
        }
    }

    val canSubmit = !isBusy &&
        !isProcessingImage &&
        (answerImageBase64.isNotBlank() || answerText.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingSubmission == null) "Upload Exam Answer" else "Update Exam Answer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${exam.subject} • ${exam.title} (${exam.totalMarks} Marks)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = VidyoxaIndigo,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Text(
                    text = "Upload Answer Sheet Photo",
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
                            .testTag("pick_student_answer_photo_button")
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Answer Photo", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isProcessingImage = true
                                val res = withContext(Dispatchers.IO) {
                                    NoteAttachmentHelper.readImageFromClipboard(context)
                                }
                                res.onSuccess { encoded ->
                                    if (!encoded.isNullOrBlank()) {
                                        answerImageBase64 = encoded
                                        attachmentNotice = false to "Answer photo pasted from clipboard!"
                                    } else {
                                        attachmentNotice = true to "No image found on clipboard."
                                    }
                                }.onFailure { err ->
                                    attachmentNotice = true to (err.localizedMessage ?: "Unable to read clipboard image.")
                                }
                                isProcessingImage = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("paste_student_answer_photo_button")
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Paste Img", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (isProcessingImage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VidyoxaIndigo)
                        Text("Processing answer photo...", style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600))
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

                if (decodedPreview != null) {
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
                                Text("Answer Photo Preview", style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaIndigo))
                                IconButton(
                                    onClick = { answerImageBase64 = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove answer photo", tint = VidyoxaSlate600, modifier = Modifier.size(16.dp))
                                }
                            }
                            Image(
                                bitmap = decodedPreview,
                                contentDescription = "Uploaded answer sheet preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = { Text("Written Answer / Note (optional)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .contentReceiver(receiveContentListener)
                        .testTag("student_answer_text_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(answerText, answerImageBase64) },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = VidyoxaIndigo),
                modifier = Modifier.testTag("confirm_submit_exam_answer_button")
            ) {
                Text("Submit Answer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TeacherExamSubmissionsDialog(
    exam: ExamPaper,
    submissionsState: UiState<List<ExamSubmission>>,
    isBusy: Boolean,
    onPreviewAnswerImage: (ExamSubmission) -> Unit,
    onReviewSubmission: (studentId: String, marksObtained: Long, teacherRemarks: String) -> Unit,
    onDismiss: () -> Unit
) {
    var gradingStudentId by remember(exam.id) { mutableStateOf<String?>(null) }
    var marksInput by remember(exam.id) { mutableStateOf("") }
    var remarksInput by remember(exam.id) { mutableStateOf("") }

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student Answers",
                            style = MaterialTheme.typography.titleMedium.copy(color = VidyoxaSlate900)
                        )
                        Text(
                            text = "${exam.subject} • ${exam.title} (Max ${exam.totalMarks})",
                            style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaSlate600),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close student answers", tint = VidyoxaSlate600)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = VidyoxaBorder)

                when (submissionsState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VidyoxaIndigo)
                    }
                    is UiState.Error -> VidyoxaCard(containerColor = VidyoxaRoseSoft, borderColor = VidyoxaRoseBorder) {
                        Text(submissionsState.message, color = VidyoxaRose)
                    }
                    is UiState.Success -> {
                        val list = submissionsState.data
                        if (list.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No students have uploaded answers for this exam yet.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate600)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(list, key = { it.id }) { sub ->
                                    val isReviewed = sub.parsedStatus == ExamSubmissionStatus.REVIEWED
                                    val answerBitmap = remember(sub.answerImageBase64) {
                                        NoteAttachmentHelper.decodeImageBitmap(sub.answerImageBase64)?.asImageBitmap()
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = VidyoxaSurfaceAlt,
                                        border = BorderStroke(1.dp, VidyoxaBorder),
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
                                                Text(
                                                    text = sub.studentName.ifBlank { "Student" },
                                                    style = MaterialTheme.typography.titleSmall.copy(color = VidyoxaSlate900),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                StatusPill(
                                                    text = if (isReviewed) "${sub.marksObtained}/${exam.totalMarks}" else "Pending Review",
                                                    containerColor = if (isReviewed) VidyoxaEmeraldSoft else VidyoxaAmberSoft,
                                                    contentColor = if (isReviewed) VidyoxaEmerald else VidyoxaAmber,
                                                    borderColor = if (isReviewed) VidyoxaEmeraldBorder else VidyoxaAmberBorder
                                                )
                                            }

                                            if (sub.answerText.isNotBlank()) {
                                                Text(
                                                    text = sub.answerText,
                                                    style = MaterialTheme.typography.bodySmall.copy(color = VidyoxaSlate900)
                                                )
                                            }

                                            if (answerBitmap != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, VidyoxaBorder),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { onPreviewAnswerImage(sub) }
                                                ) {
                                                    Column {
                                                        Image(
                                                            bitmap = answerBitmap,
                                                            contentDescription = "Answer sheet from ${sub.studentName}",
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(140.dp)
                                                        )
                                                        Text(
                                                            text = "Tap to inspect answer photo full size",
                                                            style = MaterialTheme.typography.labelSmall.copy(color = VidyoxaIndigo),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(VidyoxaSurface)
                                                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            if (isReviewed && sub.teacherRemarks.isNotBlank()) {
                                                Text(
                                                    text = "Remarks: ${sub.teacherRemarks}",
                                                    style = MaterialTheme.typography.labelMedium.copy(color = VidyoxaEmerald)
                                                )
                                            }

                                            if (gradingStudentId == sub.studentId) {
                                                val parsedMarks = marksInput.trim().toLongOrNull()
                                                val validMarks = parsedMarks != null && parsedMarks in 0L..exam.totalMarks
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = marksInput,
                                                        onValueChange = { v -> marksInput = v.filter { it.isDigit() }.take(4) },
                                                        label = { Text("Marks (0–${exam.totalMarks})") },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("grade_marks_input_${sub.studentId}")
                                                    )
                                                    OutlinedTextField(
                                                        value = remarksInput,
                                                        onValueChange = { remarksInput = it },
                                                        label = { Text("Teacher Remarks (optional)") },
                                                        minLines = 2,
                                                        maxLines = 3,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("grade_remarks_input_${sub.studentId}")
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = { gradingStudentId = null },
                                                            shape = RoundedCornerShape(8.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text("Cancel")
                                                        }
                                                        Button(
                                                            onClick = {
                                                                if (parsedMarks != null) {
                                                                    onReviewSubmission(sub.studentId, parsedMarks, remarksInput)
                                                                    gradingStudentId = null
                                                                }
                                                            },
                                                            enabled = !isBusy && validMarks,
                                                            shape = RoundedCornerShape(8.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = VidyoxaEmerald),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("save_grade_button_${sub.studentId}")
                                                        ) {
                                                            Text("Save Marks")
                                                        }
                                                    }
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = {
                                                        gradingStudentId = sub.studentId
                                                        marksInput = if (sub.marksObtained >= 0L) sub.marksObtained.toString() else ""
                                                        remarksInput = sub.teacherRemarks
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("open_grade_button_${sub.studentId}")
                                                ) {
                                                    Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(if (isReviewed) "Edit Marks & Remarks" else "Check & Give Marks")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
