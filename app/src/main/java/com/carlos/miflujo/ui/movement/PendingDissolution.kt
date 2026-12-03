package com.carlos.miflujo.ui.movement

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.roundToInt

/** A disposable visual copy, never part of the submission or saved state. */
internal class PendingDissolution(val entry: PendingEntry) {
    val progress = Animatable(0f)
}

@Composable
internal fun DissolvingPendingCard(
    dissolution: PendingDissolution?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .then(if (dissolution == null) Modifier else Modifier
                .clearAndSetSemantics { }
                .pointerInput(dissolution) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                })
            .layout { measurable, constraints ->
                val child = measurable.measure(constraints)
                val p = dissolution?.progress?.value ?: 0f
                // Let the edge become visible before easing the remaining space closed.
                val collapse = ((p - 0.28f) / 0.72f).coerceIn(0f, 1f)
                val remaining = 1f - collapse * collapse * (3f - 2f * collapse)
                layout(child.width, (child.height * remaining).roundToInt()) { child.place(0, 0) }
            }
            .drawWithCache {
                val mask = Path()
                val band = 3.dp.toPx()
                onDrawWithContent {
                    val p = dissolution?.progress?.value ?: 0f
                    if (p == 0f) {
                        drawContent()
                    } else {
                        val collapse = ((p - 0.28f) / 0.72f).coerceIn(0f, 1f)
                        val remaining = 1f - collapse * collapse * (3f - 2f * collapse)
                        clipRect(bottom = size.height * remaining) {
                            mask.reset()
                            var y = 0f
                            var row = 0
                            while (y < size.height) {
                                val noise = ((row * 37 + 11) % 23) / 22f - 0.5f
                                val edge = ((1f - p) * size.width + noise * 18.dp.toPx() * sin(PI * p).toFloat())
                                    .coerceIn(0f, size.width)
                                if (edge > 0f) mask.addRect(Rect(0f, y, edge, minOf(y + band, size.height)))
                                y += band
                                row++
                            }
                            clipPath(mask) { this@onDrawWithContent.drawContent() }

                        }
                    }
                }
            },
    ) { content() }
}
