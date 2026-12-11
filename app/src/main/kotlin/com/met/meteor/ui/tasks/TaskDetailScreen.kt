package com.met.meteor.ui.tasks

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.TaskDto
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetButton
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_SIZE = 10L * 1024 * 1024

@Composable
fun TaskDetailScreen(nav: NavHostController, taskId: String) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var task by remember { mutableStateOf<TaskDto?>(null) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf("file") }
    var pickedMime by remember { mutableStateOf("application/octet-stream") }
    var pickedKind by remember { mutableStateOf("File") }
    var pickedSize by remember { mutableStateOf(0L) }
    var uploading by remember { mutableStateOf(false) }
    var uploadErr by remember { mutableStateOf<String?>(null) }
    var tooBig by remember { mutableStateOf(false) }

    fun load() {
        scope.launch {
            loading = true
            val t = Mock.tasks().firstOrNull { it.id == taskId }
            if (t == null) {
                error = "Task not found."
            } else {
                task = t
            }
            loading = false
        }
    }

    fun onFile(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()?.takeIf { it.isNotBlank() && it != "application/octet-stream" }

            pickedMime = mime ?: mimeFromFileName(pickedName)
            pickedKind = fileKindLabel(pickedMime)

            val info = withContext(Dispatchers.IO) { queryPickedFile(context, uri) }

            tooBig = false; uploadErr = null; pickedUri = uri

            if (info == null) { pickedName = "file"; pickedKind = fileKindLabel(null); pickedSize = 0L; return@launch }

            val (n, s) = info; pickedName = n; pickedSize = s; tooBig = s > MAX_SIZE
        }
    }

    fun removeFile() { pickedUri = null; uploadErr = null; tooBig = false }

    fun upload() {
        val uri = pickedUri ?: return
        if (uploading) return
        scope.launch {
            uploading = true; uploadErr = null

            val bytes = runCatching {
                withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }
            }.getOrNull()

            if (bytes == null || bytes.isEmpty()) {
                uploadErr = "A file is required."
            } else {
                Mock.submitTask(taskId, pickedName, bytes)
                task = Mock.tasks().first { it.id == taskId }
                snackbar.showSnackbar("Submission uploaded.")
                pickedUri = null
            }

            uploading = false
        }
    }

    fun openFile(id: String?, fileId: String, fileName: String, mime: String?) {
        scope.launch {
            val bytes = Mock.downloadFile(id ?: taskId, fileId)
            val ok = runCatching {
                withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "downloads"); dir.mkdirs()
                    File(dir, fileName).writeBytes(bytes)
                }
                val fm = mime?.takeIf { it.isNotBlank() && it != "application/octet-stream" } ?: mimeFromFileName(fileName)
                val file = File(context.cacheDir, "downloads/$fileName")
                val u = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(u, fm).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.isSuccess

            if (!ok) snackbar.showSnackbar("Something went wrong. Please try again.")
        }
    }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { onFile(it) }

    LaunchedEffect(taskId) { load() }

    val t = task

    if (loading) {
        PageScaffold(
            title = "Task detail",
            onBack = { nav.popBackStack() }
        ) {
            Text(
                "Loading...",
                style = MetType.BodyDefault
            )
        }

        return
    }

    if (error != null) {
        PageScaffold(
            title = "Task detail",
            onBack = { nav.popBackStack() }
        ) {
            EmptyErrorBlock(
                title = "We couldn't load the task",
                message = error ?: "",
                icon = Icons.Outlined.Error,
                actionText = "Try again",
                onAction = { load() }
            )
        }

        return
    }

    if (t == null) return

    val c = Met.colors

    PageScaffold(
        title = t.title,
        subtitle = "${t.courseCode} · ${t.courseName}",
        onBack = { nav.popBackStack() },
        snackbarHostState = snackbar
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Due",
                    style = MetType.Caption,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    TaskTimes.dueValue(t.deadline) ?: t.deadline,
                    style = MetType.NumericDefault,
                    color = c.textPrimary,
                    textAlign = TextAlign.End
                )
            }

            if (t.professorName != null) {
                HorizontalDivider(Modifier.padding(horizontal = 2.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Set by",
                        style = MetType.Caption,
                        color = c.textSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        t.professorName,
                        style = MetType.LabelDefault,
                        color = c.textPrimary,
                        textAlign = TextAlign.End
                    )
                }
            }

            if (t.professorName != null && t.createdAt != null) {
                HorizontalDivider(Modifier.padding(horizontal = 2.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Posted",
                        style = MetType.Caption,
                        color = c.textSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        TaskTimes.postedValue(t.createdAt) ?: t.createdAt,
                        style = MetType.NumericDefault,
                        color = c.textPrimary,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val submitted = t.submission != null
        val late = !submitted && TaskTimes.isOverdue(t.deadline)
        val statusText = if (submitted) "Submitted" else if (late) (TaskTimes.lateLabel(t.deadline) ?: "Late") else "Open"
        val statusBg = when {
            submitted -> c.successSubtle
            late -> c.errorSubtle
            else -> c.surfaceSecondary
        }
        val statusFg = when {
            submitted -> c.success
            late -> c.error
            else -> c.textPrimary
        }
        val statusIcon = when {
            submitted -> Icons.Outlined.EventAvailable
            late -> Icons.Outlined.Error
            else -> Icons.Outlined.Schedule
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(statusBg)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                statusIcon,
                contentDescription = null,
                tint = statusFg,
                modifier = Modifier.size(14.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                statusText,
                style = MetType.ChipLabel,
                color = statusFg
            )
        }

        if (late) {
            Spacer(Modifier.height(8.dp))

            val dueWords = TaskTimes.dueWords(t.deadline) ?: TaskTimes.shortDate(t.deadline) ?: t.deadline

            Text(
                "This was due on $dueWords. You can still submit. It will be marked late.",
                style = MetType.BodyDefault,
                color = c.textSecondary
            )
        }

        if (!t.description.isNullOrBlank()) {
            Spacer(Modifier.height(MetSpacing.sectionGap))

            Text(
                "BRIEF",
                style = MetType.SectionLabel,
                color = c.textSecondary
            )

            Spacer(Modifier.height(MetSpacing.headingToContent))

            Text(
                t.description,
                style = MetType.BodyDefault,
                color = c.textPrimary
            )
        }

        t.attachment?.let { att ->
            Spacer(Modifier.height(MetSpacing.sectionGap))

            Text(
                "ATTACHMENT",
                style = MetType.SectionLabel,
                color = c.textSecondary
            )

            Spacer(Modifier.height(MetSpacing.headingToContent))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(24.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openFile(t.id, att.fileId, att.fileName, att.mimeType) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.AttachFile,
                        contentDescription = null,
                        tint = c.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(Modifier.width(16.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            att.fileName,
                            style = MetType.RowTitle,
                            color = c.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(2.dp))

                        Text(
                            "${fileKindLabel(att.mimeType)} · ${fileSizeLabel(att.sizeBytes ?: 0)}",
                            style = MetType.Caption,
                            color = c.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Text(
                        "Open",
                        style = MetType.LabelButton,
                        color = c.accentStrong
                    )
                }
            }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "YOUR SUBMISSION",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        val picked = pickedUri != null
        val submittedFile = t.submission

        if (tooBig) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { pick.launch("*/*") }
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Error,
                    contentDescription = null,
                    tint = c.error,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Choose a PDF or DOCX under 10 MB.",
                    style = MetType.LabelDefault,
                    color = c.error
                )
            }

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload submission",
                {},
                enabled = false
            )
        } else if (uploading) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.AttachFile,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        pickedName,
                        style = MetType.RowTitle,
                        color = c.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        "$pickedKind · ${fileSizeLabel(pickedSize)}",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(c.surfaceSecondary)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(c.accent)
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Uploading...",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload submission",
                { upload() },
                loading = true
            )
        } else if (uploadErr != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.AttachFile,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        pickedName,
                        style = MetType.RowTitle,
                        color = c.textPrimary
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        "$pickedKind · ${fileSizeLabel(pickedSize)}",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
                Box(
                    Modifier
                        .size(48.dp)
                        .clickable { removeFile() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Remove",
                        tint = c.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Error,
                    contentDescription = null,
                    tint = c.error,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    uploadErr!!,
                    style = MetType.LabelDefault,
                    color = c.error
                )

                Spacer(Modifier.width(8.dp))

                Box(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable { upload() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Try again",
                        style = MetType.LabelButton,
                        color = c.accentStrong,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload submission",
                { upload() },
                enabled = false
            )
        } else if (picked) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.AttachFile,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        pickedName,
                        style = MetType.RowTitle,
                        color = c.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        "$pickedKind · ${fileSizeLabel(pickedSize)}",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }

                Box(
                    Modifier
                        .size(48.dp)
                        .clickable { removeFile() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Remove",
                        tint = c.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Submitting again replaces your current file.",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload submission",
                { upload() }
            )
        } else if (submittedFile != null) {
            val caption = listOfNotNull(
                TaskTimes.shortDate(submittedFile.submittedAt)?.let { "Submitted $it" } ?: "Submitted",
                fileKindLabel(submittedFile.mimeType),
                submittedFile.sizeBytes?.let { fileSizeLabel(it) }
            ).joinToString(" · ")

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.AttachFile,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        submittedFile.fileName,
                        style = MetType.RowTitle,
                        color = c.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        caption,
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = c.border)

            Spacer(Modifier.height(12.dp))

            Text(
                "Submitting again replaces your current file.",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload again",
                { pick.launch("*/*") }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surface)
                    .border(1.dp, c.borderStrong, RoundedCornerShape(16.dp))
                    .clickable { pick.launch("*/*") },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.UploadFile,
                        contentDescription = null,
                        tint = c.textSecondary,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Choose a file",
                        style = MetType.RowTitle,
                        color = c.textPrimary
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "PDF or DOCX, up to 10 MB",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Nothing submitted yet",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(16.dp))

            MetButton(
                "Upload submission",
                { pick.launch("*/*") },
                enabled = false
            )
        }
    }
}

