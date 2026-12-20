package com.omelan.cofi.share.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.omelan.cofi.share.R
import com.omelan.cofi.share.model.Step
import com.omelan.cofi.share.utils.roundToDecimals
import com.omelan.cofi.share.utils.toStringDuration
import com.omelan.cofi.share.utils.toStringShort
import kotlin.math.roundToInt

@Composable
fun ColumnScope.TimerValue(
    currentStep: Step,
    animatedProgressValue: Float,
    modifier: Modifier = Modifier,
    weightMultiplier: Float = 1f,
    alreadyDoneWeight: Float = 0f,
    textComponent: @Composable (text: String) -> Unit,
) {
    Box(modifier = modifier.align(Alignment.CenterHorizontally)) {
        AnimatedContent(
            targetState = currentStep,
            contentAlignment = Alignment.Center,
            transitionSpec =
                slideUpDown { target, initial ->
                    (target.orderInRecipe ?: 0) > (initial.orderInRecipe ?: 0)
                },
            label = "animated_timer_value",
        ) {
            val currentStepValue = it.value ?: return@AnimatedContent
            val currentValueFromProgress =
                remember(currentStepValue, animatedProgressValue) {
                    (currentStepValue * animatedProgressValue)
                }
            val currentValueWithMultiplier =
                remember(currentValueFromProgress, weightMultiplier) {
                    (currentValueFromProgress * weightMultiplier) + alreadyDoneWeight
                }
            val currentTargetValue by remember(currentStepValue, weightMultiplier) {
                derivedStateOf {
                    (currentStepValue * weightMultiplier) + alreadyDoneWeight
                }
            }
            val targetString = currentTargetValue.toStringShort()
            val shouldShowDecimals by remember {
                derivedStateOf {
                    targetString.contains(".")
                }
            }
            val currentValueString: Number =
                if (shouldShowDecimals) {
                    currentValueWithMultiplier.roundToDecimals()
                } else {
                    currentValueWithMultiplier.roundToInt()
                }
            textComponent(
                stringResource(
                    id = R.string.timer_progress_weight,
                    currentValueString,
                    targetString,
                ),
            )
        }
    }
}

@Composable
fun StepNameText(
    currentStep: Step,
    paddingHorizontal: Dp,
    timeMultiplier: Float = 1f,
    textComponent: @Composable (String) -> Unit = {},
) {
    AnimatedContent(
        targetState = currentStep,
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingHorizontal),
        transitionSpec =
            slideUpDown { target, initial ->
                (target.orderInRecipe ?: 0) > (initial.orderInRecipe ?: 0)
            },
        label = "animated_timer_text",
    ) {
        textComponent(
            if (it.time != null) {
                stringResource(
                    id = R.string.timer_step_name_time,
                    it.name,
                    ((it.time * timeMultiplier) / 1000).toStringShort(),
                )
            } else {
                it.name
            },
        )
    }
}

@Composable
fun ColumnScope.TimeText(
    currentStep: Step,
    showMillis: Boolean,
    animatedProgressValue: Float,
    paddingHorizontal: Dp,
    modifier: Modifier = Modifier,
    textComponent: @Composable (String) -> Unit = {},
) {
    val durationInString =
        if (currentStep.time == null) {
            stringResource(id = R.string.recipe_details_noTime)
        } else {
            val duration = (currentStep.time * animatedProgressValue).toInt()
            duration.toStringDuration(
                padMillis = true,
                padMinutes = true,
                padSeconds = true,
                showMillis = showMillis,
            )
        }
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier =
            modifier
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = paddingHorizontal),
    ) {
        textComponent(
            durationInString,
        )
    }
}
