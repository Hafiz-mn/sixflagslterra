package com.sixflags.android.gaming.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration.Companion.Underline
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.features.gaming.R
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent

@Suppress("LongMethod")
@Composable
fun SweepstakesWidget(
    modifier: Modifier = Modifier,
    uiModel: SweepstakesComponent,
    isError: Boolean,
    inProgress: Boolean,
    shouldDisableCTA: Boolean,
    onAcceptTermsClick: () -> Unit,
    onEnterClick: () -> Unit,
    onRulesClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(vertical = SpacingLarge),
    ) {
        InfoWidget()
        VerticalSpacer(size = SpacingXXLarge)
        Column(modifier = Modifier.padding(horizontal = SpacingLarge)) {
            SixflagsText.S5(
                text = uiModel.title,
            )
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsText.Body(
                text = stringResource(id = R.string.Gaming_Sweepstakes_Content),
            )
            VerticalSpacer(size = SpacingXXLarge)
            SixflagsText.H4(
                text = stringResource(id = R.string.Gaming_Sweepstakes_GrandPrizeTitle),
                textSize = TextSizeDefault,
            )
            SixflagsText.Body(
                modifier = Modifier.padding(start = SpacingXXXXXSmall),
                text = stringResource(id = R.string.Gaming_Sweepstakes_GrandPrizeContent),
            )
            VerticalSpacer(size = SpacingXXLarge)
            SixflagsText.H4(
                text = stringResource(id = R.string.Gaming_Sweepstakes_SecondPrizeTitle),
                textSize = TextSizeDefault,
            )
            SixflagsText.Body(
                modifier = Modifier.padding(start = SpacingXXXSmall),
                text = stringResource(id = R.string.Gaming_Sweepstakes_SecondPrizeContent),
            )
            VerticalSpacer(size = SpacingMedium)
        }
        AcceptTermsRow(
            uiModel = uiModel,
            onAcceptTermsClick = onAcceptTermsClick,
            onRulesTermsClick = onRulesClick,
        )
        VerticalSpacer(size = SpacingLarge)
        if (isError) {
            ErrorTooltip(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingLarge),
                text = stringResource(id = R.string.Gaming_Error_InputMissing),
                onRetry = null,
            )
            VerticalSpacer(size = SpacingNormal)
        }
        SweepStakesActionsWidget(
            uiModel = uiModel,
            onClick = onEnterClick,
            shouldDisableCTA = shouldDisableCTA,
            inProgress = inProgress,
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.Body(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            text = stringResource(id = R.string.Gaming_Sweepstakes_Caption),
        )
        if (uiModel.error != null) {
            VerticalSpacer(size = SpacingNormal)
            ErrorTooltip(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                text = uiModel.error.orEmpty(),
                onRetry = null,
            )
        }
    }
}

@Composable
private fun InfoWidget() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge)
            .clip(RoundedCornerShape(RadiusLarge))
            .background(PastelGreen)
            .padding(SpacingXXXSmall),
    ) {
        Row(verticalAlignment = CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_info_transparent),
                contentDescription = null,
                tint = ColorPrimary,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                text = stringResource(id = R.string.Gaming_Sweepstakes_Toast),
                textColor = ColorPrimary,
            )
        }
    }
}

@Composable
private fun AcceptTermsRow(
    uiModel: SweepstakesComponent,
    onAcceptTermsClick: () -> Unit,
    onRulesTermsClick: () -> Unit,
) {
    Row {
        Checkbox(
            modifier = Modifier.padding(start = SpacingXXXXSmall),
            checked = uiModel.acceptedSweepstakesTerms || uiModel.hasEnteredSweepstakes,
            onCheckedChange = { onAcceptTermsClick() },
            enabled = !uiModel.hasEnteredSweepstakes,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        val text = stringResource(id = R.string.Gaming_Sweepstakes_Terms)
        val spannedText = stringResource(id = R.string.Gaming_Sweepstakes_TermsClickText)
        val spanStart = text.lowercase().indexOf(spannedText.lowercase())
        val spanEnd = spanStart + spannedText.length
        val annotatedText = AnnotatedString(
            text = text,
            spanStyles = listOf(
                AnnotatedString.Range(
                    item = SpanStyle(color = ColorSecondary, textDecoration = Underline),
                    start = spanStart,
                    end = spanEnd,
                    tag = spannedText,
                ),
            ),
        )
        SixflagsText.Body(
            modifier = Modifier
                .padding(end = SpacingLarge)
                .clickable(onClick = onRulesTermsClick),
            text = "",
            annotatedText = annotatedText,
        )
    }
}

@Composable
private fun SweepStakesActionsWidget(
    modifier: Modifier = Modifier,
    uiModel: SweepstakesComponent,
    inProgress: Boolean,
    shouldDisableCTA: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
    ) {
        AnimatedVisibility(
            visible = uiModel.hasEnteredSweepstakes,
            exit = fadeOut(),
            enter = fadeIn(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(PERCENT_HALF))
                    .background(PastelGreen)
                    .height(ButtonHeight),
                horizontalArrangement = Center,
                verticalAlignment = CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    tint = TertiaryDarkGreen,
                )
                HorizontalSpacer(size = SpacingXXXSmall)
                SixflagsText.Button(
                    text = stringResource(id = R.string.Gaming_CTA_RegisterComplete),
                    textColor = TertiaryDarkGreen,
                )
            }
        }
        AnimatedVisibility(
            visible = !uiModel.hasEnteredSweepstakes,
            exit = fadeOut(),
            enter = fadeIn(),
        ) {
            SixflagsButton.Primary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.Gaming_CTA_EnterSweepstakes),
                isEnabled = uiModel.acceptedSweepstakesTerms && !shouldDisableCTA,
                isLoading = inProgress,
                onClick = onClick,
            )
        }
    }
}

@Preview
@Composable
fun SweepstakesWidget_Preview() {
    val uiModel = SweepstakesComponent(
        title = "Sweepstakes",
        acceptedSweepstakesTerms = true,
        hasEnteredSweepstakes = true,
        error = "some error happened",
    )
    SweepstakesWidget(
        uiModel = uiModel,
        onEnterClick = {},
        onAcceptTermsClick = {},
        onRulesClick = {},
        inProgress = false,
        shouldDisableCTA = false,
        isError = false,
    )
}
