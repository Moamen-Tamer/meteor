package com.met.meteor.ui.pushed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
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
import com.met.meteor.data.CourseDto
import com.met.meteor.ui.common.EmptyErrorBlock
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch

@Composable
fun CoursesScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()

    var courses by remember { mutableStateOf<List<CourseDto>>(emptyList()) }

    fun load() {
        scope.launch {
            courses = Mock.myCourses()
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Courses",
        onBack = { nav.popBackStack() }
    ) {
        when {
            courses.isEmpty() -> EmptyErrorBlock(
                title = "No courses",
                message = "You're not enrolled in any courses yet.",
                icon = Icons.Outlined.School
            )
            else -> {
                val c = Met.colors

                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(c.surface)
                        .border(1.dp, c.border, RoundedCornerShape(24.dp))
                        .padding(8.dp)
                ) {
                    courses.forEachIndexed { index, course ->
                        if (index > 0) HorizontalDivider(
                            Modifier.padding(horizontal = 2.dp),
                            color = c.border
                        )

                        CourseRow(course)
                    }
                }
            }
        }

    }
}

@Composable
private fun CourseRow(course: CourseDto) {
    val c = Met.colors

    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                course.name,
                style = MetType.RowTitle,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(2.dp))

            Text(
                listOfNotNull(
                    course.code,
                    course.level.takeIf { it > 0 }?.let { "Level $it" }
                ).joinToString(" · "),
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            course.groupNumber?.let {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(c.surfaceSecondary)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Group $it",
                        style = MetType.ChipLabel,
                        color = c.textPrimary
                    )
                }

                Spacer(Modifier.width(8.dp))
            }

            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (course.isElective) c.accentSubtle else c.surfaceSecondary)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    if (course.isElective) "Elective" else "Core",
                    style = MetType.ChipLabel,
                    color = if (course.isElective) c.accentStrong else c.textPrimary
                )
            }
        }
    }
}
