@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.omelan.cofi.components

import android.annotation.SuppressLint
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.math.MathUtils
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omelan.cofi.R
import com.omelan.cofi.model.PreferencesDataStore
import com.omelan.cofi.model.WAVY_TIMER_ENABLED_DEFAULT_VALUE
import com.omelan.cofi.share.components.StepNameText
import com.omelan.cofi.share.components.TimeText
import com.omelan.cofi.share.components.TimerValue
import com.omelan.cofi.share.model.Step
import com.omelan.cofi.share.model.StepType
import com.omelan.cofi.ui.Spacing
import com.omelan.cofi.ui.green600

@Composable
fun Track(
    progress: () -> Float,
    color: () -> Color,
    strokeWidth: Dp,
    stepLength: Float,
    modifier: Modifier = Modifier,
) {
    val currentColor = color()
    val context = LocalContext.current
    val dataStore = PreferencesDataStore(context)
    val isWavyTimerEnabled by dataStore.getWavyTimerSetting().collectAsStateWithLifecycle(
        WAVY_TIMER_ENABLED_DEFAULT_VALUE,
    )
    val stroke =
        with(LocalDensity.current) {
            Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        }
    val waveSpeed =
        MathUtils.clamp(stepLength * 2f, 5f, 50f)
    if (isWavyTimerEnabled) {
        CircularWavyProgressIndicator(
            progress = progress,
            color = currentColor,
            modifier = modifier.aspectRatio(1f),
            stroke = stroke,
            trackStroke = stroke,
            wavelength = waveSpeed.dp,
            waveSpeed = (waveSpeed / 2).dp,
        )
    } else {
        CircularProgressIndicator(
            progress = progress,
            color = currentColor,
            modifier = modifier.aspectRatio(1f),
            strokeWidth = strokeWidth,
        )
    }
}

@Composable
fun Timer(
    currentStep: Step?,
    animatedProgressValue: Animatable<Float, AnimationVector1D>,
    animatedProgressColor: Animatable<Color, AnimationVector4D>,
    isInPiP: Boolean,
    modifier: Modifier = Modifier,
    allSteps: List<Step> = emptyList(),
    alreadyDoneWeight: Float = 0f,
    isDone: Boolean = false,
    weightMultiplier: Float = 1.0f,
    timeMultiplier: Float = 1.0f,
) {
    val strokeWidth =
        remember(isInPiP) {
            if (isInPiP) {
                8.dp
            } else {
                12.dp
            }
        }
    val calculatedAnimatedProgress =
        remember(timeMultiplier) {
            derivedStateOf {
                animatedProgressValue.value * timeMultiplier
            }
        }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier,
    ) {
        AnimatedVisibility(
            visible = currentStep == null && !isDone,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            RecipeInfo(
                modifier =
                    Modifier
                        .aspectRatio(1f)
                        .fillMaxSize(),
                steps = allSteps,
                timeMultiplier = timeMultiplier,
                weightMultiplier = weightMultiplier,
            )
        }
        AnimatedVisibility(visible = isDone, enter = fadeIn(), exit = fadeOut()) {
            Column(
                modifier =
                    Modifier
                        .padding(strokeWidth)
                        .animateContentSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(id = R.string.timer_enjoy),
                    style =
                        if (isInPiP) {
                            MaterialTheme.typography.titleLargeEmphasized
                        } else {
                            MaterialTheme.typography.headlineMediumEmphasized
                        },
                    maxLines = if (isInPiP) 2 else Int.MAX_VALUE,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("timer_enjoy"),
                )
                if (!isInPiP) {
                    Spacer(modifier = Modifier.height(Spacing.normal))
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_coffee),
                    contentDescription = "",
                    modifier =
                        Modifier
                            .size(if (isInPiP) 24.dp else 48.dp)
                            .animateContentSize(),
                )
            }
        }
        AnimatedVisibility(
            visible = currentStep != null && !isDone,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(strokeWidth)
                        .aspectRatio(1f)
                        .align(Alignment.Center)
                        .fillMaxSize()
                        .animateContentSize(),
                Arrangement.Center,
                Alignment.CenterHorizontally,
            ) {
                if (currentStep != null) {
                    TimeText(
                        modifier = Modifier.weight(1f, true),
                        currentStep = currentStep,
                        progress = { animatedProgressValue.value * timeMultiplier },
                        paddingHorizontal = if (isInPiP) Spacing.xSmall else Spacing.normal,
                        showMillis = !isInPiP,
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = if (isInPiP) 2 else Int.MAX_VALUE,
                            style =
                                if (isInPiP) {
                                    MaterialTheme.typography.bodyMediumEmphasized
                                } else {
                                    MaterialTheme.typography.headlineMediumEmphasized
                                },
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .testTag("timer_duration"),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
                    StepNameText(
                        currentStep = currentStep,
                        timeMultiplier = timeMultiplier,
                        paddingHorizontal = if (isInPiP) Spacing.xSmall else Spacing.normal,
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurface,
                            style =
                                if (isInPiP) {
                                    MaterialTheme.typography.titleSmall
                                } else {
                                    MaterialTheme.typography.titleLarge
                                }.copy(
                                    textMotion = TextMotion.Animated,
                                ),
                            fontWeight = FontWeight.Light,
                            textAlign = TextAlign.Center,
                            maxLines = if (isInPiP) 1 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("timer_name"),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
                    TimerValue(
                        modifier = Modifier.weight(1f, true),
                        currentStep = currentStep,
                        progress = { calculatedAnimatedProgress.value },
                        alreadyDoneWeight = alreadyDoneWeight,
                        weightMultiplier = weightMultiplier,
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = if (isInPiP) 1 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .testTag("timer_value"),
                            style =
                                if (isInPiP) {
                                    MaterialTheme.typography.titleLargeEmphasized
                                } else {
                                    MaterialTheme.typography.headlineMediumEmphasized
                                }.copy(
                                    textMotion = TextMotion.Animated,
                                ),
                        )
                    }
                }
            }
        }
        Track(
            progress = { if (isDone) 1f else animatedProgressValue.value },
            color = { animatedProgressColor.value },
            strokeWidth = strokeWidth,
            stepLength = (currentStep?.time?.toFloat() ?: 1000f) / 300,
        )
    }
}

