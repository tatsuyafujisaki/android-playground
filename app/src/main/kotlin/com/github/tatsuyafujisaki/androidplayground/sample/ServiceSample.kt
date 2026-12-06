package com.github.tatsuyafujisaki.androidplayground.sample

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.PowerManager
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService

enum class MyNetworkType {
    WIFI,
    CELLULAR,
    UNKNOWN,
}

fun getMemoryInfo(context: Context): ActivityManager.MemoryInfo? =
    context.getSystemService<ActivityManager>()?.let { activityManager ->
        ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
    }

fun getInputMethodManager(context: Context): InputMethodManager? =
    context.getSystemService<InputMethodManager>()

fun getNetworkType(context: Context): MyNetworkType {
    val capabilities = getActiveNetworkCapabilities(context)

    return when {
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> MyNetworkType.WIFI
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> MyNetworkType.CELLULAR
        else -> MyNetworkType.UNKNOWN
    }
}

fun isNetworkAvailable(context: Context): Boolean =
    getActiveNetworkCapabilities(context)?.run {
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } ?: false

fun isInteractive(context: Context): Boolean =
    context.getSystemService<PowerManager>()?.isInteractive == true

private fun getActiveNetworkCapabilities(context: Context): NetworkCapabilities? =
    context.getSystemService<ConnectivityManager>()?.let { connectivityManager ->
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    }
