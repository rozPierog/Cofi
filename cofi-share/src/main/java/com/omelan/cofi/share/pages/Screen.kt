package com.omelan.cofi.share.pages

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object List : Screen

    @Serializable
    data class Details(
        val id: Int,
    ) : Screen

    @Serializable
    data class Edit(
        val id: Int,
    ) : Screen

    @Serializable
    data object Add : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object SettingsApp : Screen

    @Serializable
    data object SettingsTimer : Screen

    @Serializable
    data object SettingsBackupRestore : Screen

    @Serializable
    data object SettingsAppearance : Screen

    @Serializable
    data object SettingsAbout : Screen

    @Serializable
    data object Licenses : Screen
}
