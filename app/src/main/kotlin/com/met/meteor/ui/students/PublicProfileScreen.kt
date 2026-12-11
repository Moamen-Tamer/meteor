package com.met.meteor.ui.students

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.BadgeDto
import com.met.meteor.data.GradeDto
import com.met.meteor.data.ProfileDto
import com.met.meteor.ui.common.MetPhotoAvatar
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.tasks.TaskTimes
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun PublicProfileScreen(nav: NavHostController, studentId: String) {
    val scope = rememberCoroutineScope()

    var profile by remember { mutableStateOf<ProfileDto?>(null) }
    var badges by remember { mutableStateOf<List<BadgeDto>>(emptyList()) }

    fun load() {
        scope.launch {
            profile = Mock.studentProfile(studentId)
            badges = Mock.studentBadges(studentId)
        }
    }

    LaunchedEffect(studentId) { load() }

    val p = profile

    if (p != null) {
        PageScaffold(title = p.fullName, onBack = { nav.popBackStack() }) {
            ProfileContent(p, badges)
        }
    }
}

@Composable
private fun ProfileContent(profile: ProfileDto, badges: List<BadgeDto>) {
    val c = Met.colors

    MetPhotoAvatar(
        id = profile.id,
        name = profile.fullName,
        size = 72
    )

    Spacer(Modifier.height(8.dp))

    listOfNotNull(
        profile.levelLabel,
        profile.studentId?.let { "ID $it" }
    ).joinToString(" · ").takeIf { it.isNotBlank() }?.let { identity ->
        Text(identity, style = MetType.Caption, color = c.textSecondary)
    }

    profile.email?.takeIf { it.isNotBlank() }?.let { email ->
        Spacer(Modifier.height(2.dp))
        Text(email, style = MetType.Caption, color = c.textSecondary)
    }

    Spacer(Modifier.height(MetSpacing.sectionGap))

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Current streak",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "${profile.currentStreak ?: 0}",
                style = MetType.NumericXL,
                color = c.textPrimary
            )

            Text(
                "days",
                style = MetType.Caption,
                color = c.textSecondary
            )
        }

        Box(
            Modifier
                .width(1.dp)
                .height(84.dp)
                .background(c.border)
        )

        Spacer(Modifier.width(24.dp))

        Column(Modifier.weight(1f)) {
            Text(
                "Longest streak",
                style = MetType.Caption,
                color = c.textSecondary
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "${profile.longestStreak ?: 0}",
                style = MetType.NumericXL,
                color = c.textPrimary
            )

            Text(
                "days",
                style = MetType.Caption,
                color = c.textSecondary
            )
        }
    }

    if (!profile.bio.isNullOrBlank()) {
        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "ABOUT",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Text(
            profile.bio,
            style = MetType.BodyDefault,
            color = c.textPrimary
        )
    }

    Spacer(Modifier.height(MetSpacing.sectionGap))

    Text(
        "ACADEMICS",
        style = MetType.SectionLabel,
        color = c.textSecondary
    )

    Spacer(Modifier.height(MetSpacing.headingToContent))

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .padding(8.dp)
    ) {
        if (profile.gpa != null) {
            InfoRow(
                "GPA",
                String.format(
                    Locale.US,
                    "%.2f",
                    profile.gpa
                )
            )
        } else {
            PrivateRow("GPA is private")
        }

        val midterms = profile.midtermGrades
        val showAverage = !midterms.isNullOrEmpty()
        val showLock = midterms == null
        val showDelivered = profile.lastTaskDelivered != null

        if (showAverage || showLock || showDelivered) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)
        if (showAverage) {
            InfoRow(
                "Midterm average",
                String.format(Locale.US, "%.1f", averagePercent(midterms ?: emptyList())) + "%"
            )
        } else if (showLock) {
            PrivateRow("Midterms are private")
        }

        if ((showAverage || showLock) && showDelivered) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

        profile.lastTaskDelivered?.let { delivered ->
            InfoRow(
                "Last delivered",
                TaskTimes.shortDate(delivered.submittedAt) ?: delivered.submittedAt
            )
        }
    }

    val github = profile.githubUrl?.takeIf { it.isNotBlank() }
    val linkedin = profile.linkedinUrl?.takeIf { it.isNotBlank() }
    val featuredUrl = profile.featuredGithubProject?.takeIf { it.isNotBlank() }
    val featuredName = profile.featuredProjectName?.takeIf { it.isNotBlank() }

    if (github != null || linkedin != null || featuredUrl != null || featuredName != null) {
        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "LINKS",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            github?.let { LinkRow("GitHub", linkHandle(it), it) }

            if (github != null && linkedin != null) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

            linkedin?.let { LinkRow(
                "LinkedIn",
                linkHandle(it),
                it
            ) }

            if ((github != null || linkedin != null) && (featuredUrl != null || featuredName != null)) {
                HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)
            }

            if (featuredUrl != null || featuredName != null) {
                FeaturedProjectRow(
                    name = featuredName ?: (featuredUrl?.let { linkHandle(it) } ?: ""),
                    url = featuredUrl
                )
            }
        }
    }

    if (badges.isNotEmpty()) {
        Spacer(Modifier.height(MetSpacing.sectionGap))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "BADGES",
                style = MetType.SectionLabel,
                color = c.textSecondary,
                modifier = Modifier.weight(1f)
            )

            Text(
                "${badges.size} awarded",
                style = MetType.Caption,
                color = c.textSecondary
            )
        }

        Spacer(Modifier.height(MetSpacing.headingToContent))

        var badgesExpanded by remember { mutableStateOf(false) }
        val shownBadges = if (badgesExpanded) badges else badges.take(3)

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            shownBadges.forEachIndexed { index, badge ->
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(c.accentSubtle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            tint = c.accentStrong,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            badgeTitle(badge),
                            style = MetType.RowTitle,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        badgeSubtitle(badge)?.let { subtitle ->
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
                }
            }
            if (!badgesExpanded && badges.size > 3) {
                HorizontalDivider(Modifier.padding(horizontal = 2.dp), color = c.border)

                Box(
                    Modifier
                        .fillMaxWidth()
                        .clickable { badgesExpanded = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        "+${badges.size - 3} more",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val c = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MetType.Caption,
            color = c.textSecondary,
            modifier = Modifier.weight(1f)
        )

        Text(
            value,
            style = MetType.NumericDefault,
            color = c.textPrimary
        )
    }
}

@Composable
private fun PrivateRow(label: String) {
    val c = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Lock,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(16.dp))

        Text(
            label,
            style = MetType.BodyDefault,
            color = c.textSecondary
        )
    }
}

