package com.github.tatsuyafujisaki.androidplayground.ui.compose

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

private class DragState(var isDragging: Boolean = false)

@Composable
fun SliderExample(
    value: Float,
    maxValue: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeStarted: () -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sliderState = rememberSliderState(
        value = value,
        trackRange = 0f..maxValue,
    )
    val dragState = remember { DragState() }

    // Update the thumb only from the hoisted value so that it doesn't move if the caller rejects a change.
    SideEffect {
        sliderState.value = value
    }

    Column(modifier = modifier) {
        Text(text = value.toString())
        Slider(
            state = sliderState,
            onValueChange = {
                if (!dragState.isDragging) {
                    dragState.isDragging = true
                    onValueChangeStarted()
                }
                onValueChange(it)
            },
            onValueChangeFinished = {
                dragState.isDragging = false
                onValueChangeFinished()
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SliderExamplePreview() {
    var value by remember { mutableFloatStateOf(0f) }

    SliderExample(
        value = value,
        maxValue = 3f,
        onValueChange = {
            value = it
            Log.d("SliderExample", "onValueChange() is called. $it")
        },
        onValueChangeStarted = {
            Log.d("SliderExample", "onValueChangeStarted() is called.")
        },
        onValueChangeFinished = {
            Log.d("SliderExample", "onValueChangeFinished() is called.")
        },
    )
}
