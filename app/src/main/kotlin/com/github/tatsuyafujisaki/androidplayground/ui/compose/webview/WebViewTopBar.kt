package com.github.tatsuyafujisaki.androidplayground.ui.compose.webview

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.github.tatsuyafujisaki.androidplayground.R

@Composable
fun WebViewTopBar(
    title: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onNavigationIconClick: () -> Unit,
    onBackClick: () -> Unit,
    onReloadClick: () -> Unit,
    onForwardClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onNavigationIconClick) {
                Icon(
                    painter = painterResource(R.drawable.close_24),
                    contentDescription = null,
                )
            }
        },
        actions = {
            IconButton(
                onClick = onBackClick,
                enabled = canGoBack,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back_24),
                    contentDescription = null,
                )
            }
            IconButton(onReloadClick) {
                Icon(
                    painter = painterResource(R.drawable.refresh_24),
                    contentDescription = null,
                )
            }
            IconButton(
                onClick = onForwardClick,
                enabled = canGoForward,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_forward_24),
                    contentDescription = null,
                )
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun WebViewTopBarPreview() {
    WebViewTopBar(
        title = "Title",
        canGoBack = true,
        canGoForward = false,
        onNavigationIconClick = {},
        onBackClick = {},
        onReloadClick = {},
        onForwardClick = {},
    )
}
