package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection.Ltr
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.kmp.utils.UiTags.Home.MY_PICTURES

@Composable
fun MyPicturesWidget(
    modifier: Modifier = Modifier,
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    onClick: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        modifier = modifier,
        showMyPicturesComponent = true,
    ) { contentPadding ->
        MyPicturesCard(
            modifier =
            Modifier
                .padding(horizontal = contentPadding.calculateStartPadding(Ltr))
                .tag(MY_PICTURES),
            onClick = onClick,
        )
    }
}

@Preview
@Composable
private fun MyPicturesWidget_Preview() {
    MyPicturesWidget(
        isStartBlock = true,
        isEndBlock = true,
        onClick = {},
    )
}
