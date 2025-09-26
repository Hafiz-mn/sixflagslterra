package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens

@Composable
fun Screen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorPrimary,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(contentPadding),
    ) {
        content()
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Center),
            )
        }

        if (errorMessage != null) {
            ErrorTooltip(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(Dimens.SpacingLarge),
                text = errorMessage,
                onRetry = onRetry,
            )
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun Screen_Preview() {
    Screen(
        isLoading = true,
        backgroundColor = White,
        errorMessage = "Test Error",
        onRetry = {},
    ) {}
}
