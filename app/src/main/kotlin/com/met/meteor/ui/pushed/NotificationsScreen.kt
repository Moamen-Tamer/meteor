package com.met.meteor.ui.pushed

import com.met.meteor.data.MockClock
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.Formats
import com.met.meteor.data.NotificationDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }

    fun load() {
        scope.launch {
            val list = Mock.notifications()
            items = list
            list.filter { !it.isRead }.forEach { Mock.markNotificationRead(it.id) }
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Notifications",
        onBack = { nav.popBackStack() }
    ) {
        when {
            items.isEmpty() -> EmptyErrorBlock(
                title = "No notifications",
                message = "New tasks, lectures, badges and announcements will show up here.",
                icon = Icons.Outlined.Notifications
            )
            else -> NotificationGroups(items) { taskId ->
                nav.navigate(Routes.taskDetail(taskId))
            }
        }
    }
}

@Composable
private fun NotificationGroups(
    items: List<NotificationDto>,
    onOpenTask: (String) -> Unit
) {
    val today = MockClock.dateString()
    val todayItems = items.filter { notificationDate(it.createdAt) == today }
    val earlierItems = items.filter { notificationDate(it.createdAt) != today }

    if (todayItems.isNotEmpty()) {
        Text(
            "TODAY",
            style = MetType.SectionLabel,
            color = Met.colors.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        RowsWithDividers(
            todayItems,
            onOpenTask
        )
    }

    if (earlierItems.isNotEmpty()) {
        if (todayItems.isNotEmpty()) Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "EARLIER",
            style = MetType.SectionLabel,
            color = Met.colors.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        RowsWithDividers(
            earlierItems,
            onOpenTask
        )
    }
}

@Composable
private fun RowsWithDividers(rows: List<NotificationDto>, onOpenTask: (String) -> Unit) {
    val c = Met.colors

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .padding(8.dp)
    ) {
        rows.forEachIndexed { index, n ->
            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

            NotificationRow(
                n,
                onOpenTask
            )
        }
    }
}

@Composable
private fun NotificationRow(n: NotificationDto, onOpenTask: (String) -> Unit) {
    val c = Met.colors
    val taskId = n.payload?.get("task_id")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = taskId != null, onClick = { taskId?.let { onOpenTask(it) } })
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!n.isRead) {
            Box(
                modifier = Modifier
                    .size(0.dp)
                    .offset(x = (-4).dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(c.accentStrong)
                )
            }
        }

        Column(Modifier.weight(1f)) {
            Text(
                n.title,
                style = MetType.RowTitle,
                color = c.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(2.dp))

            Text(
                n.body ?: "",
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            notificationTime(n.createdAt),
            style = MetType.Caption,
            color = c.textSecondary
        )
    }
}

private fun notificationDate(createdAt: String): String = createdAt.take(10)

@Composable
private fun notificationTime(createdAt: String): String {
    val today = MockClock.dateString()
    val date = notificationDate(createdAt)

    return if (date == today && createdAt.length >= 16) {
        createdAt.substring(11, 16)
    } else {
        Formats.relativeDay(date, today)
    }
}
