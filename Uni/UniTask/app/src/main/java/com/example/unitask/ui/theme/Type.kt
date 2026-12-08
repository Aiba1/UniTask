package com.example.unitask.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private fun style(size: TextUnit, lineHeight: TextUnit, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight
)

val Typography = Typography(
    headlineMedium = style(28.sp, 36.sp, FontWeight.Bold),
    headlineSmall = style(22.sp, 28.sp, FontWeight.Bold),
    titleLarge = style(22.sp, 28.sp, FontWeight.Bold),
    titleMedium = style(18.sp, 24.sp, FontWeight.Bold),
    titleSmall = style(16.sp, 22.sp, FontWeight.Bold),
    bodyLarge = style(16.sp, 24.sp, FontWeight.Normal),
    bodyMedium = style(14.sp, 20.sp, FontWeight.Normal),
    bodySmall = style(12.sp, 16.sp, FontWeight.Normal),
    labelLarge = style(14.sp, 20.sp, FontWeight.SemiBold),
    labelMedium = style(12.sp, 16.sp, FontWeight.Medium),
    labelSmall = style(11.sp, 16.sp, FontWeight.SemiBold)
)
