package com.omelan.cofi.components

import android.icu.text.DecimalFormatSymbols
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.omelan.cofi.R

fun numberInputTransformation(allowDecimals: Boolean) =
    InputTransformation {
        val regex: Regex =
            run {
                val fraction = if (!allowDecimals) "" else "(\\.\\d{0,2})?"
                Regex("^\\d*$fraction$")
            }

        if (length > 1 && charAt(0) == '0') delete(0, 1)
        // Accept ',' as a decimal separator, normalize to '.'.
        if (allowDecimals) {
            for (i in 0 until length) {
                if (asCharSequence()[i] == ',') replace(i, i + 1, ".")
            }
        }
        if (!regex.matches(asCharSequence())) {
            revertAllChanges()
        }
    }

@Composable
fun rememberNumberOutputTransformation(): OutputTransformation {
    val locale = LocalLocale.current
    return remember(locale) {
        val symbols = DecimalFormatSymbols.getInstance(locale.platformLocale)
        numberOutputTransformation(
            decimalSeparator = symbols.decimalSeparator,
        )
    }
}

fun numberOutputTransformation(decimalSeparator: Char): OutputTransformation =
    OutputTransformation {
        val text = asCharSequence()
        val dot = text.indexOf('.')

        if (dot in 1..<length && decimalSeparator != '.') {
            replace(dot, dot + 1, decimalSeparator.toString())
        }
    }

@Composable
fun OutlinedNumbersField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowDecimals: Boolean = true,
    label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val state = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { if (it != currentValue) currentOnValueChange(it) }
    }

    LaunchedEffect(value) {
        val text = state.text.toString()
        if (text != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    OutlinedNumbersField(
        textFieldState = state,
        modifier,
        allowDecimals,
        label,
        placeholder,
        leadingIcon,
        trailingIcon,
        prefix,
        suffix,
        supportingText,
        imeAction,
        keyboardActions,
    )
}

@Composable
fun OutlinedNumbersField(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    allowDecimals: Boolean = true,
    label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val input =
        remember(allowDecimals) {
            numberInputTransformation(allowDecimals)
        }
    val output = rememberNumberOutputTransformation()
    OutlinedTextField(
        state = textFieldState,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        outputTransformation = output,
        inputTransformation = input,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = if (allowDecimals) KeyboardType.Decimal else KeyboardType.Number,
                imeAction = imeAction,
            ),
        modifier = modifier,
    )
}

@Preview(locale = "pl", showBackground = true)
@Preview(locale = "en-US", showBackground = true)
@Composable
private fun PreviewNumberInput() {
    val textFieldState = rememberTextFieldState("125.12")
    OutlinedNumbersField(
        textFieldState = textFieldState,
        modifier = Modifier,
        allowDecimals = true,
        suffix = {
            Text(text = "g")
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.recipe_icon_coffee_grinder),
                contentDescription = null,
            )
        },
    )
}
