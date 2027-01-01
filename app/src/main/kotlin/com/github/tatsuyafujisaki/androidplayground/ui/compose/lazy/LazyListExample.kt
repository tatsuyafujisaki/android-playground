package com.github.tatsuyafujisaki.androidplayground.ui.compose.lazy

import android.util.Log
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LazyListExample(modifier: Modifier = Modifier) {
    val lazyListState = rememberLazyListState()

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemIndex }.collect {
            Log.d("👀", "firstVisibleItemIndex = $it")
        }
    }

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemScrollOffset }.collect {
            Log.d("👀", "firstVisibleItemScrollOffset = $it")
        }
    }

    LazyColumn(
        modifier = modifier,
        state = lazyListState,
    ) {
        items(
            count = 100,
            key = { it },
        ) {
            Text(text = "Item $it")
        }
    }
}

@Preview
@Composable
private fun LazyListExamplePreview() {
    LazyListExample()
}
