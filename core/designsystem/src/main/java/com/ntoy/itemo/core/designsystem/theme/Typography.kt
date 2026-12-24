package com.ntoy.itemo.core.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ntoy.itemo.core.designsystem.R

/** Pretendard. 디자인 시스템이 쓰는 굵기(500, 600, 700)만 포함한다. */
val PretendardFamily = FontFamily(
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

private const val LINE_HEIGHT_RATIO = 1.5f
private const val LETTER_SPACING_RATIO = -0.03f

/** line-height 는 크기의 150%, letter-spacing 은 크기의 -3% 로 계산한다. */
private fun pretendard(weight: FontWeight, size: Int) = TextStyle(
    fontFamily = PretendardFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * LINE_HEIGHT_RATIO).sp,
    letterSpacing = (size * LETTER_SPACING_RATIO).sp
)

/**
 * 디자인 시스템 타이포그래피.
 * 같은 크기 안에서 번호가 올라갈수록 Bold(700) → SemiBold(600) → Medium(500) 순이다.
 */
object ItemoTypography {
    val display1 = pretendard(FontWeight.Bold, 56)
    val display2 = pretendard(FontWeight.SemiBold, 56)
    val display3 = pretendard(FontWeight.Medium, 56)
    val display4 = pretendard(FontWeight.Bold, 40)
    val display5 = pretendard(FontWeight.SemiBold, 40)
    val display6 = pretendard(FontWeight.Medium, 40)
    val display7 = pretendard(FontWeight.Bold, 36)
    val display8 = pretendard(FontWeight.SemiBold, 36)
    val display9 = pretendard(FontWeight.Medium, 36)

    val title1 = pretendard(FontWeight.Bold, 32)
    val title2 = pretendard(FontWeight.SemiBold, 32)
    val title3 = pretendard(FontWeight.Medium, 32)
    val title4 = pretendard(FontWeight.Bold, 28)
    val title5 = pretendard(FontWeight.SemiBold, 28)
    val title6 = pretendard(FontWeight.Medium, 28)
    val title7 = pretendard(FontWeight.Bold, 24)
    val title8 = pretendard(FontWeight.SemiBold, 24)
    val title9 = pretendard(FontWeight.Medium, 24)

    // heading 1, 2 는 22px 에 Medium(500) 이 없다.
    val heading1 = pretendard(FontWeight.Bold, 22)
    val heading2 = pretendard(FontWeight.SemiBold, 22)
    val heading3 = pretendard(FontWeight.Bold, 20)
    val heading4 = pretendard(FontWeight.SemiBold, 20)
    val heading5 = pretendard(FontWeight.Medium, 20)
    val heading6 = pretendard(FontWeight.Bold, 18)
    val heading7 = pretendard(FontWeight.SemiBold, 18)
    val heading8 = pretendard(FontWeight.Medium, 18)

    val body1 = pretendard(FontWeight.Bold, 16)
    val body2 = pretendard(FontWeight.SemiBold, 16)
    val body3 = pretendard(FontWeight.Medium, 16)
    val body4 = pretendard(FontWeight.Bold, 15)
    val body5 = pretendard(FontWeight.SemiBold, 15)
    val body6 = pretendard(FontWeight.Medium, 15)

    val label1 = pretendard(FontWeight.Bold, 14)
    val label2 = pretendard(FontWeight.SemiBold, 14)
    val label3 = pretendard(FontWeight.Medium, 14)
    val label4 = pretendard(FontWeight.Bold, 13)
    val label5 = pretendard(FontWeight.SemiBold, 13)
    val label6 = pretendard(FontWeight.Medium, 13)

    val caption1 = pretendard(FontWeight.Bold, 12)
    val caption2 = pretendard(FontWeight.SemiBold, 12)
    val caption3 = pretendard(FontWeight.Medium, 12)
    val caption4 = pretendard(FontWeight.Bold, 11)
    val caption5 = pretendard(FontWeight.SemiBold, 11)
    val caption6 = pretendard(FontWeight.Medium, 11)
}