@SuppressLint("UnrememberedAnimatable")
@Preview
@Composable
private fun TimerPreview() {
    val animatedProgressValue = remember { Animatable(0.80f) }
    Timer(
        currentStep =
            Step(
                id = 1,
                name =
                    "ExperimentalAnimatedInsets ExperimentalAnimatedInsets " +
                        "ExperimentalAnimatedInsets ExperimentalAnimatedInsets",
                time = 5 * 1000,
                type = StepType.OTHER,
                orderInRecipe = 0,
            ),
        animatedProgressValue = animatedProgressValue,
        animatedProgressColor = Animatable(green600),
        isInPiP = false,
        isDone = false,
    )
}

@SuppressLint("UnrememberedAnimatable")
@Preview(widthDp = 150, showBackground = true)
@Composable
private fun TimerPreviewPiP() {
    Timer(
        currentStep =
            Step(
                id = 1,
                name = "ExperimentalAnimatedInsets ExperimentalAnimatedInsets ",
                time = 5 * 1000,
                type = StepType.WATER,
                value = 300.0f,
                orderInRecipe = 0,
            ),
        animatedProgressValue = Animatable(0.2f),
        animatedProgressColor = Animatable(StepType.WATER.color),
        isInPiP = true,
        isDone = false,
    )
}

@SuppressLint("UnrememberedAnimatable")
@Preview(showBackground = true)
@Composable
private fun TimerPreviewDone() {
    Timer(
        currentStep = null,
        animatedProgressValue = Animatable(0.5f),
        animatedProgressColor = Animatable(green600),
        isInPiP = false,
        isDone = true,
    )
}

@SuppressLint("UnrememberedAnimatable")
@Preview(widthDp = 150, showBackground = true)
@Composable
private fun TimerPreviewDonePip() {
    Timer(
        currentStep = null,
        animatedProgressValue = Animatable(0.5f),
        animatedProgressColor = Animatable(green600),
        isInPiP = true,
        isDone = true,
    )
}
