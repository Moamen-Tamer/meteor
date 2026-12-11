package com.met.meteor.ui.students

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.StudentSummaryDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.MetPhotoAvatar
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.common.RowChevron
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun StudentSearchScreen(nav: NavHostController) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<StudentSummaryDto>?>(null) }

    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = null

            return@LaunchedEffect
        }

        delay(300.milliseconds)

        results = Mock.searchStudents(query.trim())
    }

    PageScaffold(title = "", onBack = { nav.popBackStack() }) {
        val c = Met.colors
        val interaction = remember { MutableInteractionSource() }
        val focused by interaction.collectIsFocusedAsState()

        Box(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(c.surface)
                .border(
                    if (focused) 2.dp else 1.dp,
                    if (focused) c.focus else c.border,
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null,
                    tint = c.textTertiary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(10.dp))

                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MetType.BodyDefault.copy(color = c.textPrimary),
                    interactionSource = interaction,
                    cursorBrush = SolidColor(c.focus)
                )

                if (query.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))

                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(c.surfaceSecondary)
                            .clickable { query = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = c.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Search by full name or exact student ID.",
            style = MetType.Caption,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        val r = results

        if (r == null) {
            EmptyErrorBlock(
                title = "Search to open a student",
                message = "Search by full name or exact student ID.",
                icon = Icons.Outlined.Search
            )
        } else if (r.isEmpty()) {
            EmptyErrorBlock(
                title = "No students found",
                message = "Check the spelling or try the exact student ID.",
                icon = Icons.Outlined.Search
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
                r.forEachIndexed { index, student ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

                    StudentRow(student) {
                        nav.navigate(
                            Routes.publicProfile(
                                student.id
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentRow(
    student: StudentSummaryDto,
    onClick: () -> Unit
) {
    val c = Met.colors

    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MetPhotoAvatar(
            id = student.id,
            name = student.fullName,
            size = 40,
            filled = false
        )

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                student.fullName,
                style = MetType.RowTitle,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val subtitle = listOfNotNull(
                student.levelLabel,
                student.studentId?.let { "ID $it" }
            ).joinToString(" · ")

            if (subtitle.isNotBlank()) {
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

        RowChevron()
    }
}
