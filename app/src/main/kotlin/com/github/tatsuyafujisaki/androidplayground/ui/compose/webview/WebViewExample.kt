package com.github.tatsuyafujisaki.androidplayground.ui.compose.webview

import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewExample(
    title: String,
    url: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val currentOnClick by rememberUpdatedState(onClick)
    val goBack: () -> Unit = {
        val view = webView
        if (view != null && view.canGoBack()) view.goBack() else onBack()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            WebViewTopBar(
                title = title,
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                onNavigationIconClick = onBack,
                onBackClick = goBack,
                onReloadClick = { webView?.reload() },
                onForwardClick = { webView?.goForward() },
            )
        },
    ) { paddingValues ->
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    settings.javaScriptEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun doUpdateVisitedHistory(
                            view: WebView?,
                            url: String?,
                            isReload: Boolean,
                        ) {
                            canGoBack = view?.canGoBack() == true
                            canGoForward = view?.canGoForward() == true
                        }
                    }
                    val gestureDetector = GestureDetector(
                        context,
                        object : GestureDetector.SimpleOnGestureListener() {
                            override fun onSingleTapUp(e: MotionEvent): Boolean {
                                val onTap = currentOnClick ?: return false
                                onTap()
                                return true
                            }
                        },
                    )
                    setOnTouchListener { v, event ->
                        if (currentOnClick != null && gestureDetector.onTouchEvent(event)) {
                            v.performClick()
                        }
                        false
                    }
                    webView = this
                }
            },
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            onRelease = {
                it.stopLoading()
                it.destroy()
                webView = null
            },
            update = {
                if (it.tag != url) {
                    it.tag = url
                    it.loadUrl(url)
                }
            },
        )
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = canGoBack,
        onBackCompleted = goBack,
    )
}

@Preview
@Composable
private fun WebViewExamplePreview() {
    WebViewExample(
        title = "Title",
        url = "https://news.google.com",
        onBack = {},
    )
}
