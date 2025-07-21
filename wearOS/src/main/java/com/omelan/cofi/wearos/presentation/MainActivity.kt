package com.omelan.cofi.wearos.presentation

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.navigation.navigation
import androidx.wear.compose.foundation.rememberSwipeToDismissBoxState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.compose.navigation.rememberSwipeDismissableNavHostState
import com.omelan.cofi.share.pages.Screen
import com.omelan.cofi.wearos.presentation.components.KeyEventHandler
import com.omelan.cofi.wearos.presentation.pages.details.recipeDetails
import com.omelan.cofi.wearos.presentation.pages.recipeList
import com.omelan.cofi.wearos.presentation.pages.settings.LicensesList
import com.omelan.cofi.wearos.presentation.pages.settings.Settings
import com.omelan.cofi.wearos.presentation.theme.CofiTheme
import com.omelan.cofi.wearos.presentation.utils.screenName

class MainActivity : FragmentActivity() {
    private val keyEventHandlers = mutableListOf<KeyEventHandler>()
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return keyEventHandlers.reversed().any { it(keyCode, event) } ||
                super.onKeyDown(keyCode, event)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()

        setContent {
            val edgeSwipeToDismissBoxState = rememberSwipeToDismissBoxState()
            val swipeDismissableNavHostState =
                rememberSwipeDismissableNavHostState(edgeSwipeToDismissBoxState)
            val navController = rememberSwipeDismissableNavController()
            CompositionLocalProvider(LocalKeyEventHandlers provides keyEventHandlers) {
                CofiTheme {
                    AppScaffold(
                        modifier = Modifier.background(Color.Black)
                    ) {
                            SwipeDismissableNavHost(
                                navController = navController,
                                state = swipeDismissableNavHostState,
                                startDestination = Screen.List.screenName(),
                            ) {
                                recipeList(navController)
                                recipeDetails(edgeSwipeToDismissBoxState, window)
                                navigation(
                                    Screen.SettingsApp.screenName(),
                                    route = Screen.Settings.screenName(),
                                ) {
                                    composable(Screen.SettingsApp.screenName()) {
                                        Settings(
                                            navigateToLicenses = {
                                                navController.navigate(Screen.Licenses.screenName())
                                            },
                                        )
                                    }
                                    composable(Screen.Licenses.screenName()) {
                                        LicensesList()
                                    }
                                }
                            }
                        }
                }
            }
        }
    }
}

val LocalKeyEventHandlers = compositionLocalOf<MutableList<KeyEventHandler>?> {
    null
}
