package com.sixflags.android.core.ui.components.text

import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.sixflags.android.core.ui.theme.ColorText

/**
 * Core Text UI components across the six flags application. Renders the correct text style
 * based on the enum type declared.
 *
 * Can be used like the following:
 * ```
 * SixflagsText.H4(text = "Hello, World!")
 * SixflagsText.Body(text = "Hello, World!")
 * ```
 */
enum class SixflagsText {
    S4,
    S5,
    H4,
    H5,
    H6,
    Body,
    BodySemiBold,
    Button,
    Caption,
    Pill,
    ;

    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        text: String,
        annotatedText: AnnotatedString? = null,
        textAlign: TextAlign = TextAlign.Start,
        textColor: Color = ColorText,
        textSize: TextUnit? = null,
        lineHeight: TextUnit = TextUnit.Unspecified,
        maxLines: Int = Int.MAX_VALUE,
        letterSpacing: TextUnit = TextUnit.Unspecified,
        onTextLayout: (TextLayoutResult) -> Unit = {},
        textDecoration: TextDecoration = TextDecoration.None,
        textStyle: TextStyle = LocalTextStyle.current,
    ) {
        val typeProps = getTypeProps(this)
        if (annotatedText != null) {
            Text(
                modifier = modifier,
                text = annotatedText,
                textAlign = textAlign,
                color = textColor,
                maxLines = maxLines,
                fontSize = textSize ?: typeProps.textSize,
                lineHeight = lineHeight,
                fontWeight = typeProps.fontWeight,
                letterSpacing = letterSpacing,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = onTextLayout,
                style = textStyle.copy(textDecoration = textDecoration),
            )
        } else {
            Text(
                modifier = modifier,
                text = text,
                textAlign = textAlign,
                color = textColor,
                maxLines = maxLines,
                fontSize = textSize ?: typeProps.textSize,
                lineHeight = lineHeight,
                fontWeight = typeProps.fontWeight,
                letterSpacing = letterSpacing,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = onTextLayout,
                style = textStyle.copy(textDecoration = textDecoration),
            )
        }
    }
}
