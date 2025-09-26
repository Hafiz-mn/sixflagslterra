package com.sixflags.android.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.kmp.utils.UiTags
import com.sixflags.kmp.utils.UiTags.Common.SEARCH_FIELD

@Composable
fun SearchRow(
    modifier: Modifier = Modifier,
    toggleSearch: () -> Unit,
    placeholderText: String = "",
    text: String,
    onTextChange: (String) -> Unit,
    isSearchEnabled: Boolean,
    onImeAction: KeyboardActionScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tag(SEARCH_FIELD),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SixflagsTextInput.Secondary(
            modifier = Modifier
                .weight(ONE),
            text = text,
            onTextChange = onTextChange,
            placeholderText = placeholderText,
            leadingIcon = R.drawable.ic_search,
            onImeAction = onImeAction,
            onFocusChanged = { state ->
                if (state.hasFocus && !isSearchEnabled) {
                    toggleSearch()
                }
            },
        )
        AnimatedVisibility(
            visible = isSearchEnabled,
            enter = fadeIn(tween()) + expandHorizontally(tween()),
            exit = fadeOut(tween()) + shrinkHorizontally(tween()),
            modifier = Modifier
                .clickable(onClick = toggleSearch)
                .padding(SpacingLarge),
        ) {
            SixflagsText.Button(
                modifier = Modifier.tag(UiTags.Common.SEARCH_CANCEL),
                text = stringResource(id = R.string.Action_Cancel),
                textColor = ColorSecondary,
            )
        }
    }
}

@Preview
@Composable
private fun SearchRow_Preview() {
    Column {
        SearchRow(
            toggleSearch = {},
            onTextChange = {},
            text = "Some search text",
            placeholderText = "",
            isSearchEnabled = true,
            onImeAction = {},
        )

        SearchRow(
            toggleSearch = {},
            onTextChange = {},
            text = "",
            placeholderText = "Placeholder",
            isSearchEnabled = false,
            onImeAction = {},
        )
    }
}
