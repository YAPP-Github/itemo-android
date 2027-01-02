package com.ntoy.itemo.core.cutout.mask

import com.ntoy.itemo.core.cutout.input.CutoutPrompt
import com.ntoy.itemo.core.cutout.input.NormalizedPoint
import kotlin.math.ceil
import kotlin.math.hypot

/**
 * 모델이 새로 만든 [Mask]를 현재 [Mask]에 합치는 도움 함수들.
 */
internal object MaskMergeUtil {

    /**
     * 확신도가 이만큼은 달라져야 바뀐 것으로 본다.
     * 모델을 돌릴 때마다 생기는 작은 흔들림을 거른다.
     */
    private const val MIN_CHANGE = 0.2f

    /**
     * 손가락은 두꺼워서, 만진 점에서 마스크 긴 변의 이 비율만큼 떨어진 곳까지는 만진 것으로 본다.
     */
    private const val TOUCH_RADIUS = 0.02f

    /**
     * [next]에서 [prompt]로 만진 곳과 이어진 변화만 [current]에 반영한 Mask를 반환한다.
     *
     * 모델은 만질 때마다 마스크를 처음부터 다시 만들어서 만지지 않은 곳까지 달라진다.
     * 따라서, 만진 곳에서 시작해 바뀐 픽셀을 따라 옆으로 번져 나가며 닿은 곳만 반영한다.
     */
    fun mergeTouched(current: Mask, next: Mask, prompt: CutoutPrompt): Mask {
        val width = current.width
        val height = current.height

        // 마스크 유효성 검사.
        require(width == next.width && height == next.height) {
            "mask size mismatch. cur(${width}x$height), next(${next.width}x${next.height})"
        }

        val before = current.confidence
        val after = next.confidence

        // 결과 Mask의 confidence. 현재 상태에서 시작해, 반영할 픽셀만 after 값으로 바꾼다.
        val merged = before.copyOf()
        // 이미 반영한 픽셀인지. 같은 픽셀을 반복해서 처리하지 않도록 한다.
        val isVisited = BooleanArray(merged.size)
        // 반영한 픽셀 중, 아직 이웃을 확인하지 않은 픽셀의 index.
        val pending = ArrayDeque<Int>()

        // 픽셀 하나를 검사해서, 반영할 변화라면 반영하고 pending에 넣는다.
        fun visit(x: Int, y: Int) {
            // valid한 x, y인지 검사.
            if (x !in 0 until width || y !in 0 until height) return
            val index = y * width + x
            // 이미 처리했거나, 처리하지 않아도 된다면 return.
            if (isVisited[index] || !isChanged(prompt.type, before[index], after[index])) return

            // ---- 여기부터는 처리해야 하는 점에 대해 방문한다.
            isVisited[index] = true // 방문 처리
            merged[index] = after[index] // after mask의 값으로 덮어쓰기
            pending.addLast(index) // 해당 점의 상하좌우를 살펴보아야 하므로 pending 처리.
        }

        // 1. 손가락이 닿은 픽셀에서 시작한다.
        //   아래 함수를 실행하면 손가락이 닿은 위치의 mask는 처리 완료.
        forEachTouchedPixel(width, height, prompt.points, ::visit)

        // 2. 반영한 픽셀의 상하좌우로 번져 나간다.
        while (pending.isNotEmpty()) {
            val index = pending.removeLast()
            // index = y * width + x (역연산)
            val x = index % width
            val y = index / width
            // 상하좌우에 대해 방문 처리를 하여 mask를 처리한다.
            visit(x - 1, y)
            visit(x + 1, y)
            visit(x, y - 1)
            visit(x, y + 1)
        }

        return Mask(width, height, merged)
    }

    /**
     * 픽셀 하나의 confidence가 [before]에서 [after]로 바뀐 것이 반영할 변화인지.
     */
    private fun isChanged(type: CutoutPrompt.Type, before: Float, after: Float) = when (type) {
        CutoutPrompt.Type.Add ->
            // 추가 모드에서는, confidence delta가 min change 이상이고,
            // after confidence가 threshold보다 커서 영역에 잡히는 경우에만 변화를 반영한다.
            after - before >= MIN_CHANGE && after > VISIBLE_CONFIDENCE_THRESHOLD

        CutoutPrompt.Type.Remove ->
            // 제거 모드에서는, confidence delta가 min change 이상이고,
            // before confidence가 threshold보다 커서 영역에 잡히던 경우에만 변화를 반영한다.
            before - after >= MIN_CHANGE && before > VISIBLE_CONFIDENCE_THRESHOLD
    }

    /**
     * [width]x[height] 크기의 마스크에서, 손가락이 지나간 자리의 픽셀을 모두 [onPixel]로 알려준다.
     */
    private fun forEachTouchedPixel(
        width: Int,
        height: Int,
        points: List<NormalizedPoint>,
        onPixel: (x: Int, y: Int) -> Unit
    ) {
        // 자국 하나의 반지름.
        // 마스크 이미지 긴 변의 0.02를 손가락 자국의 반지름으로 본다.
        val radius = ceil(maxOf(width, height) * TOUCH_RADIUS).toInt()

        // 첫 점에 손가락 자국을 찍는다.
        points.firstOrNull()?.let { first ->
            forEachPixelInCircle(first.x * width, first.y * height, radius, onPixel)
        }

        // 다음 점까지 이동하면서 손가락 자국을 찍는다.
        // - 점과 점 사이가 멀 수 있다. 이때 반지름 간격으로 추가 점을 찍어 보완한다.
        points.zipWithNext { from, to ->
            val distanceX = (to.x - from.x) * width
            val distanceY = (to.y - from.y) * height
            // from, to 두 점 사이의 직선 거리.
            val distance = hypot(distanceX, distanceY)
            // 두 점 사이의 거리에 반지름이 몇 번 들어가는가?
            val count = ceil(distance / radius).toInt()

            // from에서 to로 이동하면서, 지나는 자리마다 손가락 자국을 찍는다.
            for (step in 1..count) {
                val fraction = step.toFloat() / count
                forEachPixelInCircle(
                    centerX = from.x * width + distanceX * fraction,
                    centerY = from.y * height + distanceY * fraction,
                    radius = radius,
                    onPixel = onPixel
                )
            }
        }
    }

    /**
     * ([centerX], [centerY])를 중심으로 하는 반지름 [radius]인 원 안의
     * 픽셀마다 [onPixel]을 호출한다.
     */
    private fun forEachPixelInCircle(
        centerX: Float,
        centerY: Float,
        radius: Int,
        onPixel: (x: Int, y: Int) -> Unit
    ) {
        // 원의 중점
        val x = centerX.toInt()
        val y = centerY.toInt()

        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                // delta x, y로 생성된 원이 radius로 생성한 원보다 크기가 작다면,
                // 원 안의 점이라고 판단한다.
                val isPointInCircle = dx * dx + dy * dy <= radius * radius
                if (isPointInCircle) onPixel(x + dx, y + dy)
            }
        }
    }
}
