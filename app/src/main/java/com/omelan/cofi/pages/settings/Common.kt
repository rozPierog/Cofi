package com.omelan.cofi.pages.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.omelan.cofi.pages.Screen
import com.omelan.cofi.pages.settings.licenses.LicensesList

fun Modifier.settingsItemModifier(
    onClick: () -> Unit,
    enabled: Boolean = true,
    unlimitedHeight: Boolean = false,
) = composed {
    val modifier = this.clickable(
        onClick = onClick,
        role = Role.Button,
        enabled = enabled,
    )
    if (unlimitedHeight) {
        return@composed modifier
    }
    return@composed modifier.height(56.dp)
}

fun NavGraphBuilder.settings(
    navController: NavController,
    goBack: () -> Unit = {
        navController.popBackStack()
    },
) {
    navigation<Screen.Settings>(Screen.App) {
        composable<Screen.App> {
            AppSettings(
                goBack = goBack,
                goToAbout = {
                    navController.navigate(Screen.About)
                },
                goToBackupRestore = {
                    navController.navigate(Screen.BackupRestore)
                },
                goToTimerSettings = {
                    navController.navigate(Screen.Timer)
                },
                gotToAppearance = {
                    navController.navigate(Screen.Appearance)
                },
            )
        }
        composable<Screen.Timer> {
            TimerSettings(goBack = goBack)
        }
        composable<Screen.BackupRestore> {
            BackupRestoreSettings(
                goBack = goBack,
                goToRoot = {
                    navController.navigate(Screen.App) {
                        popUpTo(Screen.App) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable<Screen.About> {
            AppSettingsAbout(
                goBack = goBack,
                openLicenses = {
                    navController.navigate(Screen.Licenses)
                },
            )
        }
        composable<Screen.Licenses> {
            LicensesList(goBack = goBack)
        }
        composable<Screen.Appearance> {
            AppearanceSettings(goBack = goBack)
        }
    }
}
