package com.met.meteor.ui.student

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Grading
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.AttendanceDayDto
import com.met.meteor.data.ProfileDto
import com.met.meteor.ui.Routes
import com.met.meteor.ui.common.MetAppearanceSegmented
import com.met.meteor.ui.common.MetButton
import com.met.meteor.ui.common.MetButtonKind
import com.met.meteor.ui.common.MetConfirmDialog
import com.met.meteor.ui.common.MetPhotoAvatar
import com.met.meteor.ui.common.MetAvatar
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.tasks.queryPickedFile
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_PHOTO_BYTES = 5L * 1024 * 1024

private data class PickedPhoto(val uri: Uri, val name: String, val mime: String?, val sizeBytes: Long)

private fun attendancePercent(days: List<AttendanceDayDto>): Int? {
    val attended = days.sumOf { it.attendedCount }
    val total = days.sumOf { it.attendedCount + it.missedCount }

    return if (total > 0) (attended * 100.0 / total).toInt() else null
}

@Composable
private fun gpaText(gpa: Double): String = String.format(java.util.Locale.US, "%.2f", gpa)

@Composable
fun ProfileScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val appearance by Mock.appearance.collectAsState()
    var showSignOutDialog by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var pickedPhoto by remember { mutableStateOf<PickedPhoto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var profile by remember { mutableStateOf<ProfileDto?>(null) }
    var unreadCount by remember { mutableStateOf(0) }
    var attendance by remember { mutableStateOf<Int?>(null) }

    fun showMsg(text: String) {
        scope.launch { snackbar.showSnackbar(text) }
    }

    fun load() {
        scope.launch {
            loading = true
            profile = Mock.me()
            unreadCount = Mock.unreadCount()
            attendance = attendancePercent(Mock.attendance())
            loading = false
        }
    }

    fun signOut() {
        Mock.logout()
    }

    fun onPhotoPicked(context: Context, uri: Uri?) {
        if (uri == null) return

        val info = queryPickedFile(context, uri)

        if (info == null) {
            showMsg("Could not read that file.")

            return
        }

        val mime = try {
            context.contentResolver.getType(uri)
        } catch (_: Exception) {
            null
        }

        if (mime != null && !mime.startsWith("image/")) {
            showMsg("Choose a JPG or PNG image.")

            return
        }

        if (info.second > MAX_PHOTO_BYTES) {
            showMsg("Choose a photo under 5 MB.")

            return
        }

        pickedPhoto = PickedPhoto(
            uri,
            info.first,
            mime,
            info.second
        )
    }

    fun confirmPhotoUpload() {
        val picked = pickedPhoto ?: return

        scope.launch {
            uploading = true

            val bytes = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(picked.uri)?.use { it.readBytes() }
                }
            }.getOrNull()

            if (bytes == null) {
                showMsg("Could not read that file.")
            } else {
                Mock.uploadPhoto(bytes)
                pickedPhoto = null
                showMsg("Photo updated.")
                load()
            }

            uploading = false
        }
    }

    LaunchedEffect(Unit) { if (profile == null) load() }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        onPhotoPicked(context, uri)
    }

    PageScaffold(
        title = "Profile",
        subtitle = "Account · settings · preferences",
        snackbarHostState = snackbar,
        topRight = {
            val p = profile

            if (p != null) {
                MetPhotoAvatar(
                    id = p.id,
                    name = p.fullName,
                    size = 40
                )
            } else {
                MetAvatar(
                    name = "?",
                    size = 40,
                    filled = true
                )
            }
        }
    ) {
        when {
            loading -> Unit
            else -> {
                val p = profile

                if (p != null) {
                    ProfileContent(
                        profile = p,
                        attendance = attendance,
                        unreadCount = unreadCount,
                        appearance = appearance,
                        onAppearance = Mock::setAppearance,
                        onOpen = { route -> nav.navigate(route) },
                        onPickPhoto = { pickPhoto.launch("image/*") },
                        onSignOut = { showSignOutDialog = true }
                    )
                }
            }
        }
    }

    if (showSignOutDialog) {
        MetConfirmDialog(
            title = "Sign out",
            body = "You'll need to sign in again to use the app.",
            confirmText = "Sign out",
            onConfirm = {
                showSignOutDialog = false
                signOut()
            },
            onDismiss = { showSignOutDialog = false },
            destructive = true
        )
    }

    pickedPhoto?.let {
        MetConfirmDialog(
            title = "Change profile photo?",
            body = "Your new photo will replace the current one across the app.",
            confirmText = "Upload",
            confirmIcon = Icons.Outlined.FileUpload,
            loading = uploading,
            onConfirm = { confirmPhotoUpload() },
            onDismiss = { if (!uploading) pickedPhoto = null }
        )
    }
}

