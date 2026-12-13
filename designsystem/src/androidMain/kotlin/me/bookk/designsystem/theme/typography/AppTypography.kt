package me.bookk.designsystem.theme.typography

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

private val MaterialTypography = Typography()

val AppTypography = MaterialTypography.copy(
    bodyLarge = MaterialTypography.bodyLarge.copy(letterSpacing = 0.sp),
    bodyMedium = MaterialTypography.bodyMedium.copy(letterSpacing = 0.sp),
    bodySmall = MaterialTypography.bodySmall.copy(letterSpacing = 0.sp),
    labelLarge = MaterialTypography.labelLarge.copy(letterSpacing = 0.sp),
    labelMedium = MaterialTypography.labelMedium.copy(letterSpacing = 0.sp),
    labelSmall = MaterialTypography.labelSmall.copy(letterSpacing = 0.sp),
)
