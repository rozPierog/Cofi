package com.omelan.cofi

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.omelan.cofi.model.PreferencesDataStore
import com.omelan.cofi.pages.addRecipe
import com.omelan.cofi.pages.details.recipeDetails
import com.omelan.cofi.pages.list.recipeList
import com.omelan.cofi.pages.recipeEdit
import com.omelan.cofi.pages.settings.settings
import com.omelan.cofi.share.model.AppDatabase
import com.omelan.cofi.share.pages.Screen
import com.omelan.cofi.ui.CofiTheme
import com.omelan.cofi.utils.*
import kotlinx.coroutines.launch

val LocalPiPState =
    staticCompositionLocalOf<Boolean> {
        error("AmbientPiPState value not available.")
    }

const val APP_DEEP_LINK = "https://rozpierog.github.io"

@ExperimentalMaterial3WindowSizeClassApi
class MainActivity : AppCompatActivity() {
    private val mainActivityViewModel: MainActivityViewModel by viewModels()
    private val dataStore by lazy { PreferencesDataStore(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        setTheme(R.style.Theme_Cofi)
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(this)

        this.setContent(null) {
            MainNavigation(db)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.getPiPSetting().collect {
                    mainActivityViewModel.setIsPiPEnabled(it)
                }
            }
        }

        addOnNewIntentListener { intent ->
            mainActivityViewModel.setIntent(intent)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                WearUtils.observeChangesAndSendToWear(this@MainActivity)
            }
        }
    }

    private val onTimerRunning: (Boolean) -> Unit = { isRunning ->
        mainActivityViewModel.setCanGoToPiP(isRunning)
        if (isRunning) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            blockPip()
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun blockPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                setPictureInPictureParams(
                    PictureInPictureParams.Builder().setAutoEnterEnabled(false).build(),
                )
            } catch (e: IllegalStateException) {
                if (BuildConfig.DEBUG) {
                    Log.e("blockPip", "Tried to block pip but couldn't ${e.message}")
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    @Composable
    fun MainNavigation(db: AppDatabase) {
        val navController = rememberNavController()
        val isInPiP by mainActivityViewModel.pipState.observeAsState(false)
        val windowSizeClass = calculateWindowSizeClass(this)
        val intent by mainActivityViewModel.intent.observeAsState()
        LaunchedEffect(intent) {
            navController.handleDeepLink(intent)
        }
        CofiTheme {
            CompositionLocalProvider(
                LocalPiPState provides isInPiP,
            ) {
                NavHost(
                    navController,
                    startDestination = Screen.List,
                    modifier = Modifier.background(MaterialTheme.colorScheme.background),
                    enterTransition = {
                        scaleIn(
                            animationSpec =
                                tween(
                                    durationMillis = 100,
                                    delayMillis = 35,
                                ),
                            initialScale = 1.1F,
                        ) + slideIn(AnimatedContentTransitionScope.SlideDirection.End)
                    },
                    exitTransition = {
                        scaleOut(targetScale = 0.9F) +
                            slideOut(AnimatedContentTransitionScope.SlideDirection.Start)
                    },
                    popEnterTransition = {
                        scaleIn(
                            animationSpec =
                                tween(
                                    durationMillis = 100,
                                    delayMillis = 35,
                                ),
                            initialScale = 1.1F,
                        ) + slideIn(AnimatedContentTransitionScope.SlideDirection.Start)
                    },
                    popExitTransition = {
                        scaleOut(targetScale = 0.9F) +
                            slideOut(AnimatedContentTransitionScope.SlideDirection.End)
                    },
                    predictivePopEnterTransition = { _ ->
                        scaleIn(initialScale = 1.1f, animationSpec = tween(TWEEN_DURATION)) +
                            slideIn(AnimatedContentTransitionScope.SlideDirection.Start)
                    },
                    predictivePopExitTransition = { _ ->
                        scaleOut(targetScale = 0.9f, animationSpec = tween(TWEEN_DURATION)) +
                            slideOut(AnimatedContentTransitionScope.SlideDirection.End)
                    },
                ) {
                    recipeList(navController = navController)
                    recipeDetails(navController, onTimerRunning, windowSizeClass, db)
                    recipeEdit(navController)
                    addRecipe(navController)
                    settings(navController)
                }
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        }
        mainActivityViewModel.setIsInPiP(isInPictureInPictureMode)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (mainActivityViewModel.canGoToPiP.value == true &&
            mainActivityViewModel.isPiPEnabled.value == true &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
        }
    }

    override fun onResume() {
        onResumedCompat()
        super.onResume()
    }

    private fun onResumedCompat() {
        val currentPiPStatus = mainActivityViewModel.canGoToPiP.value ?: false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            currentPiPStatus &&
            !checkPiPPermission(this)
        ) {
            setPictureInPictureParams(
                PictureInPictureParams.Builder().setAutoEnterEnabled(false).build(),
            )
        }
    }
}
