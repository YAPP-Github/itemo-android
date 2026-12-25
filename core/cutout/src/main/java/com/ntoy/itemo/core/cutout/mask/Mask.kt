package com.ntoy.itemo.core.cutout.mask

/**
 * 이 값보다 물건일 확률이 큰 값만 VISIBLE로 처리한다.
 * 그 이하는 INVISIBLE(투명)로 처리한다.
 * */
internal const val VISIBLE_CONFIDENCE_THRESHOLD = 0.25f

/**
 * 픽셀마다 물건일 확률(0~1)을 담는다.
 */
internal class Mask(val width: Int, val height: Int, val confidence: FloatArray) {
    // 유효성 검사.
    init {
        require(confidence.size == width * height) {
            "maskSize = ${width}x$height, input confidence size: ${confidence.size}"
        }
    }
}
