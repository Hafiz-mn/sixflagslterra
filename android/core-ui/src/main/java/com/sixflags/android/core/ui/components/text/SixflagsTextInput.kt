package com.sixflags.android.core.ui.components.text

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.ImeAction.Companion.Search
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.Sentences
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.SixFlagsTypography
import com.sixflags.android.core.ui.theme.TertiaryDarkest

enum class SixflagsTextInput {
    Primary,
    Secondary,
    ;

    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        text: String,
        onTextChange: (String) -> Unit,
        placeholderText: String? = null,
        @DrawableRes leadingIcon: Int? = null,
        leadingIconTint: Color = ColorPrimary,
        trailingIcon: (@Composable () -> Unit)? = null,
        capitalization: KeyboardCapitalization = Sentences,
        imeAction: ImeAction = Search,
        onImeAction: KeyboardActionScope.() -> Unit = {},
        onFocusChanged: (FocusState) -> Unit = {},
        keyboardType: KeyboardType = KeyboardType.Text,
        isSingleLine: Boolean = true,
        errorMessage: String? = null,
        transformation: VisualTransformation = VisualTransformation.None,
    ) {
        TextInput(
            modifier = modifier,
            text = text,
            onTextChange = onTextChange,
            placeholderText = placeholderText,
            leadingIcon = leadingIcon,
            leadingIconTint = leadingIconTint,
            trailingIcon = trailingIcon,
            capitalization = capitalization,
            imeAction = imeAction,
            onImeAction = onImeAction,
            onFocusChanged = onFocusChanged,
            keyboardType = keyboardType,
            isSingleLine = isSingleLine,
            errorMessage = errorMessage,
            transformation = transformation,
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun SixflagsTextInput.TextInput(
    modifier: Modifier = Modifier,
    text: String,
    onTextChange: (String) -> Unit,
    placeholderText: String?,
    @DrawableRes leadingIcon: Int? = null,
    leadingIconTint: Color = ColorPrimary,
    trailingIcon: (@Composable () -> Unit)? = null,
    capitalization: KeyboardCapitalization = Sentences,
    imeAction: ImeAction = Search,
    onImeAction: KeyboardActionScope.() -> Unit = {},
    onFocusChanged: (FocusState) -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    isSingleLine: Boolean = true,
    errorMessage: String? = null,
    transformation: VisualTransformation,
) {
    var hasFocus by rememberSaveable { mutableStateOf(false) }
    val isError = !errorMessage.isNullOrEmpty()
    val props = getTextInputProps(hasFocus = hasFocus, isError = isError)
    val containerShape = if (props.cornerRadius == TextCornerRadius.FULLY_ROUNDED) {
        RoundedCornerShape(PERCENT_HALF)
    } else {
        RoundedCornerShape(SpacingLarge)
    }
    Column(modifier = modifier) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    hasFocus = state.hasFocus
                    onFocusChanged(state)
                }
                .border(
                    border = props.borderStroke,
                    shape = containerShape,
                ),
            value = text,
            textStyle = SixFlagsTypography.body1.copy(color = props.textColor),
            onValueChange = onTextChange,
            singleLine = isSingleLine,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                textColor = props.textColor,
                backgroundColor = props.backgroundColor,
                leadingIconColor = ColorPrimary,
                placeholderColor = props.hintColor,
                focusedBorderColor = if (isError) props.errorColor else Transparent,
                unfocusedBorderColor = if (isError) props.errorColor else Transparent,
                errorBorderColor = props.backgroundColor,
            ),
            shape = containerShape,
            placeholder = placeholderText?.let {
                {
                    SixflagsText.Body(
                        text = it,
                        textColor = props.hintColor,
                    )
                }
            },
            leadingIcon = leadingIcon?.let { iconRes ->
                {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = leadingIconTint,
                    )
                }
            },
            trailingIcon = trailingIcon,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onAny = onImeAction,
            ),
            isError = isError,
            visualTransformation = transformation,
        )
        if (!errorMessage.isNullOrEmpty()) {
            ErrorText(modifier = Modifier.padding(SpacingXXXXSmall), errorMessage = errorMessage)
        }
    }
}

@Composable
fun ErrorText(
    modifier: Modifier = Modifier,
    errorMessage: String,
    textColor: Color = TertiaryDarkest,
) {
    Row(modifier = modifier.padding(SpacingXXXXSmall)) {
        Image(
            painter = painterResource(id = R.drawable.ic_error),
            contentDescription = null,
        )
        HorizontalSpacer(SpacingXXXSmall)
        SixflagsText.Button(text = errorMessage, textColor = textColor)
    }
}

@Preview
@Composable
private fun SixflagsTextInputPrimary_Preview() {
    Column {
        SixflagsTextInput.Primary(
            text = "With Input",
            onTextChange = {},
            placeholderText = "",
        )
        SixflagsTextInput.Primary(
            text = "",
            onTextChange = {},
            placeholderText = "With Placeholder",
        )
        SixflagsTextInput.Primary(
            text = "With Leading Icon",
            onTextChange = {},
            placeholderText = "",
            leadingIcon = R.drawable.ic_search,
        )
    }
}

@Preview
@Composable
private fun SixflagsTextInputSecondary_Preview() {
    Column {
        SixflagsTextInput.Secondary(
            text = "With Input",
            onTextChange = {},
            placeholderText = "",
        )
        SixflagsTextInput.Secondary(
            text = "",
            onTextChange = {},
            placeholderText = "With Placeholder",
        )
        SixflagsTextInput.Secondary(
            text = "With Leading Icon",
            onTextChange = {},
            placeholderText = "",
            leadingIcon = R.drawable.ic_search,
        )
    }
}
