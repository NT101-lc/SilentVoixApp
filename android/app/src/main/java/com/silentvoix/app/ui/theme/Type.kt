package com.silentvoix.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.silentvoix.app.R

/**
 * Be Vietnam Pro (SIL OFL, licence in assets/licenses): drawn for Vietnamese, so stacked
 * diacritics (ệ, ẫ, ở) keep their shape and spacing instead of being squeezed into Latin metrics.
 */
val BeVietnamPro = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_medium, FontWeight.Medium),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_bold, FontWeight.Bold),
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = BeVietnamPro,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.sp,
)

/**
 * One family throughout (Be Vietnam Pro), with hierarchy from size and weight alone: no display
 * serif, no oversized headlines. Line heights stay generous because Vietnamese stacks marks above
 * and below the x-height, and body sizes sit a step above the Material defaults so the copy reads
 * at arm's length when the phone is held out to another person.
 */
internal val SilentVoixTypography = Typography(
    displayLarge = style(40, 48, FontWeight.SemiBold, -0.6),
    displayMedium = style(34, 42, FontWeight.SemiBold, -0.5),
    displaySmall = style(28, 36, FontWeight.SemiBold, -0.4),
    headlineLarge = style(26, 34, FontWeight.SemiBold, -0.3),
    headlineMedium = style(23, 31, FontWeight.SemiBold, -0.2),
    headlineSmall = style(20, 28, FontWeight.SemiBold, -0.1),
    titleLarge = style(18, 26, FontWeight.SemiBold),
    titleMedium = style(16, 24, FontWeight.Medium),
    titleSmall = style(14, 20, FontWeight.Medium),
    bodyLarge = style(17, 26, FontWeight.Normal),
    bodyMedium = style(15, 22, FontWeight.Normal),
    bodySmall = style(13, 18, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.Medium),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium),
)

/** Small all-caps label used above section content. */
internal val EyebrowStyle = style(11, 16, FontWeight.Medium, 0.8)
