package com.met.meteor.ui.student

import com.met.meteor.data.MockClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.Formats
import com.met.meteor.data.SessionDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import java.time.Duration
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun TimetableScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    var sessions by remember { mutableStateOf<List<SessionDto>>(emptyList()) }

    fun load() {
        scope.launch {
            sessions = Mock.timetable()
        }
    }

    LaunchedEffect(Unit) { if (sessions.isEmpty()) load() }

    val localToday = remember { MockClock.date() }
    val todayDow = Formats.dayOfWeekNumber(localToday)
    val weekStartDate = Formats.parseDate(Formats.weekStartSaturday(localToday.toString())) ?: localToday

    PageScaffold(
        title = "Timetable",
        subtitle = "Week of ${weekStartDate.dayOfMonth} ${Formats.monthName(weekStartDate.monthValue)}"
    ) {
        var selectedDay by rememberSaveable { mutableIntStateOf(todayDow) }
        var view by rememberSaveable { mutableStateOf("day") }

        DaySelector(
            weekStartDate = weekStartDate,
            sessions = sessions,
            selected = selectedDay,
            today = todayDow,
            onSelect = { selectedDay = it }
        )

        Spacer(Modifier.height(12.dp))

        ViewSegmented(view, onView = { view = it })

        Spacer(Modifier.height(14.dp))

        if (view == "week") {
            WeekOverview(
                weekStartDate,
                sessions,
                todayDow,
                nav
            )
        } else {
            DayView(
                selectedDay,
                sessions,
                localToday.toString(),
                nav
            )
        }
    }
}

@Composable
private fun ViewSegmented(view: String, onView: (String) -> Unit) {
    val c = Met.colors

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(c.surfaceSecondary)
            .padding(3.dp)
    ) {
        listOf("day" to "Day View", "week" to "Week Overview").forEach { (value, label) ->
            val active = value == view

            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) c.surface else Color.Transparent)
                    .clickable { onView(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MetType.Meta,
                    color = if (active) c.textPrimary else c.textSecondary
                )
            }
        }
    }
}

@Composable
private fun DaySelector(
    weekStartDate: LocalDate,
    sessions: List<SessionDto>,
    selected: Int,
    today: Int,
    onSelect: (Int) -> Unit
) {
    val c = Met.colors

    Row(Modifier.fillMaxWidth()) {
        (0..6).forEach { day ->
            val date = weekStartDate.plusDays(day.toLong())
            val isSelected = day == selected
            Box(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) c.accentStrong else Color.Transparent)
                    .border(
                        2.dp,
                        if (day == today && !isSelected) c.accentStrong else Color.Transparent,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(day) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        Formats.shortDayName(day),
                        style = MetType.Meta,
                        color = if (isSelected) c.onAccent
                        else if (day == today) c.textPrimary else c.textSecondary
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        "${date.dayOfMonth}",
                        style = MetType.NumericDefault,
                        color = if (isSelected) c.onAccent
                        else if (day == today) c.textPrimary else c.textSecondary
                    )

                    Spacer(Modifier.height(6.dp))

                    Box(
                        Modifier
                            .size(6.dp)
                            .alpha(if (sessions.any { it.dayOfWeek == day }) 1f else 0f)
                            .clip(CircleShape)
                            .background(if (isSelected) c.onAccent else c.textTertiary)
                    )
                }
            }
        }
    }
}

private fun liveFraction(session: SessionDto, date: String, today: String): Float? {
    if (date != today) return null

    val start = Formats.parseTime(session.startTime) ?: return null
    val end = Formats.parseTime(session.endTime) ?: return null
    val now = MockClock.time()

    if (now !in start..<end) return null

    val total = Duration.between(start, end).seconds

    return if (total > 0) Duration.between(start, now).seconds.toFloat() / total else 0f
}

@Composable
private fun isDone(session: SessionDto, date: String, today: String): Boolean {
    if (date < today) return true

    if (date != today) return false

    val end = Formats.parseTime(session.endTime) ?: return false

    return MockClock.time() >= end
}

