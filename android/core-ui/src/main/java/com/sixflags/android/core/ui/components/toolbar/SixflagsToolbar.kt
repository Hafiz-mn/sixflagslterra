package com.sixflags.android.core.ui.components.toolbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Alignment.Companion.CenterStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconXXLarge
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.PaddingHalf
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.Home.UPLOAD_PASS_CTA

@Composable
fun SixflagsCollapsedToolbar(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorSecondary,
    navigationContent: @Composable () -> Unit = {},
    actionsContent: @Composable (RowScope.() -> Unit)? = null,
    titleContent: @Composable () -> Unit,
    isCollapsed: Boolean = false,
) {
    val cornerRadius by animateDpAsState(
        targetValue = if (isCollapsed) SpacingLarge else Zero,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ToolbarHeightCollapsed + StatusBarHeight + SpacingNormal)
            .clip(RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius))
            .background(backgroundColor)
            .padding(
                top = StatusBarHeight,
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = SpacingNormal,
            ),
    ) {
        Box(modifier = Modifier.align(CenterStart)) {
            navigationContent()
        }
        AnimatedVisibility(
            visible = isCollapsed,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = IconXXLarge),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            titleContent()
        }

        Box(modifier = Modifier.align(CenterEnd)) {
            if (actionsContent != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        space = Dimens.SpacingSmall,
                        alignment = Alignment.End,
                    ),
                ) {
                    actionsContent()
                }
            }
        }
    }
}

@Composable
fun SixflagsHeader(
    modifier: Modifier = Modifier,
    captionText: String,
    titleText: String,
    footerContent: @Composable (() -> Unit)? = null,
    showTicketCta: Boolean,
    onTicketCtaClicked: (() -> Unit)? = null,
    isInverted: Boolean = false,
) {
    val foregroundColor = if (isInverted) ColorPrimary else White
    val backgroundColor = if (isInverted) White else ColorSecondary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = SpacingLarge, bottomEnd = SpacingLarge))
            .background(backgroundColor)
            .padding(start = SpacingLarge, end = SpacingLarge, bottom = SpacingLarge),
    ) {
        SixflagsText.H6(
            modifier = Modifier.tag(HEADER_SUBTITLE),
            text = captionText,
            textColor = foregroundColor,
            letterSpacing = LetterSpacingTwentyPercent,
        )
        VerticalSpacer(PaddingHalf)
        SixflagsText.H4(
            modifier = Modifier.tag(HEADER_TITLE),
            text = titleText,
            textColor = foregroundColor,
        )
        if (footerContent != null) {
            VerticalSpacer(size = SpacingLarge)
            footerContent()
        }
        if (showTicketCta) {
            VerticalSpacer(size = SpacingLarge)
            SixflagsButton.Primary(
                modifier = Modifier
                    .tag(UPLOAD_PASS_CTA)
                    .fillMaxWidth(),
                text = stringResource(id = R.string.General_UploadPass),
                leadingIcon = R.drawable.ic_ticket,
                onClick = { onTicketCtaClicked?.invoke() },
            )
        }
    }
}

@Suppress("LongMethod")
@Preview
@Composable
private fun SixflagsCollapsedToolbar_Preview() {
    Column {
        SixflagsCollapsedToolbar(
            navigationContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(RadiusLarge))
                        .background(ColorPrimary),
                )
            },
            titleContent = {
                Column {
                    SixflagsText.Button(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Six flags Great Adventures",
                        textColor = White,
                        textAlign = TextAlign.Center,
                    )
                    SixflagsText.H6(
                        modifier = Modifier.fillMaxWidth(),
                        text = "OPEN",
                        textColor = White,
                        textAlign = TextAlign.Center,
                    )
                }
            },
        )

        SixflagsCollapsedToolbar(
            navigationContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(RadiusLarge))
                        .background(ColorPrimary),
                )
            },
            titleContent = {
                Column {
                    SixflagsText.Button(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Six Flags Hurricane Harbour, Oklahoma City",
                        textColor = White,
                        textAlign = TextAlign.Center,
                    )
                    SixflagsText.H6(
                        modifier = Modifier.fillMaxWidth(),
                        text = "OPEN",
                        textColor = White,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            actionsContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(RadiusLarge))
                        .background(ColorPrimary),
                )
            },
            isCollapsed = true,
        )
    }
}
