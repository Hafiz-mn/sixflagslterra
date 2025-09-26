package com.sixflags.android.gaming.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.Start
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.features.gaming.R
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PassSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.PassUiModel

@Composable
fun PassSelectionWidget(
    modifier: Modifier = Modifier,
    uiModel: PassSelectionComponent,
    onSelected: (PassUiModel) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(SpacingLarge),
    ) {
        SixflagsText.S5(
            text = uiModel.title,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.S4(
            text = stringResource(id = R.string.Gaming_Title_SelectPlayer),
            textColor = Tertiary,
            textSize = TextSizeSmall,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        uiModel.passes.forEachIndexed { index, passUiModel ->
            PassRow(
                uiModel = passUiModel,
                onSelected = { onSelected(passUiModel) },
            )
            if (index != uiModel.passes.lastIndex) {
                ColumnDivider()
            }
        }
    }
}

@Composable
private fun PassRow(
    modifier: Modifier = Modifier,
    uiModel: PassUiModel,
    onSelected: () -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = CenterVertically,
        horizontalArrangement = Start,
    ) {
        RadioButton(
            selected = uiModel.isSelected,
            onClick = onSelected,
        )
        SixflagsText.Body(
            text = "${uiModel.firstName} ${uiModel.lastName}".trim(),
            textSize = TextSizeSmall,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        SixflagsText.S4(
            modifier = Modifier.weight(ONE),
            text = uiModel.mediaNumber,
            textColor = Tertiary,
            textSize = TextSizeSmall,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun PassSelectionWidget_Preview() {
    val component = PassSelectionComponent(
        title = "Who's Playing?",
        passes = listOf(
            PassUiModel(
                mediaNumber = "#12345678901234567890",
                firstName = "Legolas",
                lastName = "Greenleaf",
                isSelected = false,
            ),
            PassUiModel(
                mediaNumber = "#09876543210987654321",
                firstName = "Gandalf",
                lastName = "The Gray",
                isSelected = true,
            ),
        ),
    )
    PassSelectionWidget(uiModel = component, onSelected = {})
}
