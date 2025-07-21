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
import com.omelan.cofi.pages.settings.licenses.LicensesList
import com.omelan.cofi.share.pages.Screen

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
    navigation<Screen.Settings>(Screen.SettingsApp) {
        composable<Screen.SettingsApp> {
            AppSettings(
                goBack = goBack,
                goToAbout = {
                    navController.navigate(Screen.SettingsAbout)
                },
                goToBackupRestore = {
                    navController.navigate(Screen.SettingsBackupRestore)
                },
                goToTimerSettings = {
                    navController.navigate(Screen.SettingsTimer)
                },
                gotToAppearance = {
                    navController.navigate(Screen.SettingsAppearance)
                },
            )
        }
        composable<Screen.SettingsTimer> {
            TimerSettings(goBack = goBack)
        }
        composable<Screen.SettingsBackupRestore> {
            BackupRestoreSettings(
                goBack = goBack,
                goToRoot = {
                    navController.navigate(Screen.SettingsApp) {
                        popUpTo(Screen.SettingsApp) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable<Screen.SettingsAbout> {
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
        composable<Screen.SettingsAppearance> {
            AppearanceSettings(goBack = goBack)
        }
    }
}
