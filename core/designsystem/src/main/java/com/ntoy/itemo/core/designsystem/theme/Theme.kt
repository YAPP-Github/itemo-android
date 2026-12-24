package com.ntoy.itemo.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

/**
 * Material3 의 15개 텍스트 슬롯에 디자인 시스템 스타일을 크기가 가장 가까운 것으로 매핑한다.
 * 디자인 시스템에는 Regular(400)가 없어서 본문 계열은 Medium(500)을 쓴다.
 */
private val ItemoMaterialTypography = Typography(
    displayLarge = ItemoTypography.display1,
    displayMedium = ItemoTypography.display4,
    displaySmall = ItemoTypography.display7,
    headlineLarge = ItemoTypography.title1,
    headlineMedium = ItemoTypography.title4,
    headlineSmall = ItemoTypography.title7,
    titleLarge = ItemoTypography.heading1,
    titleMedium = ItemoTypography.body2,
    titleSmall = ItemoTypography.label2,
    bodyLarge = ItemoTypography.body3,
    bodyMedium = ItemoTypography.label3,
    bodySmall = ItemoTypography.caption3,
    labelLarge = ItemoTypography.label2,
    labelMedium = ItemoTypography.caption2,
    labelSmall = ItemoTypography.caption5
)

/**
 * Itemo 디자인 시스템 테마. Material 컴포넌트가 Pretendard 타이포그래피를 쓰도록 한다.
 * 색상과 모양은 디자인 시스템 명세가 아직 없어서 건드리지 않는다.
 * 다른 MaterialTheme 안에 중첩하면 바깥 테마의 값을, 최상위에서는 Material 기본값을 쓴다.
 */
@Composable
fun ItemoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = ItemoMaterialTypography,
        content = content
    )
}
