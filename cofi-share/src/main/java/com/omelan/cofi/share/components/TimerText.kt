package com.omelan.cofi.share.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.omelan.cofi.share.R
import com.omelan.cofi.share.model.Step
import com.omelan.cofi.share.utils.toStringDuration
import com.omelan.cofi.share.utils.toStringShort
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ColumnScope.TimerValue(
    currentStep: Step,
    progress: () -> Float,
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
            val stepValue = it.value ?: return@AnimatedContent
            val currentProgress by rememberUpdatedState(progress)

            val targetValue = stepValue * weightMultiplier + alreadyDoneWeight
            val targetString =
                remember(stepValue, weightMultiplier, alreadyDoneWeight) {
                    targetValue.toStringShort()
                }
            val hasDecimals = '.' in targetString || ',' in targetString
            val displayedUnit =
                remember(
                    stepValue,
                    weightMultiplier,
                    alreadyDoneWeight,
                    hasDecimals,
                ) {
                    derivedStateOf {
                        val current =
                            stepValue * currentProgress() * weightMultiplier + alreadyDoneWeight

                        if (hasDecimals) {
                            (current * 10f).roundToInt()
                        } else {
                            current.roundToInt()
                        }
                    }
                }
            val unit = displayedUnit.value

            val currentString =
                remember(unit, hasDecimals) {
                    formatDisplayedUnit(unit, hasDecimals)
                }

            textComponent(
                stringResource(
                    id = R.string.timer_progress_weight,
                    currentString,
                    targetString,
                ),
            )
        }
    }
}

fun formatDisplayedUnit(
    unit: Int,
    hasDecimals: Boolean,
    decimalSeparator: Char = '.',
): String {
    if (!hasDecimals) return unit.toString()

    val magnitude = abs(unit.toLong())
    val whole = magnitude / 10
    val fraction = magnitude % 10

    return buildString {
        append(whole)
        append(decimalSeparator)
        append(fraction)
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
    progress: () -> Float,
    paddingHorizontal: Dp,
    modifier: Modifier = Modifier,
    textComponent: @Composable (String) -> Unit = {},
) {
    val currentProgress by rememberUpdatedState(progress)
    val currentTextComponent =
        remember(textComponent) {
            movableContentOf { string: String -> textComponent(string) }
        }
    if (currentStep.time == null) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier =
                modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = paddingHorizontal),
        ) {
            currentTextComponent(stringResource(id = R.string.recipe_details_noTime))
        }
        return
    }
    val displayMs by remember(currentStep.time, showMillis) {
        derivedStateOf {
            val displayUnitMs = if (showMillis) 10 else 1_000
            ((currentStep.time * currentProgress()).toInt() / displayUnitMs) * displayUnitMs
        }
    }

    val text =
        remember(displayMs, showMillis) {
            displayMs.toStringDuration(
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
        currentTextComponent(text)
    }
}
