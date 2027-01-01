package com.github.tatsuyafujisaki.androidplayground.ui.compose.text.linebreak

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LINE_BREAK_OPTIONS = listOf(
    "Simple" to LineBreak.Simple,
    "Paragraph" to LineBreak.Paragraph,
    "Heading" to LineBreak.Heading,
    "Custom" to LineBreak(
        strategy = LineBreak.Strategy.Balanced,
        strictness = LineBreak.Strictness.Strict,
        wordBreak = LineBreak.WordBreak.Phrase,
    ),
)

/**
 * https://github.com/androidx/androidx/blob/androidx-main/compose/foundation/foundation/integration-tests/foundation-demos/src/main/java/androidx/compose/foundation/demos/text/LineBreakDemo.kt
 * https://developer.android.com/reference/kotlin/androidx/compose/ui/text/style/LineBreak
 */
private const val DEMO_TEXT = "This is an example text\n今日は自由が丘で焼き鳥を食べます。"
private val PRESET_NAME_STYLE = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp)

@Preview
@Composable
private fun TextLineBreakingExample() {
    val sliderState = rememberSliderState(
        value = 16f,
        trackRange = 8f..48f,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Font size: ${sliderState.value}")
        Slider(
            state = sliderState,
            onValueChange = { value -> sliderState.value = value },
        )

        Row(Modifier.fillMaxWidth()) {
            val textModifier = Modifier
                .wrapContentHeight()
                .padding(horizontal = 5.dp)
                .border(1.dp, Color.Gray)

            LINE_BREAK_OPTIONS.forEach { (presetName, preset) ->
                Text(
                    text = buildAnnotatedString {
                        withStyle(PRESET_NAME_STYLE) {
                            append(presetName)
                            append(":\n")
                        }
                        append(DEMO_TEXT)
                    },
                    modifier = textModifier.weight(1f),
                    style = TextStyle(
                        fontSize = sliderState.value.sp,
                        lineBreak = preset,
                    ),
                )
            }
        }
    }
}