@Composable
private fun ProfileContent(
    profile: ProfileDto,
    attendance: Int?,
    unreadCount: Int,
    appearance: String,
    onAppearance: (String) -> Unit,
    onOpen: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onSignOut: () -> Unit
) {
    val c = Met.colors

    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MetPhotoAvatar(
                    id = profile.id,
                    name = profile.fullName,
                    size = 72
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        profile.fullName,
                        style = MetType.ScreenTitle,
                        color = c.textPrimary,
                        maxLines = 2
                    )

                    val line1 = listOfNotNull(profile.levelLabel, "Student").joinToString(" · ")

                    Text(
                        line1,
                        style = MetType.Caption,
                        color = c.textSecondary
                    )

                    profile.studentId?.let {
                        Text(
                            "Student ID $it",
                            style = MetType.Caption,
                            color = c.textSecondary
                        )
                    }
                }
            }

            val stats = listOfNotNull(
                profile.gpa?.let { Stat("GPA", gpaText(it)) },
                attendance?.let { Stat("Attendance", "$it%") },
                profile.currentStreak?.let { Stat("Streak", it.toString()) }
            )

            if (stats.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))

                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    stats.forEachIndexed { i, stat ->
                        if (i > 0) {
                            Box(
                                Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(c.border)
                            )
                        }

                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(
                                stat.value,
                                style = MetType.NumericMedium,
                                color = c.textPrimary
                            )

                            Spacer(Modifier.height(2.dp))

                            Text(
                                stat.label,
                                style = MetType.Meta,
                                color = c.textSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "PROFILE PHOTO",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        PhotoDropRow(onClick = onPickPhoto)

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "ACADEMICS",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            MenuRow(
                "Marks",
                Icons.AutoMirrored.Outlined.Grading
            ) {
                onOpen(Routes.MARKS)
            }

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            MenuRow(
                "Courses",
                Icons.Outlined.School
            ) {
                onOpen(Routes.COURSES)
            }

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            MenuRow(
                "Badges & achievements",
                Icons.Outlined.WorkspacePremium
            ) {
                onOpen(Routes.BADGES)
            }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "COMMUNITY",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            MenuRow(
                "Find students",
                Icons.Outlined.Search
            ) {
                onOpen(Routes.STUDENT_SEARCH)
            }

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            MenuRow(
                label = "Notifications",
                icon = Icons.Outlined.Notifications,
                trailingCount = unreadCount.takeIf { it > 0 },
                onClick = { onOpen(Routes.NOTIFICATIONS) }
            )

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            MenuRow(
                "Leaderboard",
                Icons.Outlined.Leaderboard
            ) {
                onOpen(Routes.LEADERBOARD)
            }
        }

        Spacer(Modifier.height(MetSpacing.sectionGap))

        Text(
            "SETTINGS",
            style = MetType.SectionLabel,
            color = c.textSecondary
        )

        Spacer(Modifier.height(MetSpacing.headingToContent))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(8.dp)
        ) {
            MenuRow(
                "Edit profile",
                Icons.Outlined.Person
            ) {
                onOpen(Routes.EDIT_PROFILE)
            }

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            MenuRow(
                "Preview my public profile",
                Icons.Outlined.Visibility
            ) {
                onOpen(Routes.publicProfile(profile.id))
            }

            HorizontalDivider(Modifier.padding(horizontal = 2.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.DarkMode,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(16.dp))

                Column {
                    Text(
                        "Appearance",
                        style = MetType.RowTitle,
                        color = c.textPrimary
                    )

                    Text(
                        "Choose light or dark — your call",
                        style = MetType.Caption,
                        color = c.textSecondary
                    )
                }
            }

            MetAppearanceSegmented(
                appearance,
                onAppearance
            )
        }

        Spacer(Modifier.height(16.dp))

        MetButton(
            "Sign out",
            onSignOut,
            kind = MetButtonKind.Destructive
        )
    }
}

private data class Stat(val label: String, val value: String)

@Composable
private fun PhotoDropRow(onClick: () -> Unit) {
    val c = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.surfaceSecondary)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.FileUpload,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                "Change profile photo",
                style = MetType.RowTitle,
                color = c.textPrimary,
                maxLines = 1
            )

            Text(
                "JPG or PNG · up to 5 MB",
                style = MetType.Caption,
                color = c.textSecondary,
                maxLines = 1
            )
        }

        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Met.colors.textTertiary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MenuRow(label: String, icon: ImageVector, trailingCount: Int? = null, onClick: () -> Unit) {
    val colors = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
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
            label,
            style = MetType.RowTitle,
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        if (trailingCount != null) {
            Text(
                trailingCount.toString(),
                style = MetType.NumericDefault,
                color = colors.textPrimary
            )

            Spacer(Modifier.width(12.dp))
        }

        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(16.dp)
        )
    }
}

