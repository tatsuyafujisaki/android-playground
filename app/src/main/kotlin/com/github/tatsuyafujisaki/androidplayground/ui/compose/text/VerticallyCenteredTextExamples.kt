package com.github.tatsuyafujisaki.androidplayground.ui.compose.text

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.LoremIpsum
import com.github.tatsuyafujisaki.androidplayground.R

@Preview(showBackground = true)
@Composable
private fun VerticallyCenteredTextExample1(
    @PreviewParameter(LoremIpsum::class) text: String,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            // centers the text vertically.
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .weight(1f),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Icon(
            painter = painterResource(R.drawable.arrow_forward_24),
            contentDescription = null,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VerticallyCenteredTextExample2(
    @PreviewParameter(LoremIpsum::class) text: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        // centers children vertically.
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Icon(
            painter = painterResource(R.drawable.arrow_forward_24),
            contentDescription = null,
        )
    }
}
