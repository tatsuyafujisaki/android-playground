package com.github.tatsuyafujisaki.androidplayground.enums

import android.view.WindowInsets

enum class SystemNavigation {
    BUTTON,
    GESTURE,
    ;

    companion object {
        fun from(windowInsets: WindowInsets): SystemNavigation {
            val tappableInsets = windowInsets.getInsets(WindowInsets.Type.tappableElement())
            return if (
                tappableInsets.bottom == 0 &&
                tappableInsets.left == 0 &&
                tappableInsets.right == 0
            ) {
                GESTURE
            } else {
                BUTTON
            }
        }
    }
}
