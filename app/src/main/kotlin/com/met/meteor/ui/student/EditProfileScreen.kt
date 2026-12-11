package com.met.meteor.ui.student

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.met.meteor.data.Mock
import com.met.meteor.data.ProfileDto
import com.met.meteor.data.UpdateProfileRequest
import com.met.meteor.ui.common.MetButton
import com.met.meteor.ui.common.MetConfirmDialog
import com.met.meteor.ui.common.MetPhotoAvatar
import com.met.meteor.ui.common.MetSpacing
import com.met.meteor.ui.common.PageScaffold
import com.met.meteor.ui.tasks.queryPickedFile
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_PHOTO_BYTES = 5L * 1024 * 1024

private data class EditPickedPhoto(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long
)

private fun checkPickedPhoto(context: Context, uri: Uri?): Pair<EditPickedPhoto?, String?> {
    if (uri == null) return null to null

    val info = queryPickedFile(context, uri)
        ?: return null to "Could not read that file."
    val mime = try {
        context.contentResolver.getType(uri)
    } catch (_: Exception) {
        null
    }

    if (mime != null && !mime.startsWith("image/")) {
        return null to "Choose a JPG or PNG image."
    }

    if (info.second > MAX_PHOTO_BYTES) {
        return null to "Choose a photo under 5 MB."
    }

    return EditPickedPhoto(
        uri,
        info.first,
        info.second
    ) to null
}

@Composable
fun EditProfileScreen(nav: NavHostController) {
    val c = Met.colors
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var baseline by remember { mutableStateOf<ProfileDto?>(null) }
    var fullName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var githubUrl by remember { mutableStateOf("") }
    var linkedinUrl by remember { mutableStateOf("") }
    var projectName by remember { mutableStateOf("") }
    var projectUrl by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var showGpa by remember { mutableStateOf(false) }
    var showMidterms by remember { mutableStateOf(false) }
    var pendingPhoto by remember { mutableStateOf<EditPickedPhoto?>(null) }
    var uploadingPhoto by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            val profile = Mock.me()
            baseline = profile
            fullName = profile.fullName
            bio = profile.bio ?: ""
            githubUrl = profile.githubUrl ?: ""
            linkedinUrl = profile.linkedinUrl ?: ""
            projectName = profile.featuredProjectName ?: ""
            projectUrl = profile.featuredGithubProject ?: ""
            email = profile.email ?: ""
            showGpa = profile.showGpa
            showMidterms = profile.showMidterms
        }
    }

    fun confirmPhotoUpload() {
        val picked = pendingPhoto ?: return

        scope.launch {
            uploadingPhoto = true
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(picked.uri)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (bytes == null) {
                message = "Could not read that file."
            } else {
                Mock.uploadPhoto(bytes)
                pendingPhoto = null
                message = "Photo updated."
                load()
            }
            uploadingPhoto = false
        }
    }

    fun save() {
        val p = baseline ?: return

        if (saving) return

        scope.launch {
            saving = true
            val emailChanged = email.trim().lowercase() != (p.email ?: "").trim().lowercase()
            val request = UpdateProfileRequest(
                email = if (emailChanged) email.trim() else null,
                bio = bio.trim().ifEmpty { null },
                githubUrl = githubUrl.trim().ifEmpty { null },
                linkedinUrl = linkedinUrl.trim().ifEmpty { null },
                featuredGithubProject = projectUrl.trim().ifEmpty { null },
                featuredProjectName = projectName.trim().ifEmpty { null },
                showGpa = showGpa,
                showMidterms = showMidterms
            )
            baseline = Mock.updateMe(request)
            message = "Profile saved."
            saving = false
        }
    }

    LaunchedEffect(Unit) { load() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            message = null
        }
    }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val (photo, msg) = checkPickedPhoto(context, uri)
        pendingPhoto = photo
        msg?.let { message = it }
    }

    val p = baseline
    val dirty = p != null && (
        fullName.trim() != (p.fullName ?: "").trim() ||
            bio.trim() != (p.bio ?: "").trim() ||
            githubUrl != (p.githubUrl ?: "") ||
            linkedinUrl != (p.linkedinUrl ?: "") ||
            projectName != (p.featuredProjectName ?: "") ||
            projectUrl != (p.featuredGithubProject ?: "") ||
            email.trim().lowercase() != (p.email ?: "").trim().lowercase() ||
            showGpa != p.showGpa ||
            showMidterms != p.showMidterms
    )

    val profile = baseline

    Box(Modifier.fillMaxSize().background(c.background)) {
        PageScaffold(
            title = "Edit profile",
            onBack = { nav.popBackStack() },
            snackbarHostState = snackbarHostState
        ) {
            if (profile != null) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clickable { pickPhoto.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        MetPhotoAvatar(
                            id = profile.id,
                            name = profile.fullName,
                            size = 96
                        )

                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c.accentStrong)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.CameraAlt,
                                contentDescription = "Change photo",
                                tint = c.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Tap to change your photo",
                        style = MetType.Caption,
                        color = c.textSecondary,
                        modifier = Modifier.clickable { pickPhoto.launch("image/*") }
                    )
                }

                Spacer(Modifier.height(MetSpacing.sectionGap))

                FlatField(
                    label = "Full name",
                    value = fullName,
                    onValueChange = { },
                    readOnly = true,
                    helper = "As printed on your registrar record."
                )

                Spacer(Modifier.height(16.dp))

                FlatField(
                    label = "Student ID",
                    value = profile.studentId ?: "",
                    onValueChange = { },
                    readOnly = true
                )

                Spacer(Modifier.height(16.dp))

                FlatField(
                    label = "About",
                    value = bio,
                    onValueChange = { bio = it },
                    helper = "Shown on your public card · ${bio.length} / 2000"
                )

                Spacer(Modifier.height(MetSpacing.sectionGap))

                Text(
                    "LINKS",
                    style = MetType.SectionLabel,
                    color = c.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.headingToContent))

                FlatField(
                    label = "GitHub",
                    value = githubUrl,
                    onValueChange = { githubUrl = it },
                    hint = "github.com/you"
                )

                Spacer(Modifier.height(16.dp))

                FlatField(
                    label = "LinkedIn",
                    value = linkedinUrl,
                    onValueChange = { linkedinUrl = it },
                    hint = "linkedin.com/in/you"
                )

                Spacer(Modifier.height(MetSpacing.sectionGap))

                Text(
                    "FEATURED PROJECT",
                    style = MetType.SectionLabel,
                    color = c.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.headingToContent))

                FlatField(
                    label = "Project name",
                    value = projectName,
                    onValueChange = { projectName = it },
                    hint = "What the project is called"
                )

                Spacer(Modifier.height(16.dp))

                FlatField(
                    label = "Project link",
                    value = projectUrl,
                    onValueChange = { projectUrl = it },
                    hint = "github.com/you/your-project"
                )

                Spacer(Modifier.height(MetSpacing.sectionGap))

                Text(
                    "PRIVACY",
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
                    SwitchRow(
                        label = "Show GPA on my public profile",
                        checked = showGpa,
                        onChecked = { showGpa = it }
                    )

                    HorizontalDivider(Modifier.padding(horizontal = 2.dp))

                    SwitchRow(
                        label = "Show midterms on my public profile",
                        checked = showMidterms,
                        onChecked = { showMidterms = it }
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    "Hidden values stay off your public profile.",
                    style = MetType.Caption,
                    color = c.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.sectionGap))

                Text(
                    "ACCOUNT",
                    style = MetType.SectionLabel,
                    color = c.textSecondary
                )

                Spacer(Modifier.height(MetSpacing.headingToContent))

                FlatField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    helper = "Used to sign in; changes apply on your next login."
                )

                Spacer(Modifier.height(MetSpacing.sectionGap + 8.dp))

                MetButton(
                    text = "Save changes",
                    onClick = { save() },
                    enabled = dirty && !saving,
                    loading = saving
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }

    pendingPhoto?.let {
        MetConfirmDialog(
            title = "Change profile photo?",
            body = "Your new photo will replace the current one across the app.",
            confirmText = "Upload",
            confirmIcon = Icons.Outlined.CameraAlt,
            loading = uploadingPhoto,
            onConfirm = { confirmPhotoUpload() },
            onDismiss = { if (!uploadingPhoto) pendingPhoto = null }
        )
    }
}

