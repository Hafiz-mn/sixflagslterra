package com.sixflags.android.features.dining.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE

@Composable
fun BagScreenHeader(
    restaurantName: String,
    title: String,
) {
    Column(Modifier.padding(vertical = SpacingNormal)) {
        SixflagsText.Button(
            modifier = Modifier
                .fillMaxWidth()
                .tag(HEADER_SUBTITLE),
            text = restaurantName,
            textColor = Tertiary,
        )
        SixflagsText.H5(text = title)
    }
}
