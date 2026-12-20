package com.omelan.cofi.wearos.presentation.utils

import com.omelan.cofi.share.pages.Screen

inline fun <reified T : Screen> T.screenName() =
    T::class.simpleName
        ?: throw IllegalArgumentException("Type must have a simple name")

fun Screen.Details.screenName() = "${this::class.simpleName}/$id"
