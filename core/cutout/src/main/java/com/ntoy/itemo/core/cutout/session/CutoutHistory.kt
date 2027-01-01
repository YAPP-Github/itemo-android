package com.ntoy.itemo.core.cutout.session

import com.ntoy.itemo.core.cutout.input.CutoutPrompt
import com.ntoy.itemo.core.cutout.mask.CompactedMask
import com.ntoy.itemo.core.cutout.mask.Mask

/**
 * undo/redo를 위해 prompt와 그 prompt까지 반영한 Mask를 순서대로 기록한다.
 */
internal class CutoutHistory {

    companion object {

        /**
         * 남겨 두는 Mask 수.
         *
         * - 더 오래된 Mask는 버린다.
         * - 1024x768 Mask가 한 장에 약 0.8MB라서 30장이면 약 24MB.
         */
        private const val MAX_KEPT_MASKS = 30
    }

    // region - private property

    /**
     * 모든 history.
     */
    private val steps = mutableListOf<Step>()

    // steps 중 앞에서부터 몇 개가 반영된 상태인지. undo 하면 줄고 redo 하면 는다.
    private var appliedCount = 0
    // endregion - private property

    // region - public property

    /**
     * 현재 반영된 prompt 전체.
     */
    val appliedPrompts: List<CutoutPrompt>
        get() = steps.take(appliedCount).map { it.prompt }

    /**
     * 현재 Mask가 있는가? 반영된 prompt가 없으면 false.
     */
    val hasMask: Boolean
        get() = appliedCount > 0

    /**
     * 현재 상태에서 Undo가 가능한가?
     *
     * - 첫 prompt인 경우, mask가 아무것도 적용되지 않은 처음 상태로 돌아가면 된다.
     * - 그 이후 prompt인 경우, 돌아갈 mask가 존재하면 Undo가 가능하다.
     */
    val canUndo: Boolean
        get() = appliedCount == 1 || steps.getOrNull(appliedCount - 2)?.mask != null

    /**
     * 현재 상태에서 Redo가 가능한가?
     */
    val canRedo: Boolean
        get() = appliedCount < steps.size
    // endregion - public property

    // region - public interface

    /**
     * 현재 Mask. 반영된 prompt가 없으면 null.
     */
    fun currentMask(): Mask? {
        // idx = appliedCount - 1
        // idx 번째의 step이 현재 상태의 step이다.
        val step = steps.getOrNull(appliedCount - 1)
        // step의 compactedMask -> mask로 복구.
        val mask = step?.mask?.restoreMask()
        // mask 반환.
        return mask
    }

    /**
     * History에 Mask를 추가한다.
     */
    fun add(prompt: CutoutPrompt, mask: Mask) {
        val step = Step(prompt, CompactedMask.create(mask))

        // appliedCount 뒤에 새로운 기록을 쌓는 것이기 때문에, 이게 가장 최신 기록이 된다.
        // 따라서 appliedCount 뒤의 항목들은 더 이상 redo가 불가능해지므로, clear.
        steps.subList(fromIndex = appliedCount, toIndex = steps.size).clear()

        // History에 step 추가.
        steps += step
        appliedCount = steps.size

        // 오래된 history의 Mask를 버린다. prompt는 모델에 계속 넘겨야 하므로 남긴다.
        steps.getOrNull(steps.size - 1 - MAX_KEPT_MASKS)?.mask = null
    }

    /**
     * 한 단계 되돌린다. 되돌릴 수 없으면 아무것도 하지 않는다.
     */
    fun undo() {
        if (canUndo) appliedCount--
    }

    /**
     * 되돌린 한 단계를 다시 반영한다. 다시 반영할 것이 없으면 아무것도 하지 않는다.
     */
    fun redo() {
        if (canRedo) appliedCount++
    }
    // endregion - public interface

    /**
     * @property mask [prompt]까지 반영한 Mask. 오래되어 버렸으면 null.
     */
    private class Step(val prompt: CutoutPrompt, var mask: CompactedMask?)
}