@Composable
private fun FlatField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    helper: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = Met.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val hasError = errorMessage != null
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier) {
        Text(
            label,
            style = MetType.LabelDefault,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(6.dp))

        val fieldShape = RoundedCornerShape(26.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(fieldShape)
                .background(if (readOnly) colors.surfaceSecondary else colors.surface)
                .border(
                    width = if (hasError || focused) 2.dp else 1.dp,
                    color = when {
                        hasError -> colors.error
                        focused -> colors.focus
                        else -> colors.border
                    },
                    shape = fieldShape
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leadingIcon != null) {
                    Icon(
                        leadingIcon,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(10.dp))
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                    readOnly = readOnly,
                    singleLine = true,
                    textStyle = MetType.BodyDefault.copy(color = colors.textPrimary),
                    visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    interactionSource = interaction,
                    cursorBrush = SolidColor(colors.focus),
                    decorationBox = { inner ->
                        Box {
                            if (value.isEmpty() && hint != null) {
                                Text(
                                    hint,
                                    style = MetType.BodyDefault,
                                    color = colors.textTertiary
                                )
                            }

                            inner()
                        }
                    }
                )

                when {
                    hasError -> {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "!",
                            style = MetType.LabelDefault,
                            color = colors.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    readOnly -> {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "🔒",
                            style = MetType.LabelDefault,
                            color = colors.textTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    isPassword && trailing == null -> {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (passwordVisible) "👁️‍🗨️" else "👁️",
                            style = MetType.LabelDefault,
                            color = colors.textSecondary,
                            modifier = Modifier.size(20.dp).clickable { passwordVisible = !passwordVisible }
                        )
                    }

                    trailing != null -> {
                        Spacer(Modifier.width(8.dp))

                        trailing()
                    }
                }
            }
        }

        if (hasError) {
            Spacer(Modifier.height(8.dp))

            Text(
                errorMessage ?: "",
                style = MetType.Caption,
                color = colors.error
            )
        } else if (helper != null) {
            Spacer(Modifier.height(8.dp))

            Text(
                helper,
                style = MetType.Caption,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    val c = Met.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MetType.BodyLarge,
            color = c.textPrimary,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onAccent,
                checkedTrackColor = c.accentStrong,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = c.textSecondary,
                uncheckedTrackColor = c.surfaceSecondary,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
