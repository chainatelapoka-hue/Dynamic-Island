package com.harshit.dynamicisland.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.harshit.dynamicisland.engine.CutoutBounds
import kotlin.math.roundToInt

/**
 * Hardware cutout-aware dual-wing container.
 * Uses true camera cutout coordinates relative to the container's shift so that
 * neither the left slot nor the right slot can ever enter the physical camera clear zone,
 * even when calibration xOffset changes.
 */
@Composable
fun CutoutSplitRow(
    cutoutBounds: CutoutBounds,
    pillShiftXDp: Float,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 12.dp,
    extraClearPaddingDp: Float = 0f,
    leftContent: @Composable () -> Unit,
    rightContent: @Composable () -> Unit
) {
    Layout(
        modifier = modifier,
        contents = listOf(leftContent, rightContent)
    ) { (leftMeasurables, rightMeasurables), constraints ->
        val totalW = constraints.maxWidth
        val totalH = constraints.maxHeight
        val padPx = horizontalPadding.roundToPx()
        val clearWidthPx = ((cutoutBounds.clearZoneDp + extraClearPaddingDp) * density)
            .roundToInt()
            .coerceAtLeast(0)

        // Camera center in container local px: center + (cutoutOffset - pillShift)
        val camOffsetPx = ((cutoutBounds.centerOffsetDp - pillShiftXDp) * density).roundToInt()
        val camCenterX = (totalW / 2) + camOffsetPx
        val gapBufferPx = 1.dp.roundToPx()

        val holeLeftX = (camCenterX - clearWidthPx / 2).coerceIn(0, totalW)
        val holeRightX = (camCenterX - clearWidthPx / 2 + clearWidthPx).coerceIn(0, totalW)

        val leftAvailW = (holeLeftX - padPx - gapBufferPx).coerceAtLeast(0)
        val rightAvailW = (totalW - padPx - holeRightX - gapBufferPx).coerceAtLeast(0)

        val leftPlaceable = leftMeasurables.firstOrNull()?.measure(
            Constraints(minWidth = 0, maxWidth = leftAvailW, minHeight = 0, maxHeight = totalH)
        )
        val rightPlaceable = rightMeasurables.firstOrNull()?.measure(
            Constraints(minWidth = 0, maxWidth = rightAvailW, minHeight = 0, maxHeight = totalH)
        )

        layout(totalW, totalH) {
            leftPlaceable?.let { p ->
                val y = ((totalH - p.height) / 2).coerceAtLeast(0)
                p.place(padPx, y)
            }
            rightPlaceable?.let { p ->
                val y = ((totalH - p.height) / 2).coerceAtLeast(0)
                val x = (totalW - padPx - p.width).coerceAtLeast(0)
                p.place(x, y)
            }
        }
    }
}
