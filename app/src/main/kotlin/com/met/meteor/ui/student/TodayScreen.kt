package com.met.meteor.ui.student

import com.met.meteor.data.MockClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.*
import com.met.meteor.ui.*
import com.met.meteor.ui.common.*
import com.met.meteor.ui.theme.*
import kotlinx.coroutines.launch

private fun timeGreeting() = when (MockClock.time().hour) {
    in 0..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

internal fun sessionTypeLabel(s: SessionDto) = if (s.sessionType != "class") "Lecture" else if (s.groupNumbers.orEmpty().isEmpty()) "Class" else "Class " + s.groupNumbers!!.joinToString(" · ") { "%02d".format(it) }

private fun sessionSubtitle(s: SessionDto) = listOfNotNull(s.courseCode, sessionTypeLabel(s), s.location, s.staffName).joinToString(" · ")

@Composable
private fun minutesUntil(sec: Long?) = (((sec ?: 0L) + 59L) / 60L).coerceAtLeast(1L)

@Composable
fun TodayScreen(
    nav: NavHostController,
    onSwitchTab: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val todayStr = remember { MockClock.dateString() }
    var loading by remember { mutableStateOf(true) }
    var home by remember { mutableStateOf<HomeDto?>(null) }
    var name by remember { mutableStateOf<String?>(null) }
    var nextFuture by remember { mutableStateOf<SessionDto?>(null) }
    var unread by remember { mutableIntStateOf(0) }

    fun load() {
        scope.launch {
            loading = true

            val h = Mock.home()
            val n = Mock.me().fullName.trim().substringBefore(" ").ifBlank { null }
            val sessions = Mock.timetable()
            val unreadCount = Mock.unreadCount()

            home = h
            name = n
            unread = unreadCount
            nextFuture = sessions.filter { it.dayOfWeek != h.dayOfWeek }.minWithOrNull(compareBy({ (it.dayOfWeek - h.dayOfWeek + 7) % 7 }, { it.startTime }))
            loading = false
        }
    }

    LaunchedEffect(Unit) { if (home == null) load() }

    PageScaffold(
        title = timeGreeting() + (name?.let { ", $it" } ?: ""),
        subtitle = Formats.prettyDate(home?.date ?: todayStr),
        topRight = {
            Icon(
                Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = Met.colors.textSecondary,
                modifier = Modifier.size(40.dp).clickable { nav.navigate(Routes.NOTIFICATIONS) }
            )
        }
    ) {
        when {
            loading -> Text(
                "Loading...",
                modifier = Modifier.padding(20.dp),
                style = MetType.BodyDefault
            )
            else -> {
                val h = home
                if (h != null) TodayContent(
                    nav,
                    h,
                    nextFuture,
                    onSwitchTab
                )
            }
        }
    }
}

@Composable
private fun TodayContent(nav: NavHostController, home: HomeDto, nextFuture: SessionDto?, onSwitchTab: (Int) -> Unit) {
    val next = home.nextSession
    val ongoing = next != null && next.status == "ongoing"

    Column {
        when {
            home.restDay || home.todaySessions.isEmpty() -> HeroTextCard(
                "A free day",
                "No lectures today. Rest days don't break your streak."
            )
            next == null -> HeroTextCard(
                "All done for today",
                nextFuture?.let { "Next session on ${Formats.dayName(it.dayOfWeek)} at ${Formats.clockTime(it.startTime)}: ${it.courseName} · ${sessionTypeLabel(it)}." }
            )
            else -> HeroSessionCard(
                next,
                ongoing
            )
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        val later = home.todaySessions.filter { it.id != next?.id }.sortedBy { it.startTime }

        if (later.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "LATER TODAY",
                    style = MetType.SectionLabel,
                    color = Met.colors.textSecondary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    if (later.size == 1) "1 session" else "${later.size} sessions",
                    style = MetType.Caption,
                    color = Met.colors.textSecondary
                )
            }

            Spacer(Modifier.height(MetSpacing.headingToContent))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Met.colors.surface)
                    .border(1.dp, Met.colors.border, RoundedCornerShape(24.dp))
                    .padding(8.dp)
            ) {
                later.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 10.dp))

                    LaterSessionRow(
                        nav,
                        s
                    )
                }
            }

            Spacer(Modifier.height(MetSpacing.sectionGap))
        }

        home.streak?.let {
            Spacer(Modifier.height(MetSpacing.sectionGap))

            StreakCard(
                it,
                onClick = { onSwitchTab(2) }
            )
        }
    }
}

private data class Tier(val icon: ImageVector, val iconColor: Color, val circle: Color, val label: String)