@Composable
private fun DayView(
    selectedDay: Int,
    sessions: List<SessionDto>,
    today: String,
    nav: NavHostController
) {
    val weekStartDate = Formats.parseDate(Formats.weekStartSaturday(today)) ?: MockClock.date()
    val date = weekStartDate.plusDays(selectedDay.toLong()).toString()
    val daySessions = sessions.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTime }
    val dayDate = Formats.parseDate(date)
    val label = dayDate?.let {
        "${Formats.shortDayName(selectedDay)} ${it.dayOfMonth} ${Formats.monthName(it.monthValue)}".uppercase()
    } ?: date.uppercase()

    Text(
        label,
        style = MetType.SectionLabel,
        color = Met.colors.textSecondary
    )

    if (daySessions.isEmpty()) {
        Spacer(Modifier.height(24.dp))

        EmptyErrorBlock(
            title = "No sessions",
            message = "Enjoy the free time.",
            icon = Icons.Outlined.Bedtime
        )
    } else {
        Spacer(Modifier.height(12.dp))

        daySessions.forEach { session ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.width(48.dp).padding(top = 6.dp)) {
                    Text(
                        Formats.clockTime(session.startTime),
                        style = MetType.LabelButton,
                        color = Met.colors.textSecondary
                    )

                    Text(
                        Formats.clockTime(session.endTime),
                        style = MetType.Caption.copy(fontSize = 11.5.sp),
                        color = Met.colors.textSecondary
                    )
                }

                val live = liveFraction(session, date, today)
                val done = isDone(session, date, today)

                DaySessionCard(
                    nav,
                    session,
                    done,
                    live,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DaySessionCard(
    nav: NavHostController,
    session: SessionDto,
    done: Boolean,
    live: Float?,
    modifier: Modifier = Modifier
) {
    val c = Met.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .clickable { nav.navigate(Routes.lectureDetail(session.id)) }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                session.courseName,
                style = MetType.RowTitle,
                color = c.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            StatusChip(done, live)
        }

        Spacer(Modifier.height(4.dp))

        Text(
            "${session.courseCode} · ${sessionTypeLabel(session)}",
            style = MetType.ChipLabel.copy(fontSize = 11.5.sp),
            color = c.textPrimary
        )

        session.location?.let {
            Spacer(Modifier.height(2.dp))

            Text(
                it,
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (live != null) {
            Spacer(Modifier.height(8.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(
                        RoundedCornerShape(50)
                    )
                    .background(c.surfaceSecondary)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(
                            live.coerceIn(0f, 1f)
                        )
                        .height(8.dp)
                        .clip(
                            RoundedCornerShape(50)
                        )
                        .background(c.accent)
                )
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${(live * 100).toInt()}% elapsed",
                    style = MetType.Caption,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    Formats.timeRange(session.startTime, session.endTime),
                    style = MetType.NumericDefault,
                    color = c.textPrimary
                )
            }
        }
    }
}

@Composable
private fun StatusChip(done: Boolean, live: Float?) {
    val c = Met.colors
    val label = when {
        live != null -> "LIVE"
        done -> "DONE"
        else -> "LATER"
    }

    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (live != null) c.accentStrong else c.surfaceSecondary)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            label,
            style = MetType.SectionLabel.copy(fontSize = 10.sp),
            color = if (live != null) c.onAccent else c.textSecondary
        )
    }
}

@Composable
private fun WeekOverview(
    weekStartDate: LocalDate,
    sessions: List<SessionDto>,
    todayDow: Int,
    nav: NavHostController
) {
    val c = Met.colors

    Text(
        "${Formats.monthName(weekStartDate.monthValue).uppercase()} ${weekStartDate.year}",
        style = MetType.SectionLabel,
        color = c.textSecondary
    )

    Spacer(Modifier.height(12.dp))

    (0..6).forEach { day ->
        val date = weekStartDate.plusDays(day.toLong())
        val isToday = day == todayDow
        val labelColor = if (isToday) c.accentStrong else c.textSecondary
        val daySessions = sessions.filter { it.dayOfWeek == day }.sortedBy { it.startTime }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.width(44.dp)) {
                Text(
                    Formats.shortDayName(day),
                    style = MetType.Meta,
                    color = labelColor
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    "${date.dayOfMonth}",
                    style = MetType.RowTitle,
                    color = labelColor
                )
            }

            if (daySessions.isEmpty()) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surfaceSecondary.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text(
                        "Rest day — no sessions",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            } else {
                Row(
                    Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    daySessions.forEach { session ->
                        WeekSessionCard(
                            nav,
                            session,
                            isToday
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }

    Spacer(Modifier.height(4.dp))

    Text(
        "Swipe a row sideways to see later sessions in the day.",
        style = MetType.Caption,
        color = c.textSecondary
    )
}

@Composable
private fun WeekSessionCard(nav: NavHostController, session: SessionDto, isToday: Boolean) {
    val c = Met.colors

    Column(
        Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isToday) c.accentSubtle else c.surface)
            .border(
                1.dp,
                if (isToday) c.accentStrong else c.border,
                RoundedCornerShape(16.dp)
            )
            .clickable { nav.navigate(Routes.lectureDetail(session.id)) }
            .padding(12.dp)
    ) {
        Text(
            Formats.clockTime(session.startTime),
            style = MetType.Meta,
            color = if (isToday) c.accentStrong else c.textPrimary
        )

        Spacer(Modifier.height(2.dp))

        Text(
            session.courseName,
            style = MetType.RowTitle.copy(fontSize = 13.sp),
            color = c.textPrimary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(2.dp))

        Text(
            "${session.courseCode} · ${sessionTypeLabel(session)}",
            style = MetType.Meta,
            color = c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
