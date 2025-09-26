package com.sixflags.android.core.ui.components.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.font.FontWeight.Companion.Normal
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.unit.TextUnit
import com.sixflags.android.core.ui.components.text.SixflagsText.Body
import com.sixflags.android.core.ui.components.text.SixflagsText.BodySemiBold
import com.sixflags.android.core.ui.components.text.SixflagsText.Button
import com.sixflags.android.core.ui.components.text.SixflagsText.Caption
import com.sixflags.android.core.ui.components.text.SixflagsText.H4
import com.sixflags.android.core.ui.components.text.SixflagsText.H5
import com.sixflags.android.core.ui.components.text.SixflagsText.H6
import com.sixflags.android.core.ui.components.text.SixflagsText.Pill
import com.sixflags.android.core.ui.components.text.SixflagsText.S4
import com.sixflags.android.core.ui.components.text.SixflagsText.S5
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeH6
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXXLarge

internal data class TypeProps(
    val fontWeight: FontWeight,
    val textSize: TextUnit,
)

@Composable
internal fun getTypeProps(text: SixflagsText): TypeProps = when (text) {
    H4 -> TypeProps(
        fontWeight = Bold,
        textSize = TextSizeXXLarge,
    )
    H5 -> TypeProps(
        fontWeight = Bold,
        textSize = TextSizeXLarge,
    )
    H6 -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeH6,
    )
    Body -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeDefault,
    )
    BodySemiBold -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeDefault,
    )
    Button -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeDefault,
    )
    Pill -> TypeProps(
        fontWeight = Bold,
        textSize = TextSizeXSmall,
    )
    S4 -> TypeProps(
        fontWeight = Normal,
        textSize = TextSizeDefault,
    )
    S5 -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeLarge,
    )
    Caption -> TypeProps(
        fontWeight = SemiBold,
        textSize = TextSizeSmall,
    )
}
