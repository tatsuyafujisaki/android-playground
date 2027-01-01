package com.github.tatsuyafujisaki.androidplayground.ui.compose

import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(showBackground = true)
@Composable
private fun TopAppBarExample() {
    TopAppBar(
        title = {
            Text("Title")
        },
        actions = {
            Text("Action1")
            Text("Action2")
        },
    )
}
