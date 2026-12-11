package com.met.meteor.ui.pushed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.met.meteor.data.AchievementDto
import com.met.meteor.data.Mock
import com.met.meteor.data.Formats
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.common.RowChevron
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AchievementsScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()

    var achievements by remember { mutableStateOf<List<AchievementDto>>(emptyList()) }

    fun load() {
        val userId = Mock.userId ?: return

        scope.launch {
            achievements = Mock
                .studentAchievements(userId)
                .sortedByDescending { it.awardedOn }
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Achievements",
        onBack = { nav.popBackStack() }
    ) {
                val colors = Met.colors

                Text(
                    "${achievements.size} earned",
                    style = MetType.Caption,
                    color = colors.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.headingToContent))

                if (achievements.isEmpty()) {
                    EmptyErrorBlock(
                        title = "No achievements yet",
                        message = "Achievements are earned automatically.",
                        icon = Icons.Outlined.MilitaryTech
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
                        achievements.forEachIndexed { index, achievement ->
                            if (index > 0) HorizontalDivider(
                                Modifier.padding(horizontal = 2.dp),
                                color = colors.border
                            )

                            AchievementRow(achievement)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "Achievements are earned automatically. Badges come from staff.",
                    style = MetType.Caption,
                    color = colors.textSecondary
                )
    }
}

@Composable
private fun AchievementRow(achievement: AchievementDto) {
    val colors = Met.colors

    var line = achievement.title

    if (achievement.courseCode != null && !line.contains(achievement.courseCode)) {
        line += " · ${achievement.courseCode}${achievement.courseName?.let { " $it" } ?: ""}"
    }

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
                Icons.Outlined.MilitaryTech,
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
                "Earned ${awardedDate(achievement.awardedOn)}",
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

@Composable
private fun awardedDate(date: String): String = runCatching {
    val d = LocalDate.parse(date.take(10))
    "${d.dayOfMonth} ${Formats.monthName(d.monthValue).take(3)} ${d.year}"
}.getOrDefault(date)
