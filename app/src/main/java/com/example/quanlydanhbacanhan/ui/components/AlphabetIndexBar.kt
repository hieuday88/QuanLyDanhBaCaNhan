package com.example.quanlydanhbacanhan.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import kotlin.math.floor

@Composable
fun AlphabetIndexBar(
    indexItems: List<Char>,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val letters = remember(indexItems) { indexItems }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var activeIndex by remember { mutableIntStateOf(-1) }
    var isDragging by remember { mutableStateOf(false) }

    fun indexFromY(yPx: Float): Int {
        val height = containerSize.height
        if (height <= 0) return 0
        val itemHeight = height.toFloat() / letters.size.coerceAtLeast(1)
        return floor((yPx / itemHeight)).toInt().coerceIn(0, letters.lastIndex)
    }

    Column(
        modifier = modifier
            .width(24.dp)
            .fillMaxHeight()
            .onSizeChanged { containerSize = it }
            .pointerInput(letters, containerSize) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isDragging = true
                    down.consume()

                    val startIndex = indexFromY(down.position.y)
                    activeIndex = startIndex
                    onLetterSelected(letters[startIndex])

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break

                        if (!change.pressed) break

                        val nextIndex = indexFromY(change.position.y)
                        if (nextIndex != activeIndex) {
                            activeIndex = nextIndex
                            onLetterSelected(letters[nextIndex])
                        }
                        change.consume()
                    }

                    isDragging = false
                    activeIndex = -1
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        val baseStyle = MaterialTheme.typography.labelSmall
        val color = MaterialTheme.colorScheme.onSurfaceVariant

        letters.forEachIndexed { index, letter ->
            val isActive = isDragging && index == activeIndex
            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.6f else 1f,
                label = "alphabetScale"
            )

            Box(
                modifier = Modifier.padding(vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.toString(),
                    style = baseStyle,
                    color = color,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                )
            }
        }
    }
}
