package com.ntoy.itemo.core.cutout.engine

import android.graphics.Bitmap
import com.ntoy.itemo.core.cutout.input.CutoutPrompt
import com.ntoy.itemo.core.cutout.mask.Mask

/**
 * 사진에서 물체의 Mask를 만드는 Engine.
 *
 * - single thread에서 사용해야 한다.
 */
internal interface CutoutEngine : AutoCloseable {
    /**
     * 물체를 분석할 image를 설정한다.
     */
    fun setImage(image: Bitmap)

    /**
     * [prompts]로 마스크를 만든다.
     *
     * - [setImage]를 먼저 호출해야 한다.
     */
    fun segment(prompts: List<CutoutPrompt>): Mask
}
