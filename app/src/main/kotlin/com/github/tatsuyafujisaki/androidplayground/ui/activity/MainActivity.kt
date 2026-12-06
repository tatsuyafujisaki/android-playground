package com.github.tatsuyafujisaki.androidplayground.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.github.tatsuyafujisaki.androidplayground.R
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.MainScreen
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.SecondScreen
import com.github.tatsuyafujisaki.androidplayground.ui.compose.screen.ThirdScreen
import com.github.tatsuyafujisaki.androidplayground.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initialize()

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
}
