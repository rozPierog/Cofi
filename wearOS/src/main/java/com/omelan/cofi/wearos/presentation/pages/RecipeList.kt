package com.omelan.cofi.wearos.presentation.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.*
import androidx.wear.compose.navigation.composable
import androidx.wear.tooling.preview.devices.WearDevices
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.omelan.cofi.share.model.Recipe
import com.omelan.cofi.share.model.RecipeIcon
import com.omelan.cofi.share.model.RecipeViewModel
import com.omelan.cofi.share.pages.Screen
import com.omelan.cofi.share.utils.getActivity
import com.omelan.cofi.wearos.R
import com.omelan.cofi.wearos.presentation.components.OpenOnPhoneConfirm
import com.omelan.cofi.wearos.presentation.components.RecipeListItem
import com.omelan.cofi.wearos.presentation.utils.WearUtils
import com.omelan.cofi.wearos.presentation.utils.screenName

fun NavGraphBuilder.recipeList(navController: NavHostController) {
    composable(Screen.List.screenName()) {
        RecipeList(
            goToDetails = { recipe ->
                navController.navigate(Screen.Details(recipe.id).screenName())
            },
            openSettings = {
                navController.navigate(Screen.Settings.screenName())
            },
        )
    }
}

@Composable
fun RecipeList(
    goToDetails: (Recipe) -> Unit, recipeViewModel: RecipeViewModel = viewModel(),
    openSettings: () -> Unit,
) {
    val recipes by recipeViewModel
        .getAllRecipes()
        .observeAsState(initial = listOf(null, null, null, null, null))
    RecipeList(recipes = recipes, goToDetails = goToDetails, openSettings = openSettings)
}

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun RecipeList(
    recipes: List<Recipe?>,
    goToDetails: (Recipe) -> Unit = {},
    openSettings: () -> Unit = {},
) {
    var showOpenPhoneAppItem by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    val mainActivity = LocalContext.current.getActivity()
    WearUtils.ObserveIfPhoneAppInstalled { hasPhoneApp ->
        showOpenPhoneAppItem = !hasPhoneApp
    }
    LaunchedEffect(recipes) {
        if (recipes.isEmpty()) {
            showOpenPhoneAppItem = true
        }
    }
    val lazyListState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }

    ScreenScaffold(
        scrollState = lazyListState,
        edgeButton = {
            EdgeButton(onClick = openSettings) {
                Icon(
                    painterResource(id = R.drawable.ic_settings),
                    contentDescription = "",
                )
            }
        },
        scrollIndicator = {
            ScrollIndicator(lazyListState)
        },
    ) {
        ScalingLazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .rotaryScrollable(
                        behavior = RotaryScrollableDefaults.behavior(lazyListState),
                        focusRequester = focusRequester,
                    ),
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (showOpenPhoneAppItem && mainActivity != null) {
                item {
                    Card(
                        onClick = {
                            WearUtils.openAppInStoreOnPhone(mainActivity) {
                                showConfirmation = true
                            }
                        },
                    ) {
                        Row {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(id = R.drawable.common_full_open_on_phone),
                                contentDescription = "",
                            )
                            Text(text = stringResource(R.string.wear_os_install_on_phone))
                        }
                    }
                }
            }
            items(recipes) {
                RecipeListItem(recipe = it) {
                    if (it != null) goToDetails(it)
                }
            }
        }
        OpenOnPhoneConfirm(
            isVisible = showConfirmation,
            onTimeout = { showConfirmation = false },
        )
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
private fun DefaultPreview() {
    val recipes =
        listOf(
            Recipe(
                id = 1,
                name = stringResource(R.string.prepopulate_v60_name),
                description = stringResource(R.string.prepopulate_v60_description),
                recipeIcon = RecipeIcon.V60,
            ),
            Recipe(
                id = 2,
                name = stringResource(R.string.prepopulate_frenchPress_name),
                description = stringResource(R.string.prepopulate_frenchPress_description),
                recipeIcon = RecipeIcon.FrenchPress,
            ),
            Recipe(
                id = 3,
                name = stringResource(R.string.prepopulate_chemex_name),
                description = stringResource(R.string.prepopulate_chemex_description),
                recipeIcon = RecipeIcon.Chemex,
            ),
            Recipe(
                id = 4,
                name = stringResource(R.string.prepopulate_aero_name),
                description = stringResource(R.string.prepopulate_aero_description),
                recipeIcon = RecipeIcon.AeroPress,
            ),
            Recipe(
                id = 5,
                name = stringResource(R.string.prepopulate_clever_dripper_name),
                description = stringResource(R.string.prepopulate_clever_dripper_description),
                recipeIcon = RecipeIcon.V60,
            ),
        )
    RecipeList(recipes)
}
