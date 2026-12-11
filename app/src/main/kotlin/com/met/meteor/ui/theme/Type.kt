package com.met.meteor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.met.meteor.R

val Fraunces = FontFamily(
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold)
)

val WorkSans = FontFamily(
    Font(R.font.work_sans, FontWeight.Normal),
    Font(R.font.work_sans, FontWeight.Medium),
    Font(R.font.work_sans, FontWeight.SemiBold)
)

object MetType {
    val Hero = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 27.sp, lineHeight = 33.sp
    )

    val ScreenTitle = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp, lineHeight = 27.sp
    )

    val SectionHeading = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 22.sp
    )

    val BodyLarge = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp
    )

    val BodyDefault = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp
    )

    val RowTitle = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 20.sp
    )

    val SectionLabel = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp, lineHeight = 16.sp,
        letterSpacing = 0.9.sp
    )

    val ChipLabel = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp, lineHeight = 16.sp
    )

    val LabelDefault = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 18.sp
    )

    val LabelButton = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp, lineHeight = 19.sp
    )

    val Caption = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp, lineHeight = 17.sp
    )

    val Meta = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp
    )

    val NumericXL = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp, lineHeight = 34.sp
    )

    val NumericLarge = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 26.sp
    )

    val NumericMedium = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 22.sp
    )

    val NumericDefault = TextStyle(
        fontFamily = WorkSans, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp
    )
}

fun metMaterialTypography(): Typography = Typography(
    displayLarge = MetType.Hero,
    displayMedium = MetType.ScreenTitle,
    titleLarge = MetType.ScreenTitle,
    titleMedium = MetType.SectionHeading,
    bodyLarge = MetType.BodyLarge,
    bodyMedium = MetType.BodyDefault,
    bodySmall = MetType.Caption,
    labelLarge = MetType.LabelButton,
    labelMedium = MetType.LabelDefault,
    labelSmall = MetType.Meta
)
