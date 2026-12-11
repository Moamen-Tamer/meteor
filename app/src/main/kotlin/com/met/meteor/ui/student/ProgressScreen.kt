package com.met.meteor.ui.student

import com.met.meteor.data.MockClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.AttendanceDayDto
import com.met.meteor.data.Formats
import com.met.meteor.data.HomeDto
import com.met.meteor.data.StreakDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.common.RowChevron
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import java.time.LocalDate
import kotlinx.coroutines.launch

private val CALENDAR_HEADER_GAP = 12.dp

private enum class CellKind { Present, Pause, Absent }

private fun classify(days: List<AttendanceDayDto>): Map<String, CellKind> {
    val map = HashMap<String, CellKind>()
    val pauseWeeks = HashSet<String>()

    days.sortedBy { it.date }.forEach { day ->
        if (day.status == "attended") {
            map[day.date] = CellKind.Present
        } else {
            val week = Formats.weekStartSaturday(day.date)

            map[day.date] = if (pauseWeeks.add(week)) CellKind.Pause else CellKind.Absent
        }
    }

    return map
}

private fun fetchMonth(monthKey: String): List<AttendanceDayDto> {
    val from = "$monthKey-01"
    val to = Formats.addDays(from, Formats.daysInMonth(from) - 1)

    return Mock.attendance(from = from, to = to)
}

@Composable
fun ProgressScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()

    var home by remember { mutableStateOf<HomeDto?>(null) }
    var monthKey by remember { mutableStateOf("") }
    var monthDays by remember { mutableStateOf<List<AttendanceDayDto>>(emptyList()) }
    var sessionWeekdays by remember { mutableStateOf(emptySet<Int>()) }

    fun load() {
        scope.launch {
            val h = Mock.home()
            val key = Formats.monthKey(h.date)
            home = h
            monthKey = key
            monthDays = fetchMonth(key)
            sessionWeekdays = Mock.timetable().map { it.dayOfWeek }.toSet()
        }
    }

    fun selectMonth(newKey: String) {
        if (newKey == monthKey) return

        scope.launch {
            monthKey = newKey
            monthDays = fetchMonth(newKey)
        }
    }

    LaunchedEffect(Unit) { if (home == null) load() }

    PageScaffold(
        title = "Progress"
    ) {
        val h = home
        if (h != null) {
            ProgressContent(
                nav,
                h,
                sessionWeekdays,
                monthKey,
                monthDays,
                onSelectMonth = { selectMonth(it) }
            )
        }
    }
}

@Composable
private fun ProgressContent(
    nav: NavHostController,
    home: HomeDto,
    sessionWeekdays: Set<Int>,
    monthKey: String,
    monthDays: List<AttendanceDayDto>,
    onSelectMonth: (String) -> Unit
) {
    val c = Met.colors
    val today = home.date
    val streak = home.streak
    val kinds = remember(monthDays) { classify(monthDays) }
    val monthDate = Formats.parseDate("$monthKey-01") ?: MockClock.date()

    Column {
        StreakNumbers(streak)

        if (streak?.pauseUsedWeek != Formats.weekStartSaturday(today)) {
            Spacer(Modifier.height(16.dp))

            PauseCard()
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${Formats.monthName(monthDate.monthValue)} ${monthDate.year}".uppercase(),
                style = MetType.SectionLabel,
                color = c.textSecondary,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.Outlined.ChevronLeft,
                contentDescription = "Previous month",
                tint = c.textSecondary,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(c.surfaceSecondary)
                    .clickable { onSelectMonth(Formats.monthKey(monthDate.minusMonths(1).toString())) }
                    .padding(8.dp)
            )

            Spacer(Modifier.width(8.dp))

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = "Next month",
                tint = c.textSecondary,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(c.surfaceSecondary)
                    .clickable { onSelectMonth(Formats.monthKey(monthDate.plusMonths(1).toString())) }
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(MetSpacing.headingToContent))

        WeekdayHeader()

        Spacer(Modifier.height(CALENDAR_HEADER_GAP))

        MonthGrid(
            monthDate,
            kinds,
            today,
            sessionWeekdays
        )

        Spacer(Modifier.height(12.dp))

        Legend()

        Spacer(Modifier.height(16.dp))

        if (home.previousDays.isEmpty()) {
            Text(
                "Your attendance will appear here after your first session.",
                style = MetType.BodyDefault,
                color = c.textSecondary
            )
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "RECENT DAYS",
                    style = MetType.SectionLabel,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    "Last 7",
                    style = MetType.Caption,
                    color = c.textSecondary
                )
            }

            Spacer(Modifier.height(MetSpacing.headingToContent))

            home.previousDays
                .sortedByDescending { it.date }
                .take(7)
                .forEach { day -> RecentDayRow(day) }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "HOW STREAKS WORK",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        listOf(
            Icons.Outlined.EventAvailable to "A day counts when you attend all of its sessions.",
            Icons.Outlined.Bedtime to "Rest days, days with no lectures, don't break your streak.",
            Icons.Outlined.PauseCircle to
                "One missed day a week is held by a pause. It's used automatically on your " +
                "next missed day, and your week starts on Saturday."
        ).forEach { (icon, text) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text,
                    style = MetType.BodyDefault,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "RECOGNITION",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        LeaderboardRow(nav)
    }
}

