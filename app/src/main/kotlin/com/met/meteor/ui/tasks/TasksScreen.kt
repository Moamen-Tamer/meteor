package com.met.meteor.ui.tasks

import com.met.meteor.data.MockClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.Formats
import com.met.meteor.data.TaskDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.common.RowChevron
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.launch

internal object TaskTimes {
    private val cairo = ZoneId.of("Africa/Cairo")

    fun parts(raw: String?): Pair<String, String>? {
        if (raw.isNullOrBlank()) return null

        val value = raw.trim()
        val zoned = runCatching { OffsetDateTime.parse(value).atZoneSameInstant(cairo) }.getOrNull()

        if (zoned != null) {
            val time = String.format(
                Locale.US,
                "%02d:%02d",
                zoned.hour,
                zoned.minute
            )

            return zoned.toLocalDate().toString() to time
        }

        val date = value.take(10)
        val time = if (value.length >= 16) value.substring(11, 16) else ""

        return if (date.length == 10 && time.length == 5) date to time else null
    }

    fun shortDate(raw: String?): String? = parts(raw)?.first?.let { Formats.prettyDateShort(it) }

    fun dueValue(raw: String): String? = parts(raw)?.let { (date, time) -> "${Formats.prettyDateShort(date)}, $time" }

    fun postedValue(raw: String?): String? = parts(raw)?.first?.let { date ->
        runCatching {
            val d = Formats.parseDate(date) ?: return@let date
            "${d.dayOfMonth} ${Formats.monthName(d.monthValue).take(3)} ${d.year}"
        }.getOrDefault(date)
    }

    fun dueWords(raw: String): String? = parts(raw)?.first?.let { date ->
        runCatching {
            val d = Formats.parseDate(date) ?: return@let date
            "${d.dayOfMonth} ${Formats.monthName(d.monthValue)}"
        }.getOrDefault(date)
    }

    fun isOverdue(raw: String): Boolean {
        val (date, time) = parts(raw) ?: return false

        return runCatching {
            val due = LocalDate.parse(date)
                .atTime(time.substring(0, 2).toInt(), time.substring(3, 5).toInt())
                .atZone(cairo)
                .toInstant()
            due.isBefore(MockClock.instant())
        }.getOrDefault(false)
    }

    private fun daysLate(raw: String): Int? {
        val (date, _) = parts(raw) ?: return null

        return runCatching {
            ChronoUnit.DAYS.between(LocalDate.parse(date), MockClock.date()).toInt().coerceAtLeast(1)
        }.getOrDefault(0)
    }

    fun daysUntil(raw: String): Int? {
        val (date, _) = parts(raw) ?: return null

        return runCatching {
            ChronoUnit.DAYS.between(MockClock.date(), LocalDate.parse(date)).toInt()
        }.getOrNull()?.takeIf { it >= 0 }
    }

    fun lateLabel(raw: String): String? {
        if (!isOverdue(raw)) return null

        val days = daysLate(raw) ?: 0

        return if (days == 1) "1 day late" else "$days days late"
    }
}

@Composable
private fun bucketOf(task: TaskDto): String = when {
    task.submission != null -> "submitted"
    TaskTimes.isOverdue(task.deadline) -> "overdue"
    (TaskTimes.daysUntil(task.deadline) ?: Int.MAX_VALUE) <= 2 -> "due-soon"
    else -> "open"
}

private const val F_ALL = "all"
private const val F_DUE_SOON = "due-soon"
private const val F_OVERDUE = "overdue"
private const val F_SUBMITTED = "submitted"

@Composable
fun TasksScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()

    var tasks by remember { mutableStateOf<List<TaskDto>>(emptyList()) }

    fun load() {
        scope.launch {
            tasks = Mock.tasks()
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Tasks",
        subtitle = "Assignments · labs · submissions"
    ) {
        TasksContent(
            tasks,
            onOpenTask = { id ->
                nav.navigate(Routes.taskDetail(id))
            }
        )
    }
}

