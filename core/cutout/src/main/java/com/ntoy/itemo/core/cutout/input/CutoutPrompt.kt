package com.ntoy.itemo.core.cutout.input

/**
 * 누끼에 어디를 더하거나 뺄지 모델에 알려주는 prompt.
 */
data class CutoutPrompt(val type: Type, val points: List<NormalizedPoint>) {

    /**
     * 현재 prompt 정보가 최종 사물 영역 선택에 더하는 건지, 빼는 건지를 나타냄.
     */
    enum class Type {
        Add,
        Remove
    }
}

/**
 * Image 내의 위치.
 *
 * normalized 된 위치 정보이다.
 * - left-top: (0, 0)
 * - right-bottom: (1, 1)
 */
class NormalizedPoint private constructor(val x: Float, val y: Float) {

    companion object {

        /**
         * [width]x[height] 크기로 표시된 image 위의 위치 ([x], [y])를 normalize 하여 만든다.
         *
         * - 드래그하다 보면 image 밖으로 나갈 수 있으므로, 예외를 던지지 않고 가장 가까운 가장자리로 맞춘다.
         */
        fun create(x: Float, y: Float, width: Int, height: Int): NormalizedPoint = NormalizedPoint(
            // 크기가 0이면 나눌 수 없으므로, 최소 1로 맞춘다.
            x = (x / width.coerceAtLeast(1)).coerceIn(0f, 1f),
            y = (y / height.coerceAtLeast(1)).coerceIn(0f, 1f)
        )
    }
}
