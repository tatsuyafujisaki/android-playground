package com.github.tatsuyafujisaki.androidplayground.ui.compose.media

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.tatsuyafujisaki.androidplayground.ui.compose.modifier.circleBorder

@Composable
private fun AsyncImageExample(
    url: String,
    modifier: Modifier = Modifier,
    circle: Boolean = false,
    border: BorderStroke? = null,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier
            .size(size = 200.dp)
            .circleBorder(isCircle = circle, border = border),
        contentScale = ContentScale.Crop,
    )
}

private const val url = "https://placehold.co/400/png"

@Preview
@Composable
private fun OnlineImageExamplePreview() {
    AsyncImageExample(url = url)
}

@Preview
@Composable
private fun OnlineCircularImageExamplePreview() {
    AsyncImageExample(
        url = url,
        circle = true,
    )
}

@Preview
@Composable
private fun OnlineBorderedImageExamplePreview() {
    AsyncImageExample(
        url = url,
        border = BorderStroke(width = 8.dp, color = Color.Red),
    )
}

@Preview
@Composable
private fun OnlineCircularBorderedImageExamplePreview() {
    AsyncImageExample(
        url = url,
        circle = true,
        border = BorderStroke(width = 8.dp, color = Color.Red),
    )
}
