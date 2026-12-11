package com.met.meteor.ui.common

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.met.meteor.data.Mock
import com.met.meteor.ui.theme.Met
import com.met.meteor.ui.theme.MetType

enum class MetButtonKind { Primary, Secondary, Text, Destructive }

@Composable
fun MetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    kind: MetButtonKind = MetButtonKind.Primary
) {
    val colors = Met.colors

    val fill = when {
        !enabled -> colors.surfaceSecondary
        kind == MetButtonKind.Primary -> colors.accentStrong
        kind == MetButtonKind.Destructive -> colors.error
        kind == MetButtonKind.Secondary -> colors.surfaceSecondary
        else -> Color.Transparent
    }

    val textColor = when {
        !enabled -> colors.disabled
        kind == MetButtonKind.Text -> colors.accentStrong
        kind == MetButtonKind.Secondary -> colors.textPrimary
        else -> colors.onAccent
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(fill)
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),

        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            LoadingSpinner(
                color = textColor,
                size = 18.dp
            )
        } else {
            Text(
                text,
                style = MetType.LabelButton,
                color = textColor,
                textAlign = TextAlign.Center
            )
    }
}

}

@Composable
fun LoadingSpinner(color: Color, size: Dp = 20.dp) {
    CircularProgressIndicator(
        modifier = Modifier.size(size),
        strokeWidth = 2.dp,
        color = color,
        trackColor = Color.Transparent
    )
}

@Composable
fun EmptyErrorBlock(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = Met.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(48.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            title,
            style = MetType.ScreenTitle,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            message,
            style = MetType.Caption,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp)
        )

        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(24.dp))

            MetButton(
                actionText,
                onAction,
                modifier = Modifier.width(240.dp)
            )
        }
    }
}

@Composable
fun MetAvatar(
    name: String,
    size: Int,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    val colors = Met.colors
    val initials = name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (filled) colors.accentStrong else colors.surfaceSecondary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials,
            style = if (size >= 72) MetType.NumericLarge else MetType.ChipLabel.copy(fontSize = (if (size >= 60) 24 else 13).sp),
            color = if (filled) colors.onAccent else colors.textPrimary
        )
    }
}

@Composable
fun MetAppearanceSegmented(
    selected: String,
    onSelect: (String) -> Unit
) {
    val colors = Met.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceSecondary)
            .padding(3.dp)
    ) {
        listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
            val active = value == selected

            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) colors.accentStrong else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MetType.Meta,
                    color = if (active) colors.onAccent else colors.textSecondary
                )
            }
    }
}

}

@Composable
fun RowChevron() {
    Icon(
        Icons.Outlined.ChevronRight,
        contentDescription = null,
        tint = Met.colors.textTertiary,
        modifier = Modifier.size(16.dp)
    )
}

@Composable
fun MetPhotoAvatar(
    id: String,
    name: String,
    size: Int,
    modifier: Modifier = Modifier,
    filled: Boolean = true
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, id) {
        value = decodeAvatarBitmap(Mock.avatar(id), size * 2)
    }

    val photo = bitmap

    if (photo != null) {
        Image(
            bitmap = photo.asImageBitmap(),
            contentDescription = name,
            modifier = modifier.size(size.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        MetAvatar(
            name = name,
            size = size,
            modifier = modifier,
            filled = filled
        )
    }
}

private fun decodeAvatarBitmap(bytes: ByteArray, targetPx: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }

    BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        bounds
    )

    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1

    if (bounds.outHeight > targetPx || bounds.outWidth > targetPx) {
        val halfHeight = bounds.outHeight / 2
        val halfWidth = bounds.outWidth / 2

        while ((halfHeight / sample) >= targetPx && (halfWidth / sample) >= targetPx) sample *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sample }

    return BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        options
    )
}
