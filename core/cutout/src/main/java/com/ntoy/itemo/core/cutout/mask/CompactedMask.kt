package com.ntoy.itemo.core.cutout.mask

/**
 * History 보관용 [Mask].
 *
 * 목적: [Mask]는 메모리에 올려두기에 사이즈가 너무 크다.
 *       따라서, 저용량으로 변환하여 History 기록에 사용한다.
 *
 * - [Mask]: Bitmap pixel 별 float 값 저장.
 * - [CompactedMask]: Bitmap pixel 별 Byte 값 저장. (양자화)
 */
internal class CompactedMask private constructor(
    private val width: Int,
    private val height: Int,
    private val confidence: ByteArray
) {

    companion object {
        private const val MAX_VALUE = 255f

        /**
         * [mask]를 보관용인 [CompactedMask]로 만든다.
         */
        fun create(mask: Mask): CompactedMask {
            val compacted = ByteArray(mask.confidence.size) { i ->
                // i index 위치의 confidence 값을 구한다. (float, 4byte)
                val confidence = mask.confidence[i].coerceIn(0f, 1f)

                // confidence 값을 양자화하여 [0f, 1f] -> [0, 255]로 범위를 변경한다. (int, 4byte)
                // - toInt()는 소수점을 버리므로, 0.5를 더해 반올림한다.
                val quantizedConfidence = (confidence * MAX_VALUE + 0.5f).toInt()

                // byte 값으로 변환.
                // [-128, 127]로 범위 변경됨. (1byte)
                quantizedConfidence.toByte()
            }

            return CompactedMask(
                width = mask.width,
                height = mask.height,
                confidence = compacted
            )
        }
    }

    /**
     * [CompactedMask]를 다시 [Mask]로 되돌린다.
     */
    fun restoreMask(): Mask {
        val restored = FloatArray(confidence.size) { i ->
            // Byte 값은 [-128, 127]로 저장되어 있다.
            // 따라서, toUByte로 [0, 255] 값으로 복원한다.
            val confidenceInt = confidence[i].toUByte().toInt()

            // 이를 다시 [0f, 1f]로 범위를 변경한다.
            confidenceInt / MAX_VALUE
        }

        return Mask(
            width = width,
            height = height,
            confidence = restored
        )
    }
}
