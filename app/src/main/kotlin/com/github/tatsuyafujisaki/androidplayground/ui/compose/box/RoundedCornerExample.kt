package com.github.tatsuyafujisaki.androidplayground.ui.compose.box

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
private fun RoundedCornerExample(modifier: Modifier = Modifier) {
    Box(
        modifier =
        modifier
            .size(100.dp)
            .background(Color.Red)
            .background(color = Color.Blue, shape = RoundedCornerShape(4.dp)),
    )
}
