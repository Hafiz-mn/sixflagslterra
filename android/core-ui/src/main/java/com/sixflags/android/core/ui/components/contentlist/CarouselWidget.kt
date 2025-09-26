package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.Top
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.components.SixFlagsHorizontalPagerIndicator
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarouselWidget(
    modifier: Modifier = Modifier,
    pageCount: Int,
    contentPadding: PaddingValues = PaddingValues(SpacingLarge),
    pageSpacing: Dp = SpacingXXXSmall,
    pagerState: PagerState = rememberPagerState { 0 },
    pageContent: @Composable (Int) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = CenterHorizontally,
    ) {
        HorizontalPager(
            verticalAlignment = Top,
            modifier = Modifier
                .fillMaxWidth()
                .then(modifier),
            state = pagerState,
            pageSpacing = pageSpacing,
            contentPadding = contentPadding,
        ) { index ->
            pageContent(index)
        }
        if (pageCount > 1) {
            SixFlagsHorizontalPagerIndicator(
                indicatorCount = pageCount,
                pagerState = pagerState,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Preview
@Composable
private fun CarouselWidget_Preview() {
    CarouselWidget(pageCount = 3, pagerState = rememberPagerState { 3 }) {
        Text(text = "Page $it")
    }
}
