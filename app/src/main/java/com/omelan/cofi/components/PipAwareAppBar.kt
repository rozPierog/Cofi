package com.omelan.cofi.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.omelan.cofi.LocalPiPState
import com.omelan.cofi.R
import kotlinx.coroutines.launch

@Composable
fun createAppBarBehavior(
    topBarState: TopAppBarState = rememberTopAppBarState(),
): TopAppBarScrollBehavior {
    val decayAnimationSpec = rememberSplineBasedDecay<Float>()
    return TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = topBarState,
        flingAnimationSpec = decayAnimationSpec,
    )
}

data class AppBarBehaviorWithCollapse(
    val behavior: TopAppBarScrollBehavior,
    val collapse: () -> Unit,
)

@Composable
fun createAppBarBehaviorWithCollapse(): AppBarBehaviorWithCollapse {
    val topBarState = rememberTopAppBarState()
    val scrollBehavior = createAppBarBehavior(topBarState)
    val coroutineScope = rememberCoroutineScope()

    val animateCollapse: () -> Unit = {
        coroutineScope.launch {
            animate(
                initialValue = topBarState.heightOffset,
                targetValue = topBarState.heightOffsetLimit,
                block = { value, _ ->
                    topBarState.heightOffset = value
                },
            )
        }
    }
    return AppBarBehaviorWithCollapse(scrollBehavior, animateCollapse)
}

@Composable
fun PiPAwareAppBar(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit = {
        Text(
            text = stringResource(id = R.string.list_header),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    },
    navigationIcon: @Composable (() -> Unit) = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    if (!LocalPiPState.current) {
        LargeFlexibleTopAppBar(
            title = title,
            modifier = modifier.testTag("pip_app_bar"),
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
    }
}

@Composable
@Preview
private fun PiPAwareAppBarPreview() {
    PiPAwareAppBar(title = { Text(text = "test") })
}
