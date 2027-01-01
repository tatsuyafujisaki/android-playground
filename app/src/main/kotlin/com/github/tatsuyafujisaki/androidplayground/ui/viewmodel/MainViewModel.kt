package com.github.tatsuyafujisaki.androidplayground.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.tatsuyafujisaki.androidplayground.BuildConfig
import com.github.tatsuyafujisaki.androidplayground.R
import com.github.tatsuyafujisaki.androidplayground.data.MyRemoteConfig
import com.github.tatsuyafujisaki.androidplayground.network.JsonPlaceholderService
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.get
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@HiltViewModel
class MainViewModel @Inject constructor(
    private val json: Json,
    private val jsonPlaceholderService: JsonPlaceholderService,
) : ViewModel() {
    private val _stateFlow = MutableStateFlow("")
    val stateFlow: StateFlow<String> = _stateFlow.asStateFlow()

    private var hasInitialized = false

    fun initialize() {
        if (hasInitialized) return
        hasInitialized = true

        viewModelScope.launch {
            deleteAlbum()
        }
        viewModelScope.launch {
            fetchRemoteConfig()
        }
    }

    fun setMyStateFlow(something: String) {
        _stateFlow.value = something
    }

    private suspend fun deleteAlbum() {
        try {
            jsonPlaceholderService.deleteAlbum(id = 1)
        } catch (e: IOException) {
            Log.w(TAG, "Failed to delete the album because of a network error.", e)
        } catch (e: HttpException) {
            Log.w(TAG, "Failed to delete the album because of an HTTP error.", e)
        }
    }

    private suspend fun fetchRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig

        if (BuildConfig.DEBUG) {
            remoteConfig.setConfigSettingsAsync(
                remoteConfigSettings {
                    minimumFetchIntervalInSeconds = 0
                },
            ).await()
        }

        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults).await()

        try {
            val activated = remoteConfig.fetchAndActivate().await()
            val myRemoteConfig =
                json.decodeFromString<MyRemoteConfig>(remoteConfig["my_key"].asString())
            Log.d(TAG, "Remote config activated=$activated: $myRemoteConfig")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch and activate remote config.", e)
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}
