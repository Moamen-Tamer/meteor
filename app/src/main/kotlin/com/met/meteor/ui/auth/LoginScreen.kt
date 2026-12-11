package com.met.meteor.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.met.meteor.R
import com.met.meteor.data.Mock
import com.met.meteor.ui.common.MetButton
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType

@Composable
fun LoginScreen(onSignedIn: () -> Unit) {
    val colors = Met.colors

    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var signedIn by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    fun submit() {
        val id = identifier.trim()

        when {
            id.isEmpty() -> {
                error = "Enter your email or student ID."

                return
            }

            password.isEmpty() -> {
                error = "Enter your password."

                return
            }

            password.length < 5 -> {
                error = "Your password is at least 5 characters."

                return
            }
        }

        loading = true

        Mock.login()

        error = null
        signedIn = true
        loading = false
    }

    LaunchedEffect(signedIn) {
        if (signedIn) onSignedIn()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(13.dp))

        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center,
        ) {
            val logoRes = if (isSystemInDarkTheme()) R.drawable.met_logo_dark else R.drawable.met_logo_light

            Image(
                painter = painterResource(logoRes),
                contentDescription = "MET Logo",
                modifier = Modifier.size(150.dp),
            )
        }

        Spacer(Modifier.height(28.dp))

        Text(
            "Sign in",
            style = MetType.Hero,
            color = colors.textPrimary,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            "Use your student ID or email.",
            style = MetType.Caption,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(32.dp))

        Text(
            "Student ID or Email",
            style = MetType.LabelDefault,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(6.dp))

        val idInteraction = remember { MutableInteractionSource() }
        val idFocused by idInteraction.collectIsFocusedAsState()

        Box(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(colors.surface)
                .border(
                    if (idFocused) 2.dp else 1.dp,
                    if (idFocused) colors.focus else colors.border,
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(10.dp))

                BasicTextField(
                    value = identifier,
                    onValueChange = { identifier = it; error = null },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MetType.BodyDefault.copy(color = colors.textPrimary),
                    keyboardOptions = KeyboardOptions.Default,
                    interactionSource = idInteraction,
                    cursorBrush = SolidColor(colors.focus),
                    decorationBox = { inner ->
                        Box {
                            if (identifier.isEmpty()) {
                                Text(
                                    "e.g. 241017 or you@gmail.com",
                                    style = MetType.BodyDefault,
                                    color = colors.textTertiary
                                )
                            }

                            inner()
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Password",
            style = MetType.LabelDefault,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(6.dp))

        val passInteraction = remember { MutableInteractionSource() }
        val passFocused by passInteraction.collectIsFocusedAsState()

        Box(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(colors.surface)
                .border(
                    if (passFocused) 2.dp else 1.dp,
                    if (passFocused) colors.focus else colors.border,
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(10.dp))

                BasicTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MetType.BodyDefault.copy(color = colors.textPrimary),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    interactionSource = passInteraction,
                    cursorBrush = SolidColor(colors.focus),
                    decorationBox = { inner ->
                        Box {
                            if (password.isEmpty()) {
                                Text(
                                    "Your password",
                                    style = MetType.BodyDefault,
                                    color = colors.textTertiary
                                )
                            }

                            inner()
                        }
                    }
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    if (passwordVisible) "Hide" else "Show",
                    style = MetType.LabelDefault,
                    color = colors.textSecondary,
                    modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "SIGN IN AS",
            style = MetType.SectionLabel,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(
                Triple("Student", "student", true),
                Triple("Professor", "professor", false),
                Triple("Admin", "admin", false)
            ).forEachIndexed { index, (label, value, enabled) ->
                if (index > 0) Spacer(Modifier.width(8.dp))

                val active = enabled && value == "student"

                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) colors.accentSubtle else colors.surfaceSecondary)
                        .clickable {
                            error = null
                            notice = when {
                                enabled -> null
                                else -> "$label sign-in is under construction."
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        label,
                        style = MetType.ChipLabel,
                        color = when {
                            active -> colors.accentStrong
                            enabled -> colors.textPrimary
                            else -> colors.textTertiary
                        }
                    )
                }
            }
        }

        if (notice != null) {
            Spacer(Modifier.height(10.dp))

            Text(
                notice ?: "",
                style = MetType.Caption,
                color = colors.textSecondary
            )
        }

        if (error != null) {
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Outlined.Error,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(16.dp),
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    error ?: "",
                    style = MetType.LabelDefault,
                    color = colors.error,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        MetButton(
            text = "Sign in",
            onClick = { submit() },
            enabled = !loading && identifier.isNotBlank() && password.isNotBlank(),
            loading = loading,
        )

        Spacer(Modifier.height(36.dp))

        Text(
            "ABOUT METEOR",
            style = MetType.SectionLabel,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Our name, METeor, blends MET with meteor, representing students striving to shine through consistency and achievement.",
            style = MetType.BodyDefault,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Our slogan, ‘Small Steps. Stellar Streaks.’, reflects how consistent efforts lead to great achievements.",
            style = MetType.BodyDefault,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(10.dp))
    }
}
