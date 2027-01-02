package com.ntoy.itemo.core.cutout.session

/**
 * [CutoutSession]에서 작업 하나를 마친 결과.
 */
sealed interface CutoutResult {

    /**
     * 작업에 성공한 뒤의 상태.
     *
     * @property hasMask 선택된 영역이 있는지. 반영된 prompt가 없으면 false.
     * @property canUndo undo 할 수 있는지.
     * @property canRedo redo 할 수 있는지.
     */
    data class Success(
        val hasMask: Boolean,
        val canUndo: Boolean,
        val canRedo: Boolean
    ) : CutoutResult

    /**
     * 작업에 실패했다.
     */
    sealed interface Failure : CutoutResult {

        /**
         * session이 닫혔거나, 설정된 사진이 없다.
         */
        data object NotReady : Failure

        /**
         * memory가 부족하다.
         */
        data object OutOfMemory : Failure

        /**
         * 그 외의 실패. (ex. 모델 실행 실패)
         */
        data class Unknown(val cause: Throwable) : Failure
    }
}
