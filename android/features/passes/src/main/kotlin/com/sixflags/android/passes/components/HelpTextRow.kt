package com.sixflags.android.passes.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.style.TextDecoration
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.SecondaryBlue

@Composable
fun HelpTextRow(
    text: String,
    textColor: Color = White,
    buttonText: String,
    onTextClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Center,
    ) {
        SixflagsText.Body(
            modifier = Modifier.padding(SpacingXXXXXSmall),
            text = text,
            textSize = TextSizeSmall,
            textColor = textColor,
        )
        SixflagsText.Body(
            modifier = Modifier
                .clickable(onClick = onTextClick)
                .padding(SpacingXXXXXSmall),
            text = buttonText,
            textColor = SecondaryBlue,
            textSize = TextSizeSmall,
            textDecoration = TextDecoration.Underline,
        )
    }
}
