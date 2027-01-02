package com.ntoy.itemo.core.cutout.util

import android.graphics.Bitmap
import androidx.core.graphics.scale
import kotlin.math.roundToInt

/**
 * Cutout 작업에서 사용하는 Bitmap 관련 도움 함수들.
 */
internal object BitmapUtil {

    /**
     * [bitmap]의 긴 변이 [maxSide]를 넘지 않게 줄인다. 이미 작으면 그대로 돌려준다.
     */
    fun fitWithin(bitmap: Bitmap, maxSide: Int): Bitmap {
        // bitmap의 긴변 길이 정보 추출.
        val longSide = maxOf(bitmap.width, bitmap.height)

        // 1. maxSide보다 bitmap 긴 변이 짧으면 그대로 반환.
        if (longSide <= maxSide) return bitmap

        // 2. 그게 아니라면, bitmap을 축소해서 반환해야 한다.
        // - 축소할 비율.
        val ratio = maxSide.toFloat() / longSide
        // - 축소 시켰을 때의 w, h를 구한다.
        val newWidth = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newHeight = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        val resizedBmp = bitmap.scale(newWidth, newHeight)

        // 축소시킨 bitmap 반환.
        return resizedBmp
    }
}
