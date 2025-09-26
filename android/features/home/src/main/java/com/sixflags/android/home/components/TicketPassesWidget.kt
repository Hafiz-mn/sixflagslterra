package com.sixflags.android.home.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.kmp.utils.UiTags.Home.ALL_TICKETS_PASSES

@Composable
fun TicketPassesWidget(
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    showLocationBanner: Boolean = false,
    onLocationBannerClick: () -> Unit = {},
    onLocationCancelClick: () -> Unit = {},
    onClick: () -> Unit = {},
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        showLocationBanner = showLocationBanner,
        onLocationBannerClick = onLocationBannerClick,
        onLocationCancelClick = onLocationCancelClick,
    ) { contentPadding ->
        TicketPassesCard(
            modifier = Modifier
                .tag(ALL_TICKETS_PASSES)
                .padding(contentPadding),
            onClick = onClick,
        )
    }
}
