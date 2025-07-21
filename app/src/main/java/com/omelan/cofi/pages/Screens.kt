package com.omelan.cofi.pages

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object List : Screen

    @Serializable
    data class Details(val id: Int) : Screen

    @Serializable
    data class Edit(val id: Int) : Screen

    @Serializable
    data object Add : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object App : Screen

    @Serializable
    data object Timer : Screen

    @Serializable
    data object BackupRestore : Screen

    @Serializable
    data object Appearance : Screen

    @Serializable
    data object About : Screen

    @Serializable
    data object Licenses : Screen

}
