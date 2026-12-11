package com.met.meteor.ui.pushed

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.BadgeDto
import com.met.meteor.data.Formats
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.common.RowChevron
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun BadgesScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()

    var badges by remember { mutableStateOf<List<BadgeDto>>(emptyList()) }

    fun load() {
        val userId = Mock.userId ?: return

        scope.launch {
            badges = Mock.studentBadges(userId).sortedByDescending { it.grantedAt }
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Badges",
        onBack = { nav.popBackStack() }
    ) {
        val colors = Met.colors

        Text(
            "${badges.size} awarded, newest first",
            style = MetType.Caption,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        if (badges.isEmpty()) {
            EmptyErrorBlock(
                title = "No badges yet",
                message = "Badges are awarded by your professors and TAs.",
                icon = Icons.Outlined.WorkspacePremium
            )
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                    .padding(8.dp)
            ) {
                badges.forEachIndexed { index, badge ->
                    if (index > 0) HorizontalDivider(
                        Modifier.padding(horizontal = 2.dp),
                        color = colors.border
                    )

                    BadgeRow(badge)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Badges are awarded by your professors and TAs.",
            style = MetType.Caption,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(16.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { nav.navigate(Routes.ACHIEVEMENTS) }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.MilitaryTech,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(16.dp))

            Text(
                "Achievements",
                style = MetType.RowTitle,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )

            RowChevron()
        }
    }
}

@Composable
private fun BadgeRow(badge: BadgeDto) {
    val colors = Met.colors
    val line = listOfNotNull(
        badge.courseName,
        sessionLabel(badge.sessionType)
    )
        .joinToString(" · ")
        .ifEmpty { badge.title }
    val granter = badge.grantedByName
    val awarded = "Awarded ${awardedDate(badge.grantedAt)}" +
        (granter?.let { " · $it" } ?: "")

    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.accentSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.WorkspacePremium,
                contentDescription = null,
                tint = colors.accentStrong,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                line,
                style = MetType.RowTitle,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(2.dp))

            Text(
                awarded,
                style = MetType.Caption,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))

        RowChevron()
    }
}

private fun sessionLabel(sessionType: String?): String? = sessionType
    ?.replaceFirstChar { it.uppercaseChar() }
    ?.takeIf { it.isNotBlank() }

@Composable
private fun awardedDate(date: String): String = runCatching {
    val d = LocalDate.parse(date.take(10))
    "${d.dayOfMonth} ${Formats.monthName(d.monthValue).take(3)} ${d.year}"
}.getOrDefault(date)
