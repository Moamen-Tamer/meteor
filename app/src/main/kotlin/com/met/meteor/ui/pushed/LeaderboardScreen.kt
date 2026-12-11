package com.met.meteor.ui.pushed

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.LeaderboardEntryDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetPhotoAvatar
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LeaderboardScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    val currentUserId = Mock.userId
    var board by remember { mutableStateOf("streak") }
    var level by remember { mutableStateOf<Int?>(null) }
    var entries by remember { mutableStateOf<List<LeaderboardEntryDto>>(emptyList()) }

    fun fetch() {
        scope.launch {
            entries = if (board == "gpa") {
                Mock.gpaLeaderboard(level = level)
            } else {
                Mock.streakLeaderboard(level = level)
            }
        }
    }

    fun selectBoard(newBoard: String) {
        if (board == newBoard) return

        board = newBoard
        fetch()
    }

    fun selectLevel(newLevel: Int?) {
        if (level == newLevel) return

        level = newLevel
        fetch()
    }

    LaunchedEffect(Unit) { fetch() }

    PageScaffold(
        title = "Leaderboard",
        onBack = { nav.popBackStack() }
    ) {
        val c = Met.colors

        Row {
            SelectableChip(
                "Streak",
                selected = board == "streak"
            ) {
                selectBoard("streak")
            }

            Spacer(Modifier.width(8.dp))

            SelectableChip(
                "GPA",
                selected = board == "gpa"
            ) {
                selectBoard("gpa")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableChip(
                "All",
                selected = level == null
            ) {
                selectLevel(null)
            }

            (1..4).forEach { lv ->
                SelectableChip(
                    "Lv $lv",
                    selected = level == lv
                ) {
                    selectLevel(lv)
                }
            }
        }

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Text(
            if (board == "gpa") "Ranked by GPA" else "Ranked by current streak",
            style = MetType.Caption,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        if (entries.isEmpty()) {
            EmptyErrorBlock(
                title = "Nobody on the leaderboard yet",
                message = if (board == "gpa") {
                    "GPAs appear here once students publish theirs."
                } else {
                    "Streaks appear here once students start attending."
                },
                icon = Icons.Outlined.Leaderboard
            )
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(24.dp))
                    .padding(8.dp)
            ) {
                entries.forEachIndexed { index, entry ->
                    if (index > 0) HorizontalDivider(
                        Modifier.padding(horizontal = 2.dp),
                        color = c.border
                    )

                    LeaderboardRow(
                        board,
                        entry,
                        isMe = entry.id == currentUserId,
                        isPodium = entry.rank <= 3
                    ) {
                        nav.navigate(Routes.publicProfile(entry.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = Met.colors

    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) c.accentSubtle else c.surfaceSecondary)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            style = MetType.ChipLabel,
            color = if (selected) c.accentStrong else c.textPrimary
        )
    }
}

@Composable
private fun LeaderboardRow(
    board: String,
    entry: LeaderboardEntryDto,
    isMe: Boolean,
    isPodium: Boolean,
    onOpen: () -> Unit
) {
    val c = Met.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    isMe -> c.accentSubtle
                    isPodium -> c.accentSubtle.copy(alpha = 0.45f)
                    else -> Color.Transparent
                }
            )
    ) {
        val level = entry.levelLabel ?: entry.level?.let { "Level $it" }

        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onOpen)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPodium) {
                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(podiumColor(entry.rank))
                        .border(1.dp, c.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        entry.rank.toString(),
                        style = MetType.ChipLabel.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            } else {
                Text(
                    entry.rank.toString(),
                    style = MetType.NumericDefault,
                    color = c.textSecondary,
                    modifier = Modifier
                        .width(28.dp)
                        .padding(start = 6.dp)
                )

                Spacer(Modifier.width(6.dp))
            }

            Spacer(Modifier.width(12.dp))

            MetPhotoAvatar(
                id = entry.id,
                name = entry.fullName,
                size = 40,
                filled = isPodium
            )

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    entry.fullName,
                    style = MetType.RowTitle,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val subtitle = if (isMe) {
                    level?.let { "$it · You" } ?: "You"
                } else {
                    level
                }

                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subtitle,
                        style = MetType.Caption,
                        color = c.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Text(
                if (board == "gpa") {
                    entry.gpa?.let { String.format(Locale.US, "%.2f", it) } ?: "—"
                } else {
                    "${entry.currentStreak} days"
                },
                style = if (isPodium) MetType.NumericLarge else MetType.NumericDefault,
                color = c.textPrimary
            )
        }
    }
}

private fun podiumColor(rank: Int): Color = when (rank) {
    1 -> Color(0xFFE3B341)
    2 -> Color(0xFFA8B0BB)
    else -> Color(0xFFC08253)
}
