package com.omelan.cofi.pages.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.omelan.cofi.R
import com.omelan.cofi.components.ItemShape
import com.omelan.cofi.components.PiPAwareAppBar
import com.omelan.cofi.components.RecipeItem
import com.omelan.cofi.components.createAppBarBehavior
import com.omelan.cofi.share.model.RecipeViewModel
import com.omelan.cofi.share.model.StepsViewModel
import com.omelan.cofi.share.pages.Screen
import com.omelan.cofi.ui.Spacing
import com.omelan.cofi.utils.FabType
import com.omelan.cofi.utils.getDefaultPadding

fun NavGraphBuilder.recipeList(navController: NavController) {
    composable<Screen.List> {
        RecipeList(
            navigateToRecipe = { recipeId ->
                navController.navigate(
                    Screen.Details(recipeId),
                )
            },
            addNewRecipe = { navController.navigate(Screen.Add) },
            goToSettings = { navController.navigate(Screen.Settings) },
        )
    }
}

@Composable
fun RecipeList(
    navigateToRecipe: (recipeId: Int) -> Unit,
    addNewRecipe: () -> Unit,
    goToSettings: () -> Unit,
    recipeViewModel: RecipeViewModel = viewModel(),
    stepsViewModel: StepsViewModel = viewModel(),
) {
    val size = LocalWindowInfo.current.containerSize
    val width = with(LocalDensity.current) { size.width.toDp() }
    val recipes by recipeViewModel.getAllRecipes().observeAsState(initial = emptyList())
    val steps by stepsViewModel.getAllSteps().observeAsState(initial = emptyList())
    val stepsByRecipe by remember(steps) {
        mutableStateOf(steps.groupBy { it.recipeId })
    }
    val scrollBehavior = createAppBarBehavior()
    val isFabExpanded by remember {
        computedStateOf {
            scrollBehavior.state.collapsedFraction < 0.9
        }
    }
    val isMultiColumn by remember(width) {
        derivedStateOf { width > 600.dp }
    }
    val lazyGridState = rememberLazyGridState()
    val headerInfoBox =
        createRecipeListHeaderInfo(
            animateToTop = {
                lazyGridState.animateScrollToItem(0)
            },
        )
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            PiPAwareAppBar(
                actions = {
                    IconButton(onClick = goToSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = null)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = addNewRecipe,
                expanded = isFabExpanded,
                modifier = Modifier.navigationBarsPadding(),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        tint = LocalContentColor.current,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(text = stringResource(R.string.recipe_create_title))
                },
            )
        },
    ) {
        LazyVerticalGrid(
            contentPadding = getDefaultPadding(it, FabType.Normal),
            verticalArrangement =
                Arrangement.spacedBy(
                    if (isMultiColumn) {
                        Spacing.normal
                    } else {
                        Spacing.small
                    },
                ),
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.background),
            columns = if (isMultiColumn) GridCells.Fixed(2) else GridCells.Fixed(1),
            horizontalArrangement = Arrangement.spacedBy(Spacing.normal),
            state = lazyGridState,
        ) {
            headerInfoBox()
            itemsIndexed(
                recipes,
                key = { _, recipe -> recipe.id },
                contentType = { _, _ -> "recipe" },
            ) { index, recipe ->
                RecipeItem(
                    recipe = recipe,
                    onPress = navigateToRecipe,
                    shape =
                        when {
                            recipes.size == 1 || isMultiColumn -> ItemShape.Only
                            index == 0 -> ItemShape.First
                            index == recipes.lastIndex -> ItemShape.Last
                            else -> ItemShape.Middle
                        },
                    allSteps = stepsByRecipe[recipe.id] ?: emptyList(),
                )
            }
        }
    }
}

@Preview
@Composable
private fun RecipeListPreview() {
    RecipeList(
        navigateToRecipe = {},
        addNewRecipe = {},
        goToSettings = {},
    )
}
