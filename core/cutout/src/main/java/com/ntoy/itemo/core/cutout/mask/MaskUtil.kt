package com.ntoy.itemo.core.cutout.mask

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import kotlin.math.roundToInt

/**
 * [Mask]를 다루는 도움 함수들.
 */
internal object MaskUtil {

    /**
     * 이보다 높은 확신도는 완전히 불투명하다.
     */
    private const val OPAQUE_CONFIDENCE_THRESHOLD = 0.75f

    /**
     * [photo]에 [mask]를 적용해, 배경을 투명하게 만든 bitmap을 반환한다.
     */
    fun applyMask(photo: Bitmap, mask: Mask): Bitmap {
        // mask 적용할 bitmap.
        val result = createBitmap(photo.width, photo.height)

        // bitmap의 한 줄.
        val pixels = IntArray(photo.width)
        // bitmap 한 줄의 subject confidence array.
        val confidences = FloatArray(photo.width)

        // mask 적용.
        for (y in 0 until photo.height) {
            // photo에서 한 줄(row)을 가져온다.
            photo.getPixels(pixels, 0, photo.width, 0, y, photo.width, 1)
            // row를 sampling 한다.
            sampleRow(mask, y, photo.width, photo.height, confidences)
            // 각 pixel에 대해 mask를 적용한 최종 rgba 값을 구한다.
            for (x in pixels.indices) {
                val pixel = pixels[x]
                val orgAlpha = Color.alpha(pixel)
                val finalAlpha = (orgAlpha * confidenceToAlpha(confidences[x])).roundToInt()
                // rgb 값은 그대로 두고, alpha 값만 적용한 것으로 pixel에 설정한다.
                pixels[x] = ColorUtils.setAlphaComponent(pixel, finalAlpha)
            }
            // result bitmap에 row 적용.
            result.setPixels(pixels, 0, photo.width, 0, y, photo.width, 1)
        }

        // mask 적용된 bitmap 반환.
        return result
    }

    /**
     * [mask]를 [outWidth]x[outHeight]로 부드럽게 늘렸을 때의 [y]번째 줄을 [out]에 채운다.
     * - mask가 photo보다 작은 경우가 많기 때문에, 보간하여 confidence alpha를 적용하기 위함임.
     */
    private fun sampleRow(mask: Mask, y: Int, outWidth: Int, outHeight: Int, out: FloatArray) {
        // 사진의 y번째 줄이 mask 기준 몇번째 줄인지 구한다.
        val srcY = ((y + 0.5f) * mask.height / outHeight - 0.5f).coerceIn(0f, mask.height - 1f)

        // 마스크 위쪽 줄
        val top = srcY.toInt()
        // 마스크 아래 쪽 줄.
        val lastLineOfMask = mask.height - 1
        val bottom = minOf(top + 1, lastLineOfMask)

        // y 위치의 가중치
        val yWeight = srcY - top
        // 사진 기준 마스크의 축소 배율.
        val scaleX = mask.width.toFloat() / outWidth

        for (x in 0 until outWidth) {
            // 사진의 x번째 픽셀이 mask 기준 몇번째인지 구한다.
            val srcX = ((x + 0.5f) * scaleX - 0.5f).coerceIn(0f, mask.width - 1f)
            // x 시작 위치.
            val left = srcX.toInt()
            // x 끝 위치.
            val right = minOf(left + 1, mask.width - 1)
            // x 위치의 가중치
            val xWeight = srcX - left

            // confidence 보간.
            // 상단의 좌우 값.
            val upper = lerp(
                start = confidenceAt(mask, left, top),
                stop = confidenceAt(mask, right, top),
                fraction = xWeight
            )

            // 하단의 좌우 값.
            val lower = lerp(
                start = confidenceAt(mask, left, bottom),
                stop = confidenceAt(mask, right, bottom),
                fraction = xWeight
            )

            // 최종 값 merge.
            out[x] = lerp(upper, lower, yWeight)
        }
    }

    /**
     * [confidence]가 높은 안쪽은 불투명(1.0f)하게,
     * 낮은 배경은 투명(0f)하게 한다.
     */
    private fun confidenceToAlpha(confidence: Float): Float {
        val ratio = (confidence - VISIBLE_CONFIDENCE_THRESHOLD) /
            (OPAQUE_CONFIDENCE_THRESHOLD - VISIBLE_CONFIDENCE_THRESHOLD)
        return ratio.coerceIn(0f, 1f)
    }

    private fun confidenceAt(mask: Mask, x: Int, y: Int): Float {
        val idx = y * mask.width + x
        return mask.confidence[idx]
    }

    private fun lerp(start: Float, stop: Float, fraction: Float) = start + (stop - start) * fraction
}
