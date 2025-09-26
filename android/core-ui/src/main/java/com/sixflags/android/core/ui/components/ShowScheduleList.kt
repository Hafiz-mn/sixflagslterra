package com.sixflags.android.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_TIME

@Composable
fun ShowScheduleList(
    modifier: Modifier = Modifier,
    times: ImmutableList<String>,
    contentPadding: PaddingValues = PaddingValues(horizontal = SpacingLarge),
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
        contentPadding = contentPadding,
    ) {
        items(times) { TimePill(text = it.uppercase()) }
    }
}

@Composable
private fun TimePill(
    text: String,
) {
    TextPill(
        modifier = Modifier
            .tag(SHOW_TIME),
        text = text,
    )
}