@Composable
private fun tier(current: Int) = when {
    current <= 0 -> Tier(Icons.Outlined.AcUnit, Color(0xFF8A8178), Color(0xFFEEEAE1), "streak broken")
    current < 14 -> Tier(Icons.Outlined.LocalFireDepartment, Color(0xFFCE6330), Color(0xFFF8E0CE), "day streak")
    current < 28 -> Tier(Icons.Outlined.LocalFireDepartment, Color(0xFF7A4519), Color(0xFFF0C98B), "day streak")
    current < 60 -> Tier(Icons.Outlined.LocalFireDepartment, Color(0xFFC22E1F), Color(0xFFF3D3CB), "day streak")
    else -> Tier(Icons.Outlined.AutoAwesome, Color(0xFFA34A17), Color(0xFFFBF0E3), "day streak")
}

@Composable
private fun StreakCard(streak: StreakDto, onClick: () -> Unit) {
    val t = tier(streak.currentStreak)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFF3E2CE), Color(0xFFFFFDFA))))
            .border(1.dp, Color(0xFFE2DDD4), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(t.circle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                t.icon,
                contentDescription = null,
                tint = t.iconColor,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.width(16.dp))

        Column {
            Row {
                Text(
                    "${streak.currentStreak}",
                    style = MetType.NumericXL,
                    color = Color(0xFF4A3524),
                    modifier = Modifier.alignByBaseline()
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    t.label,
                    style = MetType.RowTitle,
                    color = Color(0xFF8A8178),
                    modifier = Modifier.alignByBaseline()
                )
            }

            Spacer(Modifier.height(2.dp))

            Text(
                "Longest: ${streak.longestStreak} days",
                style = MetType.Caption,
                color = Color(0xFF8A8178)
            )
        }

        Spacer(Modifier.weight(1f))

        RowChevron()
    }
}

@Composable
private fun HeroSessionCard(session: SessionDto, ongoing: Boolean) {
    val c = Met.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (ongoing) "On now · ends ${Formats.clockTime(session.endTime)}" else "Starts in ${minutesUntil(session.startsInSeconds)} min",
                style = MetType.ChipLabel,
                color = if (ongoing) c.success else c.accentStrong
            )

            Spacer(Modifier.weight(1f))

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = c.textTertiary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            session.courseName,
            style = MetType.Hero,
            color = c.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(4.dp))

        Text(
            "${session.courseCode} · ${sessionTypeLabel(session)}",
            style = MetType.BodyLarge,
            color = c.textSecondary
        )

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(Modifier.padding(horizontal = 16.dp))

        Spacer(Modifier.height(16.dp))

        HeroRow(
            icon = Icons.Outlined.Schedule,
            text = Formats.timeRange(
                session.startTime,
                session.endTime
            ),
            mono = true
        )

        session.location?.let { HeroRow(
            icon = Icons.Outlined.LocationOn,
            text = it
        ) }

        session.staffName?.let { HeroRow(
            icon = Icons.Outlined.Person,
            text = it
        ) }
    }
}

@Composable
private fun HeroTextCard(title: String, body: String?) {
    val c = Met.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Text(
            title,
            style = MetType.Hero,
            color = c.textPrimary
        )

        body?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                it,
                style = MetType.BodyLarge,
                color = c.textSecondary
            ) }
    }
}

@Composable
private fun HeroRow(icon: ImageVector, text: String, mono: Boolean = false) {
    val c = Met.colors

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text,
            style = if (mono) MetType.NumericDefault else MetType.BodyLarge,
            color = c.textPrimary
        )
    }
}

@Composable
private fun LaterSessionRow(nav: NavHostController, session: SessionDto) {
    val c = Met.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { nav.navigate(Routes.lectureDetail(session.id)) }
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(56.dp)) {
                Text(
                    Formats.clockTime(session.startTime),
                    style = MetType.NumericDefault,
                    color = c.textPrimary
                )

                Text(
                    Formats.clockTime(session.endTime),
                    style = MetType.Caption,
                    color = c.textSecondary
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    session.courseName,
                    style = MetType.RowTitle,
                    color = c.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    sessionSubtitle(session),
                    style = MetType.Caption,
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            when (session.status) {
                "ongoing" -> Text(
                    "On now",
                    style = MetType.ChipLabel,
                    color = c.success
                )
                "upcoming" -> Text(
                    "In ${minutesUntil(session.startsInSeconds)} min",
                    style = MetType.ChipLabel,
                    color = c.accentStrong
                )
                else -> Text(
                    "",
                    style = MetType.ChipLabel,
                    color = c.textSecondary
                )
            }
        }
    }
}
