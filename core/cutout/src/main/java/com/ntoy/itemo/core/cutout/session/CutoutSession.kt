package com.ntoy.itemo.core.cutout.session

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.annotation.CheckResult
import com.google.mediapipe.tasks.core.Delegate
import com.ntoy.itemo.core.cutout.engine.CutoutEngine
import com.ntoy.itemo.core.cutout.engine.MagicTouchEngine
import com.ntoy.itemo.core.cutout.input.CutoutPrompt
import com.ntoy.itemo.core.cutout.mask.MaskMergeUtil
import com.ntoy.itemo.core.cutout.mask.MaskUtil
import com.ntoy.itemo.core.cutout.util.BitmapUtil
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * 사진 한 장의 누끼를 따는 작업을 관리한다.
 * - Cutout module 외부에서 이 객체를 사용하여 이미지의 누끼를 딴다.
 *
 * 사용 순서
 * 1. [setPhoto]: 누끼를 딸 이미지를 setup한다.
 * 2. [addPrompt]: prompt를 추가하여, 이미지에서 누끼를 딴다.
 * 3. [renderCutoutBitmap]: 누끼가 적용된 이미지를 만든다.
 * 4. [close]: session을 종료한다.
 *
 * 전체 세션 중 [undo], [redo]로 누끼 처리 history를 관리할 수 있다.
 */
class CutoutSession(context: Context) : AutoCloseable {

    companion object {
        private const val TAG = "CutoutSession"

        /**
         * Cutout Session에서 처리하는 image의 긴 변 길이.
         *
         * 모델이 image를 더 작게 줄여서 보기 때문에, 원본을 그대로 넘기면 memory만 낭비된다.
         */
        private const val IMAGE_MAX_SIDE = 1024

        /**
         * Engine을 다루는 전용 thread.
         *
         * - Engine은 single thread에서 동작해야 하기 때문에,
         *   Engine 관련 작업을 이 Dispatcher를 사용해 진행해야 한다.
         * - 모든 session이 함께 쓴다.
         */
        private val engineDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    }

    // engine setup 시 사용할 context.
    private val appContext = context.applicationContext

    // 현재 사진의 편집. 설정된 사진이 없으면 null.
    private var editing: Editing? = null
    private var isClosed = false

    // region - public interface

    /**
     * 누끼를 딸 [photo]를 설정하고 분석한다.
     *
     * - [photo]는 [Bitmap.Config.ARGB_8888]이어야 한다.
     */
    @CheckResult
    suspend fun setPhoto(photo: Bitmap): CutoutResult = runSafely {
        // photo로 누끼 session을 새롭게 시작하는 것이므로, 이전 사진의 편집을 끝낸다.
        closeEditing()

        // photo resize.
        // 너무 큰 사이즈로 누끼 처리가 진행되지 않도록 한다.
        val image = BitmapUtil.fitWithin(bitmap = photo, maxSide = IMAGE_MAX_SIDE)

        // 새 사진의 편집을 시작한다.
        val newEditing = Editing(image = image, engine = startEngine(image))
        editing = newEditing
        success(newEditing.history)
    }

    /**
     * [prompt]를 반영한다. [setPhoto]를 먼저 호출해야 한다.
     *
     * - 실패하면 [prompt]는 반영되지 않고, 이전 상태가 유지된다.
     * - 호출한 coroutine을 취소하면 [prompt]가 빠지거나, 반영된 결과를 받지 못할 수 있다.
     */
    @CheckResult
    suspend fun addPrompt(prompt: CutoutPrompt): CutoutResult = runSafely {
        val editing = editing ?: return@runSafely CutoutResult.Failure.NotReady
        val history = editing.history

        // 모델은 이전 prompt를 기억하지 않으므로 지금까지의 prompt를 모두 넘긴다.
        val prompts = history.appliedPrompts + prompt
        val inferredMask = editing.engine.segment(prompts)

        // 모델 결과에서 만진 곳의 변화만 현재 Mask에 합친다.
        // - 첫 prompt는 합칠 Mask가 없으므로 모델 결과를 그대로 쓴다.
        val currentMask = history.currentMask()
        val mask = if (currentMask == null) {
            inferredMask
        } else {
            MaskMergeUtil.mergeTouched(current = currentMask, next = inferredMask, prompt = prompt)
        }

        history.add(prompt, mask)
        success(history)
    }

