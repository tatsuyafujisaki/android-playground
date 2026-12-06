package com.github.tatsuyafujisaki.androidplayground.ui.compose.modifier

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.toSize
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

fun Modifier.circleBorder(
    isCircle: Boolean = false,
    border: BorderStroke? = null,
): Modifier {
    val m = if (isCircle) clip(CircleShape) else this
    return if (border != null) {
        m.border(border = border, shape = if (isCircle) CircleShape else RectangleShape)
    } else {
        m
    }
}

fun Modifier.fillWindowWidth(): Modifier =
    this then FillWindowElement(fillWidth = true, fillHeight = false)

fun Modifier.fillWindowHeight(): Modifier =
    this then FillWindowElement(fillWidth = false, fillHeight = true)

fun Modifier.logSizeChanged(): Modifier = this then LogSizeChangedElement

@Composable
fun rememberSafeOnClick(
    delay: Duration = 1.seconds,
    onClick: () -> Unit,
): () -> Unit {
    val currentOnClick by rememberUpdatedState(onClick)
    var lastClickMark by remember { mutableStateOf<TimeMark?>(null) }

    return remember(delay) {
        {
            val previousMark = lastClickMark
            if (previousMark == null || previousMark.elapsedNow() >= delay) {
                currentOnClick()
                lastClickMark = TimeSource.Monotonic.markNow()
            }
        }
    }
}

private data class FillWindowElement(
    private val fillWidth: Boolean,
    private val fillHeight: Boolean,
) : ModifierNodeElement<FillWindowNode>() {
    override fun create(): FillWindowNode = FillWindowNode(fillWidth = fillWidth, fillHeight = fillHeight)

    override fun update(node: FillWindowNode) {
        if (node.fillWidth != fillWidth || node.fillHeight != fillHeight) {
            node.fillWidth = fillWidth
            node.fillHeight = fillHeight
            node.invalidateMeasurement()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "fillWindow"
        properties["fillWidth"] = fillWidth
        properties["fillHeight"] = fillHeight
    }
}

private class FillWindowNode(
    var fillWidth: Boolean,
    var fillHeight: Boolean,
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val windowSize = currentValueOf(LocalWindowInfo).containerSize
        val targetWidth = if (fillWidth) constraints.constrainWidth(windowSize.width) else null
        val targetHeight = if (fillHeight) constraints.constrainHeight(windowSize.height) else null
        val wrappedConstraints = Constraints(
            minWidth = targetWidth ?: constraints.minWidth,
            maxWidth = targetWidth ?: constraints.maxWidth,
            minHeight = targetHeight ?: constraints.minHeight,
            maxHeight = targetHeight ?: constraints.maxHeight,
        )
        val placeable = measurable.measure(wrappedConstraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeRelative(0, 0)
        }
    }
}

private data object LogSizeChangedElement : ModifierNodeElement<LogSizeChangedNode>() {
    override fun create(): LogSizeChangedNode = LogSizeChangedNode()

    override fun update(node: LogSizeChangedNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "logSizeChanged"
    }
}

private class LogSizeChangedNode :
    Modifier.Node(),
    LayoutAwareModifierNode,
    CompositionLocalConsumerModifierNode {
    private var previousSize: IntSize = IntSize(Int.MIN_VALUE, Int.MIN_VALUE)

    override fun onRemeasured(size: IntSize) {
        if (previousSize == size) return
        previousSize = size
        with(currentValueOf(LocalDensity)) {
            Log.d("👀", "onSizeChanged > size: ${size.toSize().toDpSize()}")
            Log.d("👀", "onSizeChanged > width: ${size.width.toDp()}")
            Log.d("👀", "onSizeChanged > height: ${size.height.toDp()}")
        }
    }
}
