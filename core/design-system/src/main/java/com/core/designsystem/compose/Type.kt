package com.core.designsystem.compose

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// The Figma file's "Typescale" collection (Baseline): Material 3 styles in Roboto, which is the
// platform font, so FontFamily.Default needs no font files. Styles the designs don't use keep
// Material's defaults.

private fun style(size: Int, lineHeight: Int, weight: FontWeight, letterSpacing: TextUnit) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing
)

internal val AppTypography = Typography(
    headlineMedium = style(size = 28, lineHeight = 36, weight = FontWeight.Normal, letterSpacing = 0.sp),
    titleLarge = style(size = 22, lineHeight = 28, weight = FontWeight.Normal, letterSpacing = 0.sp),
    titleMedium = style(size = 16, lineHeight = 24, weight = FontWeight.Medium, letterSpacing = 0.15.sp),
    bodyLarge = style(size = 16, lineHeight = 24, weight = FontWeight.Normal, letterSpacing = 0.5.sp),
    bodyMedium = style(size = 14, lineHeight = 20, weight = FontWeight.Normal, letterSpacing = 0.25.sp),
    bodySmall = style(size = 12, lineHeight = 16, weight = FontWeight.Normal, letterSpacing = 0.4.sp),
    labelLarge = style(size = 14, lineHeight = 20, weight = FontWeight.Medium, letterSpacing = 0.1.sp),
    labelMedium = style(size = 12, lineHeight = 16, weight = FontWeight.Medium, letterSpacing = 0.5.sp)
)
