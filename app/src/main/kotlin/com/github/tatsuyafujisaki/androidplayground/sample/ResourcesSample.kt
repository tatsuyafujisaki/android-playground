package com.github.tatsuyafujisaki.androidplayground.sample

import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.core.content.getSystemService

object ResourcesSample {
    fun dpToPixel(resources: Resources, dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    fun pixelToDp(resources: Resources, pixel: Int): Int =
        (pixel / resources.displayMetrics.density).toInt()

    @Composable
    fun dpToPixel(dp: Dp): Float = with(LocalDensity.current) { dp.toPx() }

    @Composable
    fun pixelToDp(pixel: Float): Dp = with(LocalDensity.current) { pixel.toDp() }

    object WindowMetricsSample {
        fun getWindowBounds(context: Context): Rect? =
            context.getSystemService<WindowManager>()?.currentWindowMetrics?.bounds
    }
}