@Composable
private fun LeaderboardRow(nav: NavHostController) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { nav.navigate(Routes.LEADERBOARD) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Leaderboard,
            contentDescription = null,
            tint = Met.colors.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(16.dp))

        Text(
            "Leaderboard",
            style = MetType.RowTitle,
            color = Met.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )

        RowChevron()
    }
}

@Composable
private fun StreakNumbers(streak: StreakDto?) {
    val c = Met.colors

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.weight(1f)) {
            Text(
                "Current streak",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Text(
                "${streak?.currentStreak ?: 0}",
                style = MetType.NumericXL,
                color = c.textPrimary
            )

            Text(
                "days",
                style = MetType.Caption,
                color = c.textSecondary
            )
        }

        Box(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(c.border)
        )

        Column(
            Modifier
                .weight(1f)
                .padding(start = 16.dp)
        ) {
            Text(
                "Longest streak",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Text(
                "${streak?.longestStreak ?: 0}",
                style = MetType.NumericXL,
                color = c.textPrimary
            )

            Text(
                "days",
                style = MetType.Caption,
                color = c.textSecondary
            )
        }
    }
}

@Composable
private fun PauseCard() {
    val c = Met.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.PauseCircle,
                contentDescription = null,
                tint = c.accentStrong,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "1 pause left this week",
                    style = MetType.RowTitle,
                    color = c.textPrimary
                )

                Text(
                    "Your week resets on Saturday.",
                    style = MetType.Caption,
                    color = c.textSecondary
                )
            }
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val c = Met.colors

    Row(Modifier.fillMaxWidth()) {
        (0..6).forEach { day ->
            Text(
                Formats.shortDayName(day),
                style = MetType.Meta,
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MonthGrid(
    monthDate: LocalDate,
    kinds: Map<String, CellKind>,
    today: String,
    sessionWeekdays: Set<Int>
) {
    val leading = Formats.dayOfWeekNumber(monthDate)
    val cells: List<LocalDate?> = List<LocalDate?>(leading) { null } +
        (0 until monthDate.lengthOfMonth()).map { monthDate.plusDays(it.toLong()) }

    Column {
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        Modifier.weight(1f).height(52.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        if (day != null) {
                            DayCell(
                                day,
                                kinds[day.toString()],
                                today,
                                isRestDay = Formats.dayOfWeekNumber(day) !in sessionWeekdays
                            )
                        }
                    }
                }
                repeat(7 - week.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(day: LocalDate, kind: CellKind?, today: String, isRestDay: Boolean) {
    val c = Met.colors
    val date = day.toString()
    val isToday = date == today
    val isFuture = date > today

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(if (isToday) 36.dp else 32.dp)
                .border(2.dp, if (isToday) c.accentStrong else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when (kind) {
                CellKind.Present ->
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(c.success),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${day.dayOfMonth}", style = MetType.NumericDefault, color = c.onAccent)
                    }
                CellKind.Pause, CellKind.Absent -> {
                    val fill = if (kind == CellKind.Pause) c.warningSubtle else c.errorSubtle
                    val ring = if (kind == CellKind.Pause) c.warning else c.error

                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(fill)
                            .border(2.dp, ring, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${day.dayOfMonth}",
                            style = MetType.NumericDefault,
                            color = c.textPrimary
                        )
                    }
                }
                else -> {
                    Text(
                        "${day.dayOfMonth}",
                        style = MetType.NumericDefault,
                        color = when {
                            isToday -> c.textPrimary
                            isFuture -> c.textTertiary
                            else -> c.textSecondary
                        }
                    )
                }
            }
        }

        if (kind == null && isRestDay && !isToday && !isFuture) {
            Spacer(Modifier.height(4.dp))

            Box(
                Modifier
                    .size(width = 10.dp, height = 2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(c.textSecondary)
            )
        }
    }
}

@Composable
private fun Legend() {
    val c = Met.colors

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendItem(label = "Present") {
                Box(
                    Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(c.success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = c.onAccent,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            Spacer(Modifier.width(24.dp))

            LegendItem(label = "Held by a pause") {
                Box(
                    Modifier.size(16.dp)
                        .clip(CircleShape)
                        .background(c.warningSubtle)
                        .border(2.dp, c.warning, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendItem(label = "Rest day") {
                Box(
                    Modifier.size(width = 14.dp, height = 2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(c.textSecondary)
                )
            }

            Spacer(Modifier.width(24.dp))

            LegendItem(label = "Today") {
                Box(
                    Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .border(
                            2.dp,
                            c.accentStrong,
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        content()

        Spacer(Modifier.width(8.dp))

        Text(
            label,
            style = MetType.Caption,
            color = Met.colors.textSecondary
        )
    }
}

@Composable
private fun daySubtitle(day: AttendanceDayDto): String {
    val total = day.attendedCount + day.missedCount

    return if (day.status == "attended") {
        "You attended ${day.attendedCount} of $total sessions."
    } else {
        "Missed ${day.missedCount} of $total sessions."
    }
}

@Composable
private fun RecentDayRow(day: AttendanceDayDto) {
    val c = Met.colors

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                Formats.prettyDate(day.date),
                style = MetType.RowTitle,
                color = c.textPrimary
            )

            Text(
                daySubtitle(day),
                style = MetType.Caption,
                color = c.textSecondary
            )
        }

        if (day.status == "attended") {
            Text(
                "Present",
                style = MetType.ChipLabel,
                color = c.success,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(c.successSubtle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        } else {
            Text(
                "Missed",
                style = MetType.ChipLabel,
                color = c.error,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(c.errorSubtle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
