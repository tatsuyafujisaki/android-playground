package com.github.tatsuyafujisaki.androidplayground.ui.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.github.tatsuyafujisaki.androidplayground.R
import com.github.tatsuyafujisaki.androidplayground.data.MyRemoteConfig
import com.github.tatsuyafujisaki.androidplayground.network.JsonPlaceholderService
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.MainScreen
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.SecondScreen
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.ThirdScreen
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.get
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.hilt.android.AndroidEntryPoint
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var json: Json

    @Inject
    lateinit var jsonPlaceholderService: JsonPlaceholderService

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val backStack = rememberNavBackStack(Screen.Main)
            val currentDestination = backStack.lastOrNull() as? Screen

            val items = listOf(
                Screen.Main,
                Screen.Second,
                Screen.Third,
            )

            MaterialTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                currentDestination?.let {
                                    Text(text = stringResource(it.resourceId))
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            items.forEach { screen ->
                                NavigationBarItem(
                                    icon = {
                                        Icon(
                                            painter = painterResource(id = screen.iconId),
                                            contentDescription = null
                                        )
                                    },
                                    label = { Text(stringResource(screen.resourceId)) },
                                    selected = currentDestination == screen,
                                    onClick = {
                                        if (currentDestination != screen) {
                                            backStack.clear()
                                            backStack.add(screen)
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavDisplay(
                        backStack = backStack,
                        modifier = Modifier.padding(innerPadding),
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = entryProvider {
                            entry<Screen.Main> {
                                MainScreen(
                                    onClick = {
                                        backStack.add(Screen.Third)
                                    }
                                )
                            }
                            entry<Screen.Second> { SecondScreen() }
                            entry<Screen.Third> { ThirdScreen() }
                        }
                    )
                }
            }
        }

        lifecycleScope.launch {
            try {
                jsonPlaceholderService.deleteAlbum(id = 1)
            } catch (e: IOException) {
                Log.w(TAG, "Failed to delete the album because of a network error.", e)
            } catch (e: HttpException) {
                Log.w(TAG, "Failed to delete the album because of an HTTP error.", e)
            }
        }

        lifecycleScope.launch {
            doRemoteConfigStuff()
        }
    }

    private suspend fun doRemoteConfigStuff() {
        val remoteConfig = Firebase.remoteConfig

        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds = 0
            },
        ).await()

        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults).await()

        try {
            remoteConfig.fetchAndActivate().await()
            val myRemoteConfig =
                json.decodeFromString<MyRemoteConfig>(remoteConfig["my_key"].asString())
            Log.d(TAG, myRemoteConfig.toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch and activate remote config.", e)
        }
    }

    @Serializable
    sealed class Screen(
        @param:StringRes val resourceId: Int,
        @param:DrawableRes val iconId: Int,
    ) : NavKey {
        @Serializable
        data object Main : Screen(R.string.main, R.drawable.baseline_home_24)

        @Serializable
        data object Second : Screen(R.string.second, R.drawable.baseline_explore_24)

        @Serializable
        data object Third : Screen(R.string.third, R.drawable.baseline_account_circle_24)
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
