package com.sixflags.android.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsCollapsedToolbar
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.home.R
import com.sixflags.kmp.utils.UiTags.Navigation.HAMBURGER_MENU

@Composable
fun HomeCollapsedToolbar(
    state: CollapsedToolbarState,
    onNavigationClick: () -> Unit,
    onChatClick: () -> Unit,
    titleContent: @Composable () -> Unit,
    backgroundColor: Color = ColorSecondary,
    showChatCta: Boolean,
) {
    SixflagsCollapsedToolbar(
        navigationContent = {
            RoundedIconButton(
                modifier = Modifier.tag(HAMBURGER_MENU),
                iconRes = R.drawable.ic_menu,
                onClick = onNavigationClick,
            )
        },
        actionsContent = {
            if (showChatCta) {
                Box(
                    modifier = Modifier
                        .size(Dimens.IconLarge)
                        .clip(CircleShape)
                        .padding(0.dp)
                        .background(White)
                        .clickable(onClick = onChatClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_chat_missi_six),
                        contentDescription = "",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize(),
                    )
                }
            }
        },
        titleContent = titleContent,
        isCollapsed = state.isCollapsed,
        backgroundColor = backgroundColor,
    )
}

@Preview
@Composable
private fun HomeCollapsedToolbar_Preview() {
    val listState = rememberLazyListState()
    val state = rememberCollapsedToolbarState(listState = listState)
    Column {
        HomeCollapsedToolbar(
            state = state,
            titleContent = {
                SixflagsText.Button(
                    text = stringResource(id = R.string.General_AppName),
                    textColor = White,
                    textAlign = Center,
                )
            },
            onChatClick = {},
            onNavigationClick = {},
            showChatCta = true,
        )
        VerticalSpacer(size = SpacingMedium)
        HomeCollapsedToolbar(
            state = state,
            titleContent = {},
            onChatClick = {},
            onNavigationClick = {},
            showChatCta = false,
        )
    }
}
