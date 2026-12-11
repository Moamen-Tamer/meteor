package com.met.meteor.ui.pushed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.GradeDto
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MarksScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    var grades by remember { mutableStateOf<List<GradeDto>>(emptyList()) }
    var averageText by remember { mutableStateOf("0%") }

    fun load() {
        scope.launch {
            grades = Mock.midtermGrades()

            val totalScore = grades.sumOf { it.score }
            val totalMax = grades.sumOf { it.maxScore }
            val average = if (totalMax > 0.0) totalScore / totalMax * 100.0 else 0.0

            averageText = percentText(average)
        }
    }

    LaunchedEffect(Unit) { load() }

    PageScaffold(
        title = "Marks",
        onBack = { nav.popBackStack() }
    ) {
                val colors = Met.colors

                Text(
                    averageText,
                    style = MetType.NumericXL,
                    color = colors.textPrimary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Midterm average · ${grades.size} " +
                        if (grades.size == 1) "course" else "courses",
                    style = MetType.Caption,
                    color = colors.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.sectionGap))

                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                        .padding(8.dp)
                ) {
                    grades.forEachIndexed { index, grade ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = colors.border)
                        MarkRow(grade)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "Midterm scores only. Final grades come from the registrar.",
                    style = MetType.Caption,
                    color = colors.textSecondary
                )
    }
}

@Composable
private fun MarkRow(grade: GradeDto) {
    val colors = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                grade.courseCode ?: "",
                style = MetType.Caption,
                color = colors.textSecondary
            )

            Text(
                grade.courseName ?: "",
                style = MetType.RowTitle,
                color = colors.textPrimary
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            "${scoreText(grade.score)} / ${scoreText(grade.maxScore)}",
            style = MetType.NumericDefault,
            color = colors.textPrimary
        )

        grade.letter?.let { letter ->
            Spacer(Modifier.width(12.dp))

            Text(
                letter,
                style = MetType.LabelDefault,
                color = colors.textPrimary
            )
        }
    }
}


private fun scoreText(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)

private fun percentText(value: Double): String =
    if (value % 1.0 == 0.0) "${value.toInt()}%" else String.format(Locale.US, "%.1f%%", value)