    /**
     * 마지막 prompt를 되돌린다. 되돌릴 수 없으면 현재 상태를 그대로 반환한다.
     *
     * - 실패하면 이전 상태가 유지된다.
     */
    @CheckResult
    suspend fun undo(): CutoutResult = runSafely {
        val history = editing?.history ?: return@runSafely CutoutResult.Failure.NotReady
        history.undo()
        success(history)
    }

    /**
     * [undo]로 되돌린 prompt를 다시 반영한다. 다시 반영할 것이 없으면 현재 상태를 그대로 반환한다.
     *
     * - 실패하면 이전 상태가 유지된다.
     */
    @CheckResult
    suspend fun redo(): CutoutResult = runSafely {
        val history = editing?.history ?: return@runSafely CutoutResult.Failure.NotReady
        history.redo()
        success(history)
    }

    /**
     * 현재 Mask를 적용해, 배경을 투명하게 만든 bitmap을 반환한다.
     *
     * - 긴 변은 [IMAGE_MAX_SIDE]를 넘지 않는다.
     * - 설정된 사진이나 반영된 prompt가 없거나, 생성에 실패하면 null.
     */
    @CheckResult
    suspend fun renderCutoutBitmap(): Bitmap? = withContext(engineDispatcher) {
        try {
            val editing = editing ?: return@withContext null
            val mask = editing.history.currentMask() ?: return@withContext null
            MaskUtil.applyMask(photo = editing.image, mask = mask)
        } catch (e: Throwable) {
            Log.e(TAG, "failed to render cutout bitmap.", e)
            null
        }
    }

    /**
     * 사용 resource를 반환.
     */
    override fun close() {
        engineDispatcher.executor.execute {
            isClosed = true
            closeEditing()
        }
    }

    // endregion - public interface

    // region - internal support methods

    /**
     * [block]을 engine thread에서 실행한다.
     * 예외 발생 시, [CutoutResult.Failure]로 바꾼다.
     */
    private suspend fun runSafely(block: () -> CutoutResult): CutoutResult =
        withContext(engineDispatcher) {
            try {
                if (isClosed) CutoutResult.Failure.NotReady else block()
            } catch (e: OutOfMemoryError) {
                Log.e(TAG, "out of memory.", e)
                CutoutResult.Failure.OutOfMemory
            } catch (e: Throwable) {
                Log.e(TAG, "unknown error.", e)
                CutoutResult.Failure.Unknown(e)
            }
        }

    /**
     * 현재 사진의 편집을 끝내고, engine을 정리한다.
     */
    private fun closeEditing() {
        val closingEngine = editing?.engine
        editing = null
        try {
            closingEngine?.close()
        } catch (e: Throwable) {
            Log.e(TAG, "failed to close engine.", e)
        }
    }

    /**
     * engine을 setup하고, [image] 분석을 시작한다.
     */
    private fun startEngine(image: Bitmap): CutoutEngine = try {
        // 1. gpu로 시도.
        val engine = MagicTouchEngine(appContext, Delegate.GPU)
        setImageOrClose(engine, image)
    } catch (e: Throwable) {
        // 2. Error 발생 시 cpu로 시도.
        Log.w(TAG, "failed to use GPU. fall back to CPU.", e)
        val engine = MagicTouchEngine(appContext, Delegate.CPU)
        setImageOrClose(engine, image)
    }

    /**
     * [engine]에 [image]를 설정한다.
     *
     * - 실패 시, [engine]을 close하여, memory leak을 막는다.
     */
    private fun setImageOrClose(engine: CutoutEngine, image: Bitmap): CutoutEngine {
        try {
            engine.setImage(image)
        } catch (e: Throwable) {
            // 에러 발생 시 engine close.
            engine.close()
            throw e
        }

        // engine setup에 성공한 경우에만 반환.
        return engine
    }

    private fun success(history: CutoutHistory) = CutoutResult.Success(
        hasMask = history.hasMask,
        canUndo = history.canUndo,
        canRedo = history.canRedo
    )
        // endregion - internal support methods

    /**
     * 사진 한 장을 편집하는 데 필요한 것들. 사진을 바꾸면 통째로 새로 만든다.
     *
     * @property image 누끼 처리에 사용하는 image.
     */
    private class Editing(val image: Bitmap, val engine: CutoutEngine) {
        val history = CutoutHistory()
    }
}
