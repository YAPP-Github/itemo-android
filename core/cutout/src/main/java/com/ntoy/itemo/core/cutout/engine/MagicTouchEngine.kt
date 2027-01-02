package com.ntoy.itemo.core.cutout.engine

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.components.containers.NormalizedKeypoint
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenter
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenterOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.Stroke
import com.ntoy.itemo.core.cutout.input.CutoutPrompt
import com.ntoy.itemo.core.cutout.input.NormalizedPoint
import com.ntoy.itemo.core.cutout.mask.Mask

/**
 * Google MagicTouch로 누끼를 따는 [CutoutEngine].
 *
 * @param delegate 모델을 CPU와 GPU 중 어디서 돌릴지 정한다.
 */
internal class MagicTouchEngine(context: Context, delegate: Delegate) : CutoutEngine {

    companion object {

        /**
         * Asset Dir 하위의 Magic Touch Model file name.
         */
        private const val MODEL_FILE_NAME = "magic_touch.task"
    }

    private val segmenter = InteractiveSegmenter.createFromOptions(
        context,
        InteractiveSegmenterOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath(MODEL_FILE_NAME)
                    .setDelegate(delegate)
                    .build()
            )
            .build()
    )

    override fun setImage(image: Bitmap) {
        // segmenter에 image를 설정한다.
        val mpImage = BitmapImageBuilder(image).build()
        segmenter.setImage(mpImage)

        // 첫 이미지 분석을 위해서는 segment를 호출해주어야 한다.
        // 따라서, dummy prompt로 첫 이미지 분석을 수행한다.
        // - dummy prompt 생성.
        val dummyPoint = NormalizedPoint.create(x = 0.5f, y = 0.5f, width = 1, height = 1)
        val dummyPrompt = CutoutPrompt(
            type = CutoutPrompt.Type.Add,
            points = listOf(dummyPoint)
        )

        // - dummy prompt로 첫 이미지 분석 수행 -> close.
        runSegmenter(prompts = listOf(dummyPrompt)).close()
    }

    override fun segment(prompts: List<CutoutPrompt>): Mask {
        // prompt가 하나 이상 있어야 한다.
        require(prompts.isNotEmpty()) { "prompt is empty" }

        return runSegmenter(prompts).use { result ->
            // bitmap의 각 위치 별 subject confidence를 담을 flotArray.
            val confidence = FloatArray(result.width * result.height)
            // result로부터 floatArray를 채운다.
            ByteBufferExtractor.extract(result).asFloatBuffer().get(confidence)
            // Mask 객체로 반환하여 return.
            Mask(result.width, result.height, confidence)
        }
    }

    /**
     * [segmenter]를 [prompts]로 실행한 결과를 반환한다.
     * 반환된 [MPImage]는 memory leak을 막기 위해서는 꼭 close를 호출해주어야 한다.
     */
    private fun runSegmenter(prompts: List<CutoutPrompt>): MPImage {
        val strokes = prompts.map { it.toStroke() }
        return segmenter.segment(strokes)
    }

    /**
     * 분석 시 사용한 Resource를 해제한다.
     */
    override fun close() = segmenter.close()
}

private fun CutoutPrompt.toStroke(): Stroke {
    // 입력 타입이 무엇인지 설정.
    val brushMode = when (this.type) {
        // 사물 영역에 추가
        CutoutPrompt.Type.Add -> Stroke.BrushMode.POSITIVE

        // 사물 영역에 제거
        CutoutPrompt.Type.Remove -> Stroke.BrushMode.NEGATIVE
    }

    // input point를 mediapipe 전용 data 객체로 변환.
    val points = this.points.map {
        NormalizedKeypoint.create(it.x, it.y)
    }

    // 최종 input stroke 객체 반환.
    return Stroke.builder()
        .setBrushMode(brushMode)
        .setPoints(points)
        .setCompleted(true)
        .build()
}