@Composable
private fun LinkRow(title: String, handle: String, url: String) {
    val c = Met.colors
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { openLink(context, url) }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Link,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MetType.RowTitle,
                color = c.textPrimary
            )

            Spacer(Modifier.height(2.dp))

            Text(
                handle,
                style = MetType.BodyDefault,
                color = c.accentStrong
            )
        }
    }
}

@Composable
private fun FeaturedProjectRow(name: String, url: String?) {
    val c = Met.colors
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (url != null) Modifier.clickable { openLink(context, url) } else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Link,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MetType.RowTitle,
                color = c.textPrimary
            )

            url?.let {
                Spacer(Modifier.height(2.dp))

                Text(
                    "Featured project",
                    style = MetType.BodyDefault,
                    color = c.accentStrong
                )
            }
        }
    }
}

private fun badgeTitle(badge: BadgeDto): String {
    val parts = listOfNotNull(
        badge.courseName,
        badge.sessionType?.replaceFirstChar { it.titlecase(Locale.US) }
    )

    return parts.joinToString(" · ").ifBlank { badge.title }
}

private fun badgeSubtitle(badge: BadgeDto): String? {
    val parts = listOfNotNull(
        TaskTimes.postedValue(badge.grantedAt)?.let { "Awarded $it" },
        badge.grantedByName
    )

    return parts.joinToString(" · ").ifBlank { null }
}

private fun averagePercent(grades: List<GradeDto>): Double =
    if (grades.isEmpty()) 0.0
    else grades.sumOf { grade ->
        if (grade.maxScore > 0.0) grade.score / grade.maxScore * 100.0 else 0.0
    } / grades.size

internal fun displayLink(url: String): String = url
    .removePrefix("https://")
    .removePrefix("http://")
    .trimEnd('/')

internal fun linkHandle(url: String): String {
    val withoutScheme = url.trim()
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")

    for (prefix in listOf("github.com/", "linkedin.com/in/")) {
        if (withoutScheme.startsWith(prefix, ignoreCase = true)) {
            return withoutScheme.removePrefix(prefix).trimEnd('/')
        }
    }

    return displayLink(url)
}

internal fun openLink(context: Context, raw: String) {
    val url = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"

    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