internal fun fileKindLabel(mime: String?) = when {
    mime == null -> "File"
    mime.contains("pdf") -> "PDF"
    mime.contains("msword") -> "DOC"
    mime.contains("wordprocessingml") -> "DOCX"
    mime.contains("presentationml") -> "PPTX"
    mime.contains("spreadsheetml") -> "XLSX"
    mime.contains("csv") -> "CSV"
    mime.contains("png") -> "PNG"
    mime.contains("jpeg") || mime.contains("jpg") -> "JPG"
    mime.contains("image/") -> "Image"
    else -> "File"
}

internal fun fileSizeLabel(b: Long) = if ((b + 1023) / 1024 >= 1024) "%.1f MB".format(Locale.US, ((b + 1023) / 1024) / 1024.0) else "${(b + 1023) / 1024} KB"

internal fun mimeFromFileName(name: String) = when (name.substringAfterLast('.', "").lowercase(Locale.US)) {
    "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"; "gif" -> "image/gif"; "webp" -> "image/webp"; "bmp" -> "image/bmp"
    "heic", "heif" -> "image/heic"; "pdf" -> "application/pdf"; "txt" -> "text/plain"; "doc" -> "application/msword"
    "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    "ppt" -> "application/vnd.ms-powerpoint"; "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    "xls", "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"; "zip" -> "application/zip"
    else -> "application/octet-stream"
}

internal fun queryPickedFile(context: Context, uri: Uri): Pair<String, Long>? {
    val r = context.contentResolver
    var name = "file"; var size = -1L

    runCatching {
        r.query(uri, null, null, null, null)?.use { c ->
            val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val si = c.getColumnIndex(OpenableColumns.SIZE)
            if (c.moveToFirst()) {
                if (ni >= 0) c.getString(ni)?.takeIf { it.isNotBlank() }?.let { name = it }
                if (si >= 0 && !c.isNull(si)) size = c.getLong(si)
            }
        }
    }

    if (size < 0) size = runCatching { r.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L }.getOrDefault(-1L)

    return if (size < 0) null else name to size
}
