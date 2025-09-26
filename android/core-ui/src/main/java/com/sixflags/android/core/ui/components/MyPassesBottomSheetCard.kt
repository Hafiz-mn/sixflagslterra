package com.sixflags.android.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel

@Composable
fun MyPassBottomSheetCard(
    modifier: Modifier = Modifier,
    pass: SpeedyPassUiModel,
    onClick: (mediaNumber: String) -> Unit,
) {
    MySmallPassCard(
        modifier = modifier.padding(bottom = SpacingXXXSmall),
        passColor = pass.passColor,
        ownerName = pass.ownerName,
        passName = pass.passName,
        passMediaNumber = pass.mediaNumber,
        onClick = { onClick(pass.mediaNumber) },
    )
}

@Composable
fun MySmallPassCard(
    modifier: Modifier = Modifier,
    passColor: PassColorUiModel,
    ownerName: String,
    passName: String,
    passMediaNumber: String,
    onClick: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current

    PassCard(
        modifier = modifier,
        passColor = passColor,
    ) {
        SixflagsText.H6(
            text = ownerName.uppercase(),
            textColor = White,
            letterSpacing = LetterSpacingTwentyPercent,
        )
        SixflagsText.H4(
            text = passName,
            textColor = White,
            maxLines = 1,
        )
        SixflagsText.BodySemiBold(
            text = stringResource(id = R.string.SpeedyPass_BottomSheet_Content, passMediaNumber),
            textColor = White,
        )
        VerticalSpacer(size = SpacingLarge)
        SixflagsButton.Outlined(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.SpeedyPass_BottomSheet_CTA),
            isEnabled = true,
            onClick = {
                onClick()
                clipboardManager.setText(AnnotatedString(passMediaNumber))
            },
            followingIcon = R.drawable.ic_carret_right,
        )
    }
}

@Preview
@Composable
private fun MyPassBottomSheetCard_Preview() {
    MyPassBottomSheetCard(
        pass = SpeedyPassUiModel(
            ownerName = "Andrew Reynolds",
            passName = "2023 Gold Pass",
            mediaNumber = "01234567890123456789",
            passColor = PassColorUiModel.GOLD,
            folioId = "1234",
            hasSpeedy = true,
        ),
        onClick = {},
    )
}