@Composable
private fun TasksContent(tasks: List<TaskDto>, onOpenTask: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf(F_ALL) }

    FilterPills(
        selected = filter,
        all = tasks.size,
        dueSoon = tasks.count { bucketOf(it) == "due-soon" },
        overdue = tasks.count { bucketOf(it) == "overdue" },
        submitted = tasks.count { bucketOf(it) == "submitted" },
        onSelect = { filter = it }
    )

    Spacer(Modifier.height(16.dp))

    val shown = tasks
        .filter {
            when (filter) {
                F_DUE_SOON -> bucketOf(it) == "due-soon"
                F_OVERDUE -> bucketOf(it) == "overdue"
                F_SUBMITTED -> bucketOf(it) == "submitted"
                else -> true
            }
        }
        .sortedWith(compareBy({ it.submission != null }, { it.deadline }))

    if (shown.isEmpty()) {
        Spacer(Modifier.height(24.dp))

        EmptyErrorBlock(
            title = when (filter) {
                F_DUE_SOON -> "Nothing due soon"
                F_OVERDUE -> "Nothing overdue"
                F_SUBMITTED -> "No submissions yet"
                else -> "No tasks yet"
            },
            message = if (filter == F_SUBMITTED) "Submitted tasks appear here." else "You're all caught up.",
            icon = Icons.AutoMirrored.Outlined.Assignment
        )
    } else {
        shown.forEach { task ->
            TaskCard(task, onClick = { onOpenTask(task.id) })
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FilterPills(
    selected: String,
    all: Int,
    dueSoon: Int,
    overdue: Int,
    submitted: Int,
    onSelect: (String) -> Unit
) {
    val c = Met.colors

    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            Triple(F_ALL, "All", all),
            Triple(F_DUE_SOON, "Due Soon", dueSoon),
            Triple(F_OVERDUE, "Overdue", overdue),
            Triple(F_SUBMITTED, "Submitted", submitted)
        ).forEach { (key, label, count) ->
            val active = key == selected
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (active) c.accentStrong else c.surfaceSecondary)
                    .clickable { onSelect(key) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = MetType.ChipLabel.copy(fontSize = 12.5.sp),
                    color = if (active) c.onAccent else c.textPrimary
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    count.toString(),
                    style = MetType.ChipLabel.copy(fontSize = 11.5.sp),
                    color = if (active) c.onAccent.copy(alpha = 0.8f) else c.textSecondary
                )
            }
        }
    }
}

@Composable
private fun TaskCard(task: TaskDto, onClick: () -> Unit) {
    val c = Met.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                task.courseCode,
                style = MetType.LabelDefault,
                color = c.textPrimary
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "·",
                style = MetType.LabelDefault,
                color = c.textTertiary
            )

            Spacer(Modifier.width(8.dp))

            Text(
                task.courseName,
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            RowChevron()
        }

        Spacer(Modifier.height(6.dp))

        Text(
            task.title,
            style = MetType.RowTitle.copy(fontSize = 15.5.sp),
            color = c.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(4.dp))

        Text(
            TaskTimes.dueValue(task.deadline)?.let { "Due $it" } ?: "Due ${TaskTimes.shortDate(task.deadline) ?: ""}",
            style = MetType.Caption,
            color = c.textSecondary
        )

        task.submission?.let { sub ->
            Spacer(Modifier.height(2.dp))

            Text(
                TaskTimes.shortDate(sub.submittedAt)?.let { "Submitted $it" } ?: "Submitted",
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 1
            )
        }

        Spacer(Modifier.height(8.dp))

        StatusLine(task)
    }
}

@Composable
private fun StatusLine(task: TaskDto) {
    val c = Met.colors
    val (text, color) = when (bucketOf(task)) {
        "submitted" -> "SUBMITTED" to c.success
        "overdue" -> ("OVERDUE — ${TaskTimes.lateLabel(task.deadline) ?: ""}".uppercase()) to c.error
        "due-soon" -> {
            val days = TaskTimes.daysUntil(task.deadline)

            when (days) {
                0 -> "DUE TODAY" to c.textPrimary
                1 -> "DUE TOMORROW" to c.textPrimary
                else -> "DUE IN $days DAYS" to c.textPrimary
            }
        }
        else -> {
            val days = TaskTimes.daysUntil(task.deadline)

            if (days != null) "DUE IN $days DAYS" to c.textSecondary else "OPEN" to c.textSecondary
        }
    }

    Text(
        text,
        style = MetType.SectionLabel.copy(fontSize = 11.sp),
        color = color
    )
}
