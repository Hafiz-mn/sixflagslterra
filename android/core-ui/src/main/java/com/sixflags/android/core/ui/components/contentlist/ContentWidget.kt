package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.LocationBannerPadding
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.utils.UiTags.Home.CAROUSEL_SEE_ALL

@Suppress("LongMethod")
@Composable
fun ContentWidget(
    modifier: Modifier = Modifier,
    roundedTopCorners: Boolean = false,
    roundedBottomCorners: Boolean = false,
    titleText: String? = null,
    captionText: String? = null,
    captionTextAnnotated: AnnotatedString? = null,
    showSeeAll: Boolean = false,
    showLocationBanner: Boolean = false,
    showMyPicturesComponent: Boolean = false,
    onLocationBannerClick: () -> Unit = {},
    onLocationCancelClick: () -> Unit = {},
    onSeeAllClicked: () -> Unit = {},
    backgroundColor: Color = ColorBackground,
    content: @Composable ColumnScope.(PaddingValues) -> Unit,
) {
    val topRadius = if (roundedTopCorners) RadiusLarge else Zero
    val bottomRadius = if (roundedBottomCorners) RadiusLarge else Zero
    val clipShape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomEnd = bottomRadius,
        bottomStart = bottomRadius,
    )
    Box(modifier = Modifier.animateContentSize()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(clipShape)
                .background(backgroundColor)
                .animateContentSize()
                .padding(
                    top = when {
                        showLocationBanner -> LocationBannerPadding
                        showMyPicturesComponent -> Zero
                        else -> SpacingLarge
                    },
                    bottom = SpacingLarge,
                ),
        ) {
            if (titleText != null) {
                SixflagsText.H5(
                    modifier = Modifier.padding(
                        start = SpacingLarge,
                        end = SpacingLarge,
                        top = if (roundedTopCorners) SpacingLarge else Zero,
                    ),
                    text = titleText,
                    letterSpacing = LetterSpacingSmall,
                )
            }
            if (captionText != null || captionTextAnnotated != null) {
                VerticalSpacer(size = SpacingXXXXXSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingLarge),
                ) {
                    if (captionText != null) {
                        SixflagsText.Body(
                            text = captionText,
                            textColor = Tertiary,
                        )
                    } else {
                        SixflagsText.Body(
                            // Only allowing an empty string here as don't want to make the text property as nullable
                            text = "",
                            annotatedText = captionTextAnnotated,
                        )
                    }
                    if (showSeeAll) {
                        HorizontalSpacer(weight = 1F)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onSeeAllClicked),
                        ) {
                            SixflagsText.Body(
                                modifier = Modifier
                                    .padding(horizontal = SpacingXXXSmall)
                                    .tag(CAROUSEL_SEE_ALL),
                                text = stringResource(id = R.string.Action_SeeAll),
                                textColor = SecondaryDarkBlue,
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_carret_right),
                                contentDescription = null,
                                tint = SecondaryDarkBlue,
                            )
                        }
                    }
                }
            }
            val contentPadding = PaddingValues(SpacingLarge)
            content(contentPadding)
        }
        AnimatedVisibility(showLocationBanner) {
            LocationWidget(
                onClick = onLocationBannerClick,
                onClose = onLocationCancelClick,
            )
        }
    }
}

@Suppress("StringLiteralDuplication")
@Preview
@Composable
private fun ContentWidget_Preview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorPrimary),
    ) {
        ContentWidget(
            titleText = "Section 1",
            captionText = "Some caption text",
            roundedTopCorners = true,
            showLocationBanner = true,
        ) { paddingValues ->
            Text(modifier = Modifier.padding(paddingValues), text = "Some content")
        }
        ContentWidget(
            titleText = "Section 2",
            captionText = "Some caption text",
            roundedBottomCorners = true,
            showSeeAll = false,
        ) { paddingValues ->
            Text(modifier = Modifier.padding(paddingValues), text = "Some content")
        }
        Spacer(modifier = Modifier.height(20.dp))

        ContentWidget(
            titleText = "Section 3",
            captionText = "Some caption text",
            roundedTopCorners = true,
            roundedBottomCorners = true,
            showSeeAll = true,
        ) { paddingValues ->
            Text(modifier = Modifier.padding(paddingValues), text = "Some content")
        }

        ContentWidget(
            roundedTopCorners = true,
            roundedBottomCorners = true,
        ) {
            Text(text = "Some content")
        }
    }
}
