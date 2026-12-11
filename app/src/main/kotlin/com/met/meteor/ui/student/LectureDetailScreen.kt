package com.met.meteor.ui.student

import com.met.meteor.data.MockClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.Formats
import com.met.meteor.data.SessionDto
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch

@Composable
fun LectureDetailScreen(nav: NavHostController, sessionId: String) {
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var session by remember { mutableStateOf<SessionDto?>(null) }

    fun load() {
        scope.launch {
            val found = Mock.timetable().firstOrNull { it.id == sessionId }

            if (found == null) error = "It may no longer be on your timetable."
            else session = found
        }
    }

    LaunchedEffect(sessionId) { load() }

    PageScaffold(
        title = session?.courseName ?: "Lecture",
        onBack = { nav.popBackStack() }
    ) {
        if (error != null) {
            EmptyErrorBlock(
                title = "We couldn't load this lecture.",
                message = error ?: "",
                icon = Icons.Outlined.Error,
                actionText = "Try again",
                onAction = { load() }
            )
        } else {
            val s = session

            if (s != null) LectureContent(s)
        }
    }
}

@Composable
private fun LectureContent(session: SessionDto) {
    val colors = Met.colors
    val today = remember { MockClock.dateString() }
    val sessionDate = Formats.addDays(
        Formats.weekStartSaturday(
            today
        ),
        session.dayOfWeek
    )

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.accentSubtle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    sessionTypeLabel(session),
                    style = MetType.ChipLabel,
                    color = colors.accentStrong
                )
            }

            if (session.status == "ongoing") {
                Spacer(Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.successSubtle)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Outlined.PlayCircle,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        "On now",
                        style = MetType.ChipLabel,
                        color = colors.success
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            Formats.prettyDate(sessionDate),
            style = MetType.BodyLarge,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(Modifier.padding(horizontal = 16.dp))

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Text(
            "This lecture",
            style = MetType.SectionLabel,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(4.dp))

        val rows = buildList {
            add(Icons.Outlined.Schedule to Formats.timeRange(session.startTime, session.endTime))
            session.location?.let { add(Icons.Outlined.LocationOn to it) }
            session.staffName?.let { add(Icons.Outlined.Person to it) }
        }

        rows.forEachIndexed { index, row ->
            val (icon, text) = row

            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Text(
                    text,
                    style = if (index == 0) MetType.NumericDefault else MetType.BodyLarge,
                    color = colors.textPrimary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "${session.courseCode} · ${sessionTypeLabel(session)}",
            style = MetType.Caption,
            color = colors.textSecondary
        )
    }
}
